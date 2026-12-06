/*
 * Purpose: Create-order page using a Reactive Form with a FormArray of product + quantity rows.
 * Works with: core/services/order.service.ts, core/services/customer.service.ts, core/services/product.service.ts,
 *             shared/field-error, shared/error-alert, and shared/loading-spinner.
 */
import { DecimalPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, OnInit, signal } from '@angular/core';
import {
  FormArray,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { getErrorMessage } from '../../../core/error-message';
import { Customer } from '../../../core/models/customer.model';
import { OrderCreateRequest, OrderLineRequest } from '../../../core/models/order.model';
import { Product } from '../../../core/models/product.model';
import { CustomerService } from '../../../core/services/customer.service';
import { OrderService } from '../../../core/services/order.service';
import { ProductService } from '../../../core/services/product.service';
import { ErrorAlert } from '../../../shared/error-alert/error-alert';
import { FieldError } from '../../../shared/field-error/field-error';
import { LoadingSpinner } from '../../../shared/loading-spinner/loading-spinner';

type OrderLineForm = FormGroup<{
  productId: FormControl<string>;
  quantity: FormControl<string>;
}>;

@Component({
  selector: 'app-order-create',
  standalone: true,
  imports: [DecimalPipe, ReactiveFormsModule, RouterLink, ErrorAlert, FieldError, LoadingSpinner],
  templateUrl: './order-create.html',
  styleUrl: './order-create.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class OrderCreate implements OnInit {
  customers = signal<Customer[]>([]);
  products = signal<Product[]>([]);
  loading = signal(false);
  saving = signal(false);
  submitted = signal(false);
  errorMessage = signal('');

  form = new FormGroup({
    customerId: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required]
    }),
    items: new FormArray<OrderLineForm>([this.buildItemRow()])
  });

  constructor(
    private orderService: OrderService,
    private customerService: CustomerService,
    private productService: ProductService,
    private router: Router
  ) {}

  /**
   * Loads customer and active product dropdown options when the page opens.
   */
  ngOnInit(): void {
    this.loadDropdowns();
  }

  /**
   * Returns the FormArray holding all product + quantity rows.
   */
  get itemsArray(): FormArray<OrderLineForm> {
    return this.form.controls.items;
  }

  /**
   * Creates one empty FormGroup row for a product and quantity.
   */
  private buildItemRow(): OrderLineForm {
    return new FormGroup({
      productId: new FormControl('', {
        nonNullable: true,
        validators: [Validators.required]
      }),
      quantity: new FormControl('1', {
        nonNullable: true,
        validators: [Validators.required, Validators.min(1), Validators.pattern(/^[1-9]\d*$/)]
      })
    });
  }

  /**
   * Loads customers and active products for the form dropdowns.
   * Triggered by: page load. Calls: CustomerService.getCustomers() and ProductService.getProducts().
   */
  loadDropdowns(): void {
    this.loading.set(true);
    this.errorMessage.set('');

    this.customerService.getCustomers().subscribe({
      next: (customerList) => {
        this.customers.set(customerList);
        this.productService.getProducts().subscribe({
          next: (productList) => {
            const activeOnly: Product[] = [];
            for (let i = 0; i < productList.length; i++) {
              if (productList[i].active) {
                activeOnly.push(productList[i]);
              }
            }
            this.products.set(activeOnly);
            this.loading.set(false);
          },
          error: (err) => {
            this.errorMessage.set(getErrorMessage(err, 'Could not load products.'));
            this.loading.set(false);
          }
        });
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not load customers.'));
        this.loading.set(false);
      }
    });
  }

  /**
   * Adds a new product + quantity row to the FormArray.
   * Triggered by: "+ Add Item Row" button click.
   */
  addRow(): void {
    this.itemsArray.push(this.buildItemRow());
  }

  /**
   * Removes a product + quantity row from the FormArray when more than one row exists.
   * Triggered by: Remove button on an item row.
   */
  removeRow(index: number): void {
    if (this.itemsArray.length <= 1) {
      return;
    }
    this.itemsArray.removeAt(index);
  }

  /**
   * Validates the form and sends POST /api/orders to the backend.
   * Totals are calculated exclusively on the backend and shown on /orders/:id.
   * Triggered by: Create Order submit button. Calls: OrderService.createOrder().
   */
  saveOrder(): void {
    this.submitted.set(true);
    this.form.markAllAsTouched();
    this.errorMessage.set('');

    if (this.form.invalid || this.itemsArray.length === 0) {
      return;
    }

    const raw = this.form.getRawValue();
    const lines: OrderLineRequest[] = [];
    for (let i = 0; i < raw.items.length; i++) {
      lines.push({
        productId: Number(raw.items[i].productId),
        quantity: Number(raw.items[i].quantity)
      });
    }

    const request: OrderCreateRequest = {
      customerId: Number(raw.customerId),
      items: lines
    };

    this.saving.set(true);
    this.orderService.createOrder(request).subscribe({
      next: (created) => {
        this.saving.set(false);
        this.router.navigate(['/orders', created.orderId]);
      },
      error: (err) => {
        this.saving.set(false);
        this.errorMessage.set(getErrorMessage(err, 'Could not create order.'));
      }
    });
  }

  /**
   * Returns the customer validation message or ''.
   */
  getCustomerError(): string {
    const control = this.form.controls.customerId;
    if (!control.invalid || (!control.touched && !this.submitted())) {
      return '';
    }
    return 'Customer is required.';
  }

  /**
   * Returns the validation message for a product or quantity cell inside row i.
   */
  getRowError(index: number, fieldName: 'productId' | 'quantity'): string {
    const row = this.itemsArray.at(index);
    if (!row) {
      return '';
    }
    const control = row.controls[fieldName];
    if (!control.invalid || (!control.touched && !this.submitted())) {
      return '';
    }
    if (fieldName === 'productId') {
      return 'Product is required.';
    }
    if (control.hasError('required')) {
      return 'Quantity is required.';
    }
    if (control.hasError('min') || control.hasError('pattern')) {
      return 'Quantity must be a whole number of at least 1.';
    }
    return 'Invalid value.';
  }

  /**
   * Dismisses the error alert banner.
   */
  clearError(): void {
    this.errorMessage.set('');
  }
}
