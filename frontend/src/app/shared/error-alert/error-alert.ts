/*
 * Purpose: Displays API or validation errors in a dismissible Bootstrap alert banner.
 * Works with: core/error-message.ts and all page components.
 */
import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-error-alert',
  standalone: true,
  templateUrl: './error-alert.html',
  styleUrl: './error-alert.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ErrorAlert {
  @Input() message = '';
  @Output() dismissed = new EventEmitter<void>();

  /**
   * Notifies the parent page component when the user clicks the alert close button.
   */
  onDismiss(): void {
    this.dismissed.emit();
  }
}
