/*
 * Purpose: Displays the searchable and filterable list of sales orders with status badges and date validation.
 * Works with: core/services/order.service.ts, shared/data-table, shared/field-error, shared/confirm-dialog, and shared/error-alert.
 */
import { ChangeDetectionStrategy, Component, OnInit, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { getErrorMessage } from '../../../core/error-message';
import { Order } from '../../../core/models/order.model';
import { OrderService } from '../../../core/services/order.service';
import { ConfirmDialog } from '../../../shared/confirm-dialog/confirm-dialog';
import { DataTable, TableColumn } from '../../../shared/data-table/data-table';
import { ErrorAlert } from '../../../shared/error-alert/error-alert';
import { FieldError } from '../../../shared/field-error/field-error';
import { LoadingSpinner } from '../../../shared/loading-spinner/loading-spinner';

@Component({
  selector: 'app-order-list',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    DataTable,
    ConfirmDialog,
    ErrorAlert,
    FieldError,
    LoadingSpinner
  ],
  templateUrl: './order-list.html',
  styleUrl: './order-list.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class OrderList implements OnInit {
  orders = signal<Order[]>([]);
  loading = signal(false);
  errorMessage = signal('');
  fromDateError = signal('');
  toDateError = signal('');

  confirmVisible = signal(false);
  confirmMessage = signal('');
  private pendingOrder = signal<Order | null>(null);

  filterForm = new FormGroup({
    search: new FormControl('', { nonNullable: true }),
    status: new FormControl('', { nonNullable: true }),
    fromDate: new FormControl('', { nonNullable: true }),
    toDate: new FormControl('', { nonNullable: true })
  });

  readonly columns: TableColumn[] = [
    { key: 'orderNumber', label: 'Order Number' },
    { key: 'customerName', label: 'Customer' },
    { key: 'orderDate', label: 'Order Date', type: 'date' },
    { key: 'orderStatus', label: 'Status', type: 'status' },
    { key: 'grandTotal', label: 'Grand Total', type: 'currency' }
  ];

  constructor(
    private orderService: OrderService,
    private router: Router
  ) {}

  /**
   * Loads the initial order list when the page opens.
   */
  ngOnInit(): void {
    this.loadOrders();
  }

  /**
   * Returns today's local calendar date formatted as yyyy-MM-dd for date validation and input max.
   */
  getTodayString(): string {
    const now = new Date();
    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, '0');
    const day = String(now.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  /**
   * Validates the From/To dates and fetches matching orders from the backend.
   * Triggered by: page load, Filter submit, status dropdown change, or Clear click.
   * Calls: OrderService.getOrders().
   */
  loadOrders(): void {
    this.fromDateError.set('');
    this.toDateError.set('');
    this.errorMessage.set('');

    const raw = this.filterForm.getRawValue();
    const today = this.getTodayString();
    let hasDateError = false;

    if (raw.fromDate && raw.fromDate > today) {
      this.fromDateError.set('From date cannot be in the future.');
      hasDateError = true;
    }
    if (raw.toDate && raw.toDate > today) {
      this.toDateError.set('To date cannot be in the future.');
      hasDateError = true;
    }
    if (raw.fromDate && raw.toDate && raw.fromDate > raw.toDate) {
      this.fromDateError.set('From date cannot be after To date.');
      hasDateError = true;
    }

    if (hasDateError) {
      return;
    }

    this.loading.set(true);
    this.orderService
      .getOrders(raw.search, raw.status, raw.fromDate, raw.toDate)
      .subscribe({
        next: (data) => {
          this.orders.set(data);
          this.loading.set(false);
        },
        error: (err) => {
          this.errorMessage.set(getErrorMessage(err, 'Could not load orders.'));
          this.loading.set(false);
        }
      });
  }

  /**
   * Applies search, status, and date filters.
   * Triggered by: Filter form submit or status dropdown change. Calls: loadOrders().
   */
  onFilter(): void {
    this.loadOrders();
  }

  /**
   * Resets all filters and reloads every order.
   * Triggered by: Clear button click. Calls: loadOrders().
   */
  onClear(): void {
    this.filterForm.reset({ search: '', status: '', fromDate: '', toDate: '' });
    this.loadOrders();
  }

  /**
   * Opens the order detail page.
   * Triggered by: DataTable View button.
   */
  onView(order: Order): void {
    this.router.navigate(['/orders', order.orderId]);
  }

  /**
   * Opens the confirmation modal before deleting a DRAFT order.
   * Triggered by: DataTable Delete button.
   */
  askDelete(order: Order): void {
    this.pendingOrder.set(order);
    this.confirmMessage.set(`Delete order "${order.orderNumber}"? Only DRAFT orders can be deleted.`);
    this.confirmVisible.set(true);
  }

  /**
   * Closes the confirmation modal without deleting.
   */
  cancelDelete(): void {
    this.confirmVisible.set(false);
    this.pendingOrder.set(null);
  }

  /**
   * Deletes the selected order on the backend and refreshes the table.
   * Triggered by: ConfirmDialog Confirm button. Calls: OrderService.deleteOrder().
   */
  confirmDelete(): void {
    const target = this.pendingOrder();
    this.confirmVisible.set(false);
    if (!target) {
      return;
    }

    this.errorMessage.set('');
    this.orderService.deleteOrder(target.orderId).subscribe({
      next: () => {
        this.loadOrders();
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not delete order.'));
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
