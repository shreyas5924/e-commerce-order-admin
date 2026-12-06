/*
 * Purpose: Displays catalogue counts, order status counts, total sales, delayed orders, and the 5 most recent orders.
 * Works with: core/services/dashboard.service.ts, shared/data-table, shared/error-alert, and shared/loading-spinner.
 */
import { DecimalPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, OnInit, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { getErrorMessage } from '../../core/error-message';
import { DashboardSummary } from '../../core/models/dashboard.model';
import { Order } from '../../core/models/order.model';
import { DashboardService } from '../../core/services/dashboard.service';
import { DataTable, TableColumn } from '../../shared/data-table/data-table';
import { ErrorAlert } from '../../shared/error-alert/error-alert';
import { LoadingSpinner } from '../../shared/loading-spinner/loading-spinner';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [DecimalPipe, RouterLink, DataTable, ErrorAlert, LoadingSpinner],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class Dashboard implements OnInit {
  summary = signal<DashboardSummary | null>(null);
  loading = signal(false);
  errorMessage = signal('');

  readonly recentColumns: TableColumn[] = [
    { key: 'orderNumber', label: 'Order Number' },
    { key: 'customerName', label: 'Customer' },
    { key: 'orderDate', label: 'Order Date', type: 'date' },
    { key: 'orderStatus', label: 'Status', type: 'status' },
    { key: 'grandTotal', label: 'Grand Total', type: 'currency' }
  ];

  constructor(
    private dashboardService: DashboardService,
    private router: Router
  ) {}

  /**
   * Loads the dashboard summary when the page opens.
   */
  ngOnInit(): void {
    this.loadSummary();
  }

  /**
   * Fetches counts, total sales, delayed order count, and recent orders from the backend.
   * Triggered by: page load or Refresh button click. Calls: DashboardService.getSummary().
   */
  loadSummary(): void {
    this.loading.set(true);
    this.errorMessage.set('');
    this.dashboardService.getSummary().subscribe({
      next: (data) => {
        this.summary.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not load dashboard summary.'));
        this.loading.set(false);
      }
    });
  }

  /**
   * Opens the order detail page when the user clicks View on a recent order row.
   * Triggered by: DataTable View button.
   */
  onViewOrder(order: Order): void {
    this.router.navigate(['/orders', order.orderId]);
  }

  /**
   * Dismisses the error alert banner.
   */
  clearError(): void {
    this.errorMessage.set('');
  }
}
