/*
 * Purpose: Reusable Bootstrap table component displaying columns, formatted values, status badges, and row action buttons.
 * Works with: shared/status-badge/status-badge.ts and all list pages (categories, products, customers, orders).
 */
import { DatePipe, DecimalPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { StatusBadge } from '../status-badge/status-badge';

export interface TableColumn {
  key: string;
  label: string;
  type?: 'text' | 'currency' | 'date' | 'status' | 'active';
}

@Component({
  selector: 'app-data-table',
  standalone: true,
  imports: [DatePipe, DecimalPipe, StatusBadge],
  templateUrl: './data-table.html',
  styleUrl: './data-table.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class DataTable {
  @Input() columns: TableColumn[] = [];
  // Only the reusable table rows use any[] so every list page can share one table component.
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  @Input() rows: any[] = [];
  @Input() emptyMessage = 'No records found.';
  @Input() showView = true;
  @Input() showEdit = true;
  @Input() showDeactivate = false;
  @Input() showDelete = true;

  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  @Output() viewRow = new EventEmitter<any>();
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  @Output() editRow = new EventEmitter<any>();
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  @Output() deactivateRow = new EventEmitter<any>();
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  @Output() deleteRow = new EventEmitter<any>();

  /**
   * Emits the selected row when the View button is clicked.
   */
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  onView(row: any): void {
    this.viewRow.emit(row);
  }

  /**
   * Emits the selected row when the Edit button is clicked.
   */
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  onEdit(row: any): void {
    this.editRow.emit(row);
  }

  /**
   * Emits the selected row when the Deactivate button is clicked.
   */
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  onDeactivate(row: any): void {
    this.deactivateRow.emit(row);
  }

  /**
   * Emits the selected row when the Delete button is clicked.
   */
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  onDelete(row: any): void {
    this.deleteRow.emit(row);
  }

  /**
   * Returns true if at least one row action button is enabled.
   */
  hasActions(): boolean {
    return this.showView || this.showEdit || this.showDeactivate || this.showDelete;
  }
}
