/*
 * Purpose: Displays full details of a single customer with Edit and Delete actions.
 * Works with: core/services/customer.service.ts, shared/confirm-dialog, shared/error-alert, and shared/loading-spinner.
 */
import { ChangeDetectionStrategy, Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { getErrorMessage } from '../../../core/error-message';
import { Customer } from '../../../core/models/customer.model';
import { CustomerService } from '../../../core/services/customer.service';
import { ConfirmDialog } from '../../../shared/confirm-dialog/confirm-dialog';
import { ErrorAlert } from '../../../shared/error-alert/error-alert';
import { LoadingSpinner } from '../../../shared/loading-spinner/loading-spinner';

@Component({
  selector: 'app-customer-detail',
  standalone: true,
  imports: [RouterLink, ConfirmDialog, ErrorAlert, LoadingSpinner],
  templateUrl: './customer-detail.html',
  styleUrl: './customer-detail.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class CustomerDetail implements OnInit {
  customer = signal<Customer | null>(null);
  loading = signal(false);
  errorMessage = signal('');
  confirmVisible = signal(false);
  confirmMessage = signal('');

  constructor(
    private customerService: CustomerService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  /**
   * Reads the :id route parameter and loads the customer details.
   */
  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.loadCustomer(Number(idParam));
    }
  }

  /**
   * Fetches one customer by ID from the backend.
   * Triggered by: opening /customers/:id. Calls: CustomerService.getCustomerById().
   */
  loadCustomer(id: number): void {
    this.loading.set(true);
    this.errorMessage.set('');
    this.customerService.getCustomerById(id).subscribe({
      next: (data) => {
        this.customer.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not load customer.'));
        this.loading.set(false);
      }
    });
  }

  /**
   * Opens the confirmation modal before deleting the customer.
   * Triggered by: Delete button click.
   */
  askDelete(): void {
    const current = this.customer();
    if (!current) {
      return;
    }
    this.confirmMessage.set(`Delete customer "${current.fullName}" (${current.customerCode})?`);
    this.confirmVisible.set(true);
  }

  /**
   * Closes the confirmation modal without deleting.
   */
  cancelDelete(): void {
    this.confirmVisible.set(false);
  }

  /**
   * Deletes the customer on the backend and returns to /customers on success.
   * Triggered by: ConfirmDialog Confirm button. Calls: CustomerService.deleteCustomer().
   */
  confirmDelete(): void {
    const current = this.customer();
    this.confirmVisible.set(false);
    if (!current) {
      return;
    }

    this.errorMessage.set('');
    this.customerService.deleteCustomer(current.customerId).subscribe({
      next: () => {
        this.router.navigate(['/customers']);
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not delete customer.'));
      }
    });
  }

  /**
   * Dismisses the error alert banner.
   */
  clearError(): void {
    this.errorMessage.set('');
  }
}
