/*
 * Purpose: Reactive form component for creating a new customer or editing an existing customer.
 * Works with: core/services/customer.service.ts, shared/field-error, shared/error-alert, and shared/loading-spinner.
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
import { CustomerRequest } from '../../../core/models/customer.model';
import { CustomerService } from '../../../core/services/customer.service';
import { ErrorAlert } from '../../../shared/error-alert/error-alert';
import { FieldError } from '../../../shared/field-error/field-error';
import { LoadingSpinner } from '../../../shared/loading-spinner/loading-spinner';

/**
 * Validates that trimmed text is non-empty and within [min, max] characters.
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
  selector: 'app-customer-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, ErrorAlert, FieldError, LoadingSpinner],
  templateUrl: './customer-form.html',
  styleUrl: './customer-form.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class CustomerForm implements OnInit {
  customerId = signal<number | null>(null);
  isEditMode = signal(false);
  loading = signal(false);
  saving = signal(false);
  submitted = signal(false);
  errorMessage = signal('');
  backendFieldErrors = signal<Record<string, string>>({});

  form = new FormGroup({
    customerCode: new FormControl('', {
      nonNullable: true,
      validators: [trimmedLengthValidator(3, 20)]
    }),
    fullName: new FormControl('', {
      nonNullable: true,
      validators: [trimmedLengthValidator(2, 100)]
    }),
    email: new FormControl('', {
      nonNullable: true,
      validators: [trimmedLengthValidator(3, 120), Validators.email]
    }),
    phone: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(/^[0-9]{10}$/)]
    }),
    billingAddress: new FormControl('', {
      nonNullable: true,
      validators: [trimmedLengthValidator(1, 255)]
    }),
    shippingAddress: new FormControl('', {
      nonNullable: true,
      validators: [trimmedLengthValidator(1, 255)]
    })
  });

  constructor(
    private customerService: CustomerService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  /**
   * Loads existing customer data when opened in edit mode (/customers/:id/edit).
   */
  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      const parsedId = Number(idParam);
      this.customerId.set(parsedId);
      this.isEditMode.set(true);
      this.loadCustomer(parsedId);
    }
  }

  /**
   * Fetches one customer by ID to populate the form.
   * Triggered by: opening /customers/:id/edit. Calls: CustomerService.getCustomerById().
   */
  loadCustomer(id: number): void {
    this.loading.set(true);
    this.errorMessage.set('');
    this.customerService.getCustomerById(id).subscribe({
      next: (customer) => {
        this.form.patchValue({
          customerCode: customer.customerCode,
          fullName: customer.fullName,
          email: customer.email,
          phone: customer.phone,
          billingAddress: customer.billingAddress,
          shippingAddress: customer.shippingAddress
        });
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not load customer details.'));
        this.loading.set(false);
      }
    });
  }

  /**
   * Validates the customer form and saves a new (POST) or updated (PUT) customer.
   * Triggered by: Save Customer button click.
   * Calls: CustomerService.createCustomer() or CustomerService.updateCustomer().
   */
  saveCustomer(): void {
    this.submitted.set(true);
    this.form.markAllAsTouched();
    this.errorMessage.set('');
    this.backendFieldErrors.set({});

    if (this.form.invalid) {
      return;
    }

    const raw = this.form.getRawValue();
    const request: CustomerRequest = {
      customerCode: raw.customerCode.trim(),
      fullName: raw.fullName.trim(),
      email: raw.email.trim(),
      phone: raw.phone.trim(),
      billingAddress: raw.billingAddress.trim(),
      shippingAddress: raw.shippingAddress.trim()
    };

    this.saving.set(true);
    const id = this.customerId();
    if (this.isEditMode() && id !== null) {
      this.customerService.updateCustomer(id, request).subscribe({
        next: () => {
          this.saving.set(false);
          this.router.navigate(['/customers']);
        },
        error: (err) => {
          this.saving.set(false);
          this.backendFieldErrors.set(getBackendFieldErrors(err));
          this.errorMessage.set(getErrorMessage(err, 'Could not update customer.'));
        }
      });
    } else {
      this.customerService.createCustomer(request).subscribe({
        next: () => {
          this.saving.set(false);
          this.router.navigate(['/customers']);
        },
        error: (err) => {
          this.saving.set(false);
          this.backendFieldErrors.set(getBackendFieldErrors(err));
          this.errorMessage.set(getErrorMessage(err, 'Could not create customer.'));
        }
      });
    }
  }

  /**
   * Returns a human-readable validation error for a form field, or ''.
   */
  getError(
    fieldName:
      | 'customerCode'
      | 'fullName'
      | 'email'
      | 'phone'
      | 'billingAddress'
      | 'shippingAddress'
  ): string {
    const backendMessage = this.backendFieldErrors()[fieldName];
    if (backendMessage) {
      return backendMessage;
    }

    const control = this.form.controls[fieldName];
    if (!control.invalid || (!control.touched && !this.submitted())) {
      return '';
    }

    if (fieldName === 'customerCode') {
      if (control.hasError('required')) return 'Customer code is required.';
      if (control.hasError('minlength')) return 'Customer code must be at least 3 characters.';
      if (control.hasError('maxlength')) return 'Customer code must be 20 characters or less.';
    }
    if (fieldName === 'fullName') {
      if (control.hasError('required')) return 'Full name is required.';
      if (control.hasError('minlength')) return 'Full name must be at least 2 characters.';
      if (control.hasError('maxlength')) return 'Full name must be 100 characters or less.';
    }
    if (fieldName === 'email') {
      if (control.hasError('required')) return 'Email is required.';
      if (control.hasError('email')) return 'Please enter a valid email address.';
      if (control.hasError('maxlength')) return 'Email must be 120 characters or less.';
    }
    if (fieldName === 'phone') {
      if (control.hasError('required')) return 'Phone number is required.';
      if (control.hasError('pattern')) return 'Phone number must be exactly 10 digits.';
    }
    if (fieldName === 'billingAddress') {
      if (control.hasError('required')) return 'Billing address is required.';
      if (control.hasError('maxlength')) return 'Billing address must be 255 characters or less.';
    }
    if (fieldName === 'shippingAddress') {
      if (control.hasError('required')) return 'Shipping address is required.';
      if (control.hasError('maxlength')) return 'Shipping address must be 255 characters or less.';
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
