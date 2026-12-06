/*
 * Purpose: Displays the searchable customer directory with View, Edit, and Delete actions.
 * Works with: core/services/customer.service.ts, shared/data-table, shared/confirm-dialog, shared/error-alert, and shared/loading-spinner.
 */
import { ChangeDetectionStrategy, Component, OnInit, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { getErrorMessage } from '../../../core/error-message';
import { Customer } from '../../../core/models/customer.model';
import { CustomerService } from '../../../core/services/customer.service';
import { ConfirmDialog } from '../../../shared/confirm-dialog/confirm-dialog';
import { DataTable, TableColumn } from '../../../shared/data-table/data-table';
import { ErrorAlert } from '../../../shared/error-alert/error-alert';
import { LoadingSpinner } from '../../../shared/loading-spinner/loading-spinner';

@Component({
  selector: 'app-customer-list',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, DataTable, ConfirmDialog, ErrorAlert, LoadingSpinner],
  templateUrl: './customer-list.html',
  styleUrl: './customer-list.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class CustomerList implements OnInit {
  customers = signal<Customer[]>([]);
  loading = signal(false);
  errorMessage = signal('');

  confirmVisible = signal(false);
  confirmMessage = signal('');
  private pendingCustomer = signal<Customer | null>(null);

  searchForm = new FormGroup({
    search: new FormControl('', { nonNullable: true })
  });

  readonly columns: TableColumn[] = [
    { key: 'customerCode', label: 'Code' },
    { key: 'fullName', label: 'Full Name' },
    { key: 'email', label: 'Email' },
    { key: 'phone', label: 'Phone' }
  ];

  constructor(
    private customerService: CustomerService,
    private router: Router
  ) {}

  /**
   * Loads the customer directory when the page opens.
   */
  ngOnInit(): void {
    this.loadCustomers();
  }

  /**
   * Fetches customers from the backend matching the search input.
   * Triggered by: page load, Search submit, Clear click, or after deleting a customer.
   * Calls: CustomerService.getCustomers().
   */
  loadCustomers(): void {
    this.loading.set(true);
    this.errorMessage.set('');
    this.customerService.getCustomers(this.searchForm.controls.search.value).subscribe({
      next: (data) => {
        this.customers.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not load customers.'));
        this.loading.set(false);
      }
    });
  }

  /**
   * Runs a search across name, code, email, and phone.
   * Triggered by: Search form submit. Calls: loadCustomers().
   */
  onSearch(): void {
    this.loadCustomers();
  }

  /**
   * Resets the search input and reloads all customers.
   * Triggered by: Clear button click. Calls: loadCustomers().
   */
  onClearSearch(): void {
    this.searchForm.reset({ search: '' });
    this.loadCustomers();
  }

  /**
   * Opens the customer detail page.
   * Triggered by: DataTable View button.
   */
  onView(customer: Customer): void {
    this.router.navigate(['/customers', customer.customerId]);
  }

  /**
   * Opens the customer edit form.
   * Triggered by: DataTable Edit button.
   */
  onEdit(customer: Customer): void {
    this.router.navigate(['/customers', customer.customerId, 'edit']);
  }

  /**
   * Opens the confirmation modal before deleting a customer.
   * Triggered by: DataTable Delete button.
   */
  askDelete(customer: Customer): void {
    this.pendingCustomer.set(customer);
    this.confirmMessage.set(`Delete customer "${customer.fullName}" (${customer.customerCode})?`);
    this.confirmVisible.set(true);
  }

  /**
   * Closes the confirmation modal without deleting.
   */
  cancelDelete(): void {
    this.confirmVisible.set(false);
    this.pendingCustomer.set(null);
  }

  /**
   * Deletes the selected customer on the backend.
   * Triggered by: ConfirmDialog Confirm button. Calls: CustomerService.deleteCustomer().
   */
  confirmDelete(): void {
    const target = this.pendingCustomer();
    this.confirmVisible.set(false);
    if (!target) {
      return;
    }

    this.errorMessage.set('');
    this.customerService.deleteCustomer(target.customerId).subscribe({
      next: () => {
        this.loadCustomers();
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not delete customer.'));
      }
    });
  }

  /**
   * Clears the error alert banner when dismissed.
   */
  clearError(): void {
    this.errorMessage.set('');
  }
}
