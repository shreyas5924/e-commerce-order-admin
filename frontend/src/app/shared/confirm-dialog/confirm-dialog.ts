/*
 * Purpose: Reusable confirmation dialog before deleting a record or cancelling/changing an order.
 * Works with: All list and detail pages that require user confirmation before destructive actions.
 */
import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-confirm-dialog',
  standalone: true,
  templateUrl: './confirm-dialog.html',
  styleUrl: './confirm-dialog.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ConfirmDialog {
  @Input() visible = false;
  @Input() title = 'Confirm Action';
  @Input() message = 'Are you sure you want to continue?';
  @Input() confirmText = 'Confirm';
  @Input() confirmClass = 'btn-danger';
  @Output() confirmed = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  /**
   * Emits confirmed when the user clicks the confirm button.
   */
  onConfirm(): void {
    this.confirmed.emit();
  }

  /**
   * Emits cancelled when the user clicks Cancel or closes the dialog.
   */
  onCancel(): void {
    this.cancelled.emit();
  }
}
