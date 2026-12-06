/*
 * Purpose: Reactive form component for creating a new product or editing an existing one.
 * Works with: core/services/product.service.ts, core/services/category.service.ts, shared/field-error, shared/error-alert, and shared/loading-spinner.
 */
import { ChangeDetectionStrategy, Component, OnInit, signal } from '@angular/core';
import {
  AbstractControl,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  Validators
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { getBackendFieldErrors, getErrorMessage } from '../../../core/error-message';
import { Category } from '../../../core/models/category.model';
import { ProductRequest } from '../../../core/models/product.model';
import { CategoryService } from '../../../core/services/category.service';
import { ProductService } from '../../../core/services/product.service';
import { ErrorAlert } from '../../../shared/error-alert/error-alert';
import { FieldError } from '../../../shared/field-error/field-error';
import { LoadingSpinner } from '../../../shared/loading-spinner/loading-spinner';

/**
 * Checks that trimmed text is non-empty and within the allowed character range.
 */
function trimmedLengthValidator(min: number, max: number) {
  return (control: AbstractControl): ValidationErrors | null => {
    const raw = typeof control.value === 'string' ? control.value : '';
    const trimmed = raw.trim();
    if (trimmed.length === 0) {
      return { required: true };
    }
    if (trimmed.length < min) {
      return { minlength: { requiredLength: min, actualLength: trimmed.length } };
    }
    if (trimmed.length > max) {
      return { maxlength: { requiredLength: max, actualLength: trimmed.length } };
    }
    return null;
  };
}

@Component({
  selector: 'app-product-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, ErrorAlert, FieldError, LoadingSpinner],
  templateUrl: './product-form.html',
  styleUrl: './product-form.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ProductForm implements OnInit {
  productId = signal<number | null>(null);
  isEditMode = signal(false);
  categories = signal<Category[]>([]);
  loading = signal(false);
  saving = signal(false);
  submitted = signal(false);
  errorMessage = signal('');
  backendFieldErrors = signal<Record<string, string>>({});

  form = new FormGroup({
    sku: new FormControl('', {
      nonNullable: true,
      validators: [
        trimmedLengthValidator(3, 30),
        Validators.pattern(/^[A-Z0-9-]+$/)
      ]
    }),
    productName: new FormControl('', {
      nonNullable: true,
      validators: [trimmedLengthValidator(2, 150)]
    }),
    categoryId: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required]
    }),
    unitPrice: new FormControl('', {
      nonNullable: true,
      validators: [
        Validators.required,
        Validators.min(0.01),
        Validators.pattern(/^\d+(\.\d{1,2})?$/)
      ]
    }),
    stockQuantity: new FormControl('', {
      nonNullable: true,
      validators: [
        Validators.required,
        Validators.min(0),
        Validators.pattern(/^\d+$/)
      ]
    }),
    description: new FormControl('', {
      nonNullable: true,
      validators: [Validators.maxLength(500)]
    }),
    active: new FormControl(true, { nonNullable: true })
  });

  constructor(
    private productService: ProductService,
    private categoryService: CategoryService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  /**
   * Loads categories for the dropdown and loads existing product details in edit mode.
   */
  ngOnInit(): void {
    this.loadCategories();
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      const parsedId = Number(idParam);
      this.productId.set(parsedId);
      this.isEditMode.set(true);
      this.loadProduct(parsedId);
    }
  }

  /**
   * Loads categories for the category select dropdown.
   * Triggered by: page load. Calls: CategoryService.getCategories().
   */
  loadCategories(): void {
    this.categoryService.getCategories().subscribe({
      next: (data) => {
        this.categories.set(data);
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not load categories.'));
      }
    });
  }

  /**
   * Loads an existing product to populate the form in edit mode.
   * Triggered by: opening /products/:id/edit. Calls: ProductService.getProductById().
   */
  loadProduct(id: number): void {
    this.loading.set(true);
    this.errorMessage.set('');
    this.productService.getProductById(id).subscribe({
      next: (product) => {
        this.form.patchValue({
          sku: product.sku,
          productName: product.productName,
          categoryId: String(product.categoryId),
          unitPrice: String(product.unitPrice),
          stockQuantity: String(product.stockQuantity),
          description: product.description ?? '',
          active: product.active
        });
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not load product details.'));
        this.loading.set(false);
      }
    });
  }

  /**
   * Validates the form and saves a new product (POST) or updates an existing one (PUT).
   * Triggered by: Save Product button click.
   * Calls: ProductService.createProduct() or ProductService.updateProduct().
   */
  saveProduct(): void {
    this.submitted.set(true);
    this.form.markAllAsTouched();
    this.errorMessage.set('');
    this.backendFieldErrors.set({});

    if (this.form.invalid) {
      return;
    }

    const raw = this.form.getRawValue();
    const trimmedDesc = raw.description.trim();
    const request: ProductRequest = {
      sku: raw.sku.trim(),
      productName: raw.productName.trim(),
      categoryId: Number(raw.categoryId),
      unitPrice: Number(raw.unitPrice),
      stockQuantity: Number(raw.stockQuantity),
      description: trimmedDesc.length > 0 ? trimmedDesc : null,
      active: raw.active
    };

    this.saving.set(true);
    const id = this.productId();
    if (this.isEditMode() && id !== null) {
      this.productService.updateProduct(id, request).subscribe({
        next: () => {
          this.saving.set(false);
          this.router.navigate(['/products']);
        },
        error: (err) => {
          this.saving.set(false);
          this.backendFieldErrors.set(getBackendFieldErrors(err));
          this.errorMessage.set(getErrorMessage(err, 'Could not update product.'));
        }
      });
    } else {
      this.productService.createProduct(request).subscribe({
        next: () => {
          this.saving.set(false);
          this.router.navigate(['/products']);
        },
        error: (err) => {
          this.saving.set(false);
          this.backendFieldErrors.set(getBackendFieldErrors(err));
          this.errorMessage.set(getErrorMessage(err, 'Could not create product.'));
        }
      });
    }
  }

  /**
   * Returns a human-readable validation message for a field, or '' when valid/untouched.
   */
  getError(
    fieldName: 'sku' | 'productName' | 'categoryId' | 'unitPrice' | 'stockQuantity' | 'description'
  ): string {
    const backendMessage = this.backendFieldErrors()[fieldName];
    if (backendMessage) {
      return backendMessage;
    }

    const control = this.form.controls[fieldName];
    if (!control.invalid || (!control.touched && !this.submitted())) {
      return '';
    }

    if (fieldName === 'sku') {
      if (control.hasError('required')) return 'SKU is required.';
      if (control.hasError('minlength')) return 'SKU must be at least 3 characters.';
      if (control.hasError('maxlength')) return 'SKU must be 30 characters or less.';
      if (control.hasError('pattern')) return "SKU can contain only capital letters, digits, and '-'.";
    }
    if (fieldName === 'productName') {
      if (control.hasError('required')) return 'Product name is required.';
      if (control.hasError('minlength')) return 'Product name must be at least 2 characters.';
      if (control.hasError('maxlength')) return 'Product name must be 150 characters or less.';
    }
    if (fieldName === 'categoryId' && control.hasError('required')) {
      return 'Category is required.';
    }
    if (fieldName === 'unitPrice') {
      if (control.hasError('required')) return 'Unit price is required.';
      if (control.hasError('min')) return 'Unit price must be greater than 0.';
      if (control.hasError('pattern')) return 'Unit price must be a positive number with at most 2 decimals.';
    }
    if (fieldName === 'stockQuantity') {
      if (control.hasError('required')) return 'Stock quantity is required.';
      if (control.hasError('min')) return 'Stock quantity must be 0 or more.';
      if (control.hasError('pattern')) return 'Stock quantity must be a whole number (0 or more).';
    }
    if (fieldName === 'description' && control.hasError('maxlength')) {
      return 'Description must be 500 characters or less.';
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
