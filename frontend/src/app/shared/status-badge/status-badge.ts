/*
 * Purpose: Renders a colored Bootstrap badge for order statuses (DRAFT, CONFIRMED, FULFILLED, CANCELLED)
 *          or Active/Inactive labels.
 * Works with: pages/dashboard, pages/orders, and shared/data-table.
 */
import { ChangeDetectionStrategy, Component, Input } from '@angular/core';

@Component({
  selector: 'app-status-badge',
  standalone: true,
  templateUrl: './status-badge.html',
  styleUrl: './status-badge.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class StatusBadge {
  @Input() status = '';

  /**
   * Maps each status string to a Bootstrap badge color class.
   */
  getBadgeClass(): string {
    if (this.status === 'CONFIRMED') {
      return 'bg-primary';
    }
    if (this.status === 'FULFILLED' || this.status === 'ACTIVE') {
      return 'bg-success';
    }
    if (this.status === 'CANCELLED') {
      return 'bg-danger';
    }
    return 'bg-secondary';
  }
}
