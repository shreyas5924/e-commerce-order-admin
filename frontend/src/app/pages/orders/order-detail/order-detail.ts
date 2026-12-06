/*
 * Purpose: Order detail page showing items, backend totals, status history, status transitions,
 *          customer reassignment (while DRAFT), and item add/update/remove (while DRAFT).
 * Works with: core/services/order.service.ts, core/services/order-item.service.ts, core/services/customer.service.ts,
 *             core/services/product.service.ts, shared/status-badge, shared/confirm-dialog, shared/field-error, and shared/error-alert.
 */
import { DatePipe, DecimalPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, OnInit, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { getErrorMessage } from '../../../core/error-message';
import { Customer } from '../../../core/models/customer.model';
import { Order, OrderItem, OrderStatus } from '../../../core/models/order.model';
import { Product } from '../../../core/models/product.model';
import { CustomerService } from '../../../core/services/customer.service';
import { OrderItemService } from '../../../core/services/order-item.service';
import { OrderService } from '../../../core/services/order.service';
import { ProductService } from '../../../core/services/product.service';
import { ConfirmDialog } from '../../../shared/confirm-dialog/confirm-dialog';
import { ErrorAlert } from '../../../shared/error-alert/error-alert';
import { FieldError } from '../../../shared/field-error/field-error';
import { LoadingSpinner } from '../../../shared/loading-spinner/loading-spinner';
import { StatusBadge } from '../../../shared/status-badge/status-badge';

@Component({
  selector: 'app-order-detail',
  standalone: true,
  imports: [
    DatePipe,
    DecimalPipe,
    ReactiveFormsModule,
    RouterLink,
    StatusBadge,
    ConfirmDialog,
    ErrorAlert,
    FieldError,
    LoadingSpinner
  ],
  templateUrl: './order-detail.html',
  styleUrl: './order-detail.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class OrderDetail implements OnInit {
  order = signal<Order | null>(null);
  customers = signal<Customer[]>([]);
  products = signal<Product[]>([]);
  loading = signal(false);
  busy = signal(false);
  errorMessage = signal('');

  // Maps orderItemId -> editable quantity string and optional row error message.
  quantityInputs = signal<Record<number, string>>({});
  itemErrors = signal<Record<number, string>>({});
  addSubmitted = signal(false);

  // Confirmation modal state shared by status transitions, item removal, and draft deletion.
  confirmVisible = signal(false);
  confirmTitle = signal('');
  confirmMessage = signal('');
  confirmButtonText = signal('Confirm');
  confirmButtonClass = signal('btn-primary');
  private pendingStatus = signal<OrderStatus | null>(null);
  private pendingRemoveItem = signal<OrderItem | null>(null);
  private pendingDeleteOrder = signal(false);

  customerForm = new FormGroup({
    customerId: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required]
    })
  });

  addItemForm = new FormGroup({
    productId: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required]
    }),
    quantity: new FormControl('1', {
      nonNullable: true,
      validators: [Validators.required, Validators.min(1), Validators.pattern(/^[1-9]\d*$/)]
    })
  });

  constructor(
    private orderService: OrderService,
    private orderItemService: OrderItemService,
    private customerService: CustomerService,
    private productService: ProductService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  /**
   * Loads the order, customer dropdown options, and active product options when the page opens.
   */
  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      const orderId = Number(idParam);
      this.loadOrder(orderId);
      this.loadDropdowns();
    }
  }

  /**
   * Fetches the full order and refreshes local quantity inputs to match backend values.
   * Triggered by: page load or after any item, customer, or status change.
   * Calls: OrderService.getOrderById().
   */
  loadOrder(orderId: number): void {
    this.loading.set(true);
    this.errorMessage.set('');
    this.orderService.getOrderById(orderId).subscribe({
      next: (data) => {
        this.order.set(data);
        this.customerForm.patchValue({ customerId: String(data.customerId) });

        const nextInputs: Record<number, string> = {};
        for (let i = 0; i < data.items.length; i++) {
          const item = data.items[i];
          nextInputs[item.orderItemId] = String(item.quantity);
        }
        this.quantityInputs.set(nextInputs);
        this.itemErrors.set({});
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not load order details.'));
        this.loading.set(false);
      }
    });
  }

  /**
   * Loads customers and active products for the DRAFT edit controls.
   * Triggered by: page load. Calls: CustomerService.getCustomers() and ProductService.getProducts().
   */
  loadDropdowns(): void {
    this.customerService.getCustomers().subscribe({
      next: (list) => {
        this.customers.set(list);
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not load customers.'));
      }
    });

    this.productService.getProducts().subscribe({
      next: (list) => {
        const activeOnly: Product[] = [];
        for (let i = 0; i < list.length; i++) {
          if (list[i].active) {
            activeOnly.push(list[i]);
          }
        }
        this.products.set(activeOnly);
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not load products.'));
      }
    });
  }

  /**
   * Updates the customer assigned to a DRAFT order.
   * Triggered by: Update Customer button click. Calls: OrderService.updateOrderCustomer().
   */
  changeCustomer(): void {
    const current = this.order();
    if (!current || this.customerForm.invalid) {
      return;
    }

    const newCustomerId = Number(this.customerForm.controls.customerId.value);
    this.busy.set(true);
    this.errorMessage.set('');
    this.orderService.updateOrderCustomer(current.orderId, { customerId: newCustomerId }).subscribe({
      next: (updated) => {
        this.order.set(updated);
        this.busy.set(false);
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not update order customer.'));
        this.busy.set(false);
      }
    });
  }

  /**
   * Stores the edited quantity string for a row as the user types.
   * Triggered by: quantity input change on an item row.
   */
  onQuantityInput(orderItemId: number, event: Event): void {
    const input = event.target as HTMLInputElement;
    const updatedMap: Record<number, string> = { ...this.quantityInputs() };
    updatedMap[orderItemId] = input.value;
    this.quantityInputs.set(updatedMap);
  }

  /**
   * Validates and saves a changed item quantity, then reloads the order totals from the backend.
   * Triggered by: Update button on an item row. Calls: OrderItemService.updateItemQuantity().
   */
  saveItemQuantity(item: OrderItem): void {
    const currentOrder = this.order();
    if (!currentOrder) {
      return;
    }

    const rawText = (this.quantityInputs()[item.orderItemId] ?? '').trim();
    const nextErrors: Record<number, string> = { ...this.itemErrors() };

    if (!/^[1-9]\d*$/.test(rawText)) {
      nextErrors[item.orderItemId] = 'Quantity must be a whole number of at least 1.';
      this.itemErrors.set(nextErrors);
      return;
    }

    delete nextErrors[item.orderItemId];
    this.itemErrors.set(nextErrors);
    this.busy.set(true);
    this.errorMessage.set('');

    this.orderItemService
      .updateItemQuantity(item.orderItemId, { quantity: Number(rawText) })
      .subscribe({
        next: () => {
          this.busy.set(false);
          this.loadOrder(currentOrder.orderId);
        },
        error: (err) => {
          this.busy.set(false);
          this.errorMessage.set(getErrorMessage(err, 'Could not update item quantity.'));
        }
      });
  }

  /**
   * Validates the Add Item form and adds a new product to a DRAFT order.
   * Triggered by: Add Item form submit. Calls: OrderItemService.addItem().
   */
  addItem(): void {
    this.addSubmitted.set(true);
    this.addItemForm.markAllAsTouched();
    this.errorMessage.set('');

    const currentOrder = this.order();
    if (!currentOrder || this.addItemForm.invalid) {
      return;
    }

    const raw = this.addItemForm.getRawValue();
    this.busy.set(true);
    this.orderItemService
      .addItem({
        orderId: currentOrder.orderId,
        productId: Number(raw.productId),
        quantity: Number(raw.quantity)
      })
      .subscribe({
        next: () => {
          this.busy.set(false);
          this.addSubmitted.set(false);
          this.addItemForm.reset({ productId: '', quantity: '1' });
          this.loadOrder(currentOrder.orderId);
        },
        error: (err) => {
          this.busy.set(false);
          this.errorMessage.set(getErrorMessage(err, 'Could not add item to order.'));
        }
      });
  }

  /**
   * Opens the confirmation modal before removing an item from a DRAFT order.
   * Triggered by: Remove button on an item row.
   */
  askRemoveItem(item: OrderItem): void {
    this.resetPendingActions();
    this.pendingRemoveItem.set(item);
    this.confirmTitle.set('Remove Order Item');
    this.confirmMessage.set(`Remove "${item.productName}" from this order?`);
    this.confirmButtonText.set('Remove Item');
    this.confirmButtonClass.set('btn-danger');
    this.confirmVisible.set(true);
  }

  /**
   * Opens the confirmation modal before moving the order to a new status.
   * Triggered by: Confirm Order, Mark Fulfilled, or Cancel Order button clicks.
   */
  askStatusChange(targetStatus: OrderStatus): void {
    const currentOrder = this.order();
    if (!currentOrder) {
      return;
    }
    this.resetPendingActions();
    this.pendingStatus.set(targetStatus);

    if (targetStatus === 'CONFIRMED') {
      this.confirmTitle.set('Confirm Order');
      this.confirmMessage.set(
        `Confirm order ${currentOrder.orderNumber}? Stock quantities will be reduced for every item.`
      );
      this.confirmButtonText.set('Confirm Order');
      this.confirmButtonClass.set('btn-success');
    } else if (targetStatus === 'FULFILLED') {
      this.confirmTitle.set('Mark Order Fulfilled');
      this.confirmMessage.set(`Mark order ${currentOrder.orderNumber} as FULFILLED?`);
      this.confirmButtonText.set('Mark Fulfilled');
      this.confirmButtonClass.set('btn-primary');
    } else if (targetStatus === 'CANCELLED') {
      this.confirmTitle.set('Cancel Order');
      if (currentOrder.orderStatus === 'CONFIRMED') {
        this.confirmMessage.set(
          `Cancel confirmed order ${currentOrder.orderNumber}? Reserved stock will be restored.`
        );
      } else {
        this.confirmMessage.set(`Cancel draft order ${currentOrder.orderNumber}?`);
      }
      this.confirmButtonText.set('Cancel Order');
      this.confirmButtonClass.set('btn-danger');
    }
    this.confirmVisible.set(true);
  }

  /**
   * Opens the confirmation modal before deleting a DRAFT order.
   * Triggered by: Delete Draft Order button click.
   */
  askDeleteOrder(): void {
    const currentOrder = this.order();
    if (!currentOrder) {
      return;
    }
    this.resetPendingActions();
    this.pendingDeleteOrder.set(true);
    this.confirmTitle.set('Delete Draft Order');
    this.confirmMessage.set(`Delete draft order ${currentOrder.orderNumber}? This cannot be undone.`);
    this.confirmButtonText.set('Delete Order');
    this.confirmButtonClass.set('btn-danger');
    this.confirmVisible.set(true);
  }

  /**
   * Closes the confirmation modal without making any backend call.
   */
  cancelDialog(): void {
    this.confirmVisible.set(false);
    this.resetPendingActions();
  }

  /**
   * Executes the confirmed status transition, item removal, or draft deletion.
   * Triggered by: ConfirmDialog Confirm button.
   * Calls: OrderService.updateOrderStatus(), OrderItemService.removeItem(), or OrderService.deleteOrder().
   */
  confirmAction(): void {
    const currentOrder = this.order();
    const targetStatus = this.pendingStatus();
    const removeItem = this.pendingRemoveItem();
    const shouldDeleteOrder = this.pendingDeleteOrder();

    this.confirmVisible.set(false);
    this.resetPendingActions();

    if (!currentOrder) {
      return;
    }

    this.busy.set(true);
    this.errorMessage.set('');

    if (shouldDeleteOrder) {
      this.orderService.deleteOrder(currentOrder.orderId).subscribe({
        next: () => {
          this.busy.set(false);
          this.router.navigate(['/orders']);
        },
        error: (err) => {
          this.busy.set(false);
          this.errorMessage.set(getErrorMessage(err, 'Could not delete draft order.'));
        }
      });
      return;
    }

    if (removeItem) {
      this.orderItemService.removeItem(removeItem.orderItemId).subscribe({
        next: () => {
          this.busy.set(false);
          this.loadOrder(currentOrder.orderId);
        },
        error: (err) => {
          this.busy.set(false);
          this.errorMessage.set(getErrorMessage(err, 'Could not remove item.'));
        }
      });
      return;
    }

    if (targetStatus) {
      this.orderService
        .updateOrderStatus(currentOrder.orderId, { status: targetStatus })
        .subscribe({
          next: (updated) => {
            this.busy.set(false);
            this.order.set(updated);
          },
          error: (err) => {
            this.busy.set(false);
            this.errorMessage.set(getErrorMessage(err, 'Could not change order status.'));
          }
        });
    }
  }

  /**
   * Returns a field error string for the Add Item form.
   */
  getAddError(fieldName: 'productId' | 'quantity'): string {
    const control = this.addItemForm.controls[fieldName];
    if (!control.invalid || (!control.touched && !this.addSubmitted())) {
      return '';
    }
    if (fieldName === 'productId') {
      return 'Product is required.';
    }
    if (control.hasError('required')) {
      return 'Quantity is required.';
    }
    return 'Quantity must be a whole number of at least 1.';
  }

  /**
   * Clears all pending modal flags.
   */
  private resetPendingActions(): void {
    this.pendingStatus.set(null);
    this.pendingRemoveItem.set(null);
    this.pendingDeleteOrder.set(false);
  }

  /**
   * Dismisses the error alert banner.
   */
  clearError(): void {
    this.errorMessage.set('');
  }
}
