/*
 * Purpose: Shows a red validation error message underneath a form field.
 * Works with: Reactive Forms inside all form page components (passed as a string input for OnPush compatibility).
 */
import { ChangeDetectionStrategy, Component, Input } from '@angular/core';

@Component({
  selector: 'app-field-error',
  standalone: true,
  templateUrl: './field-error.html',
  styleUrl: './field-error.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class FieldError {
  @Input() message = '';
}
