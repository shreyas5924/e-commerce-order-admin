/*
 * Purpose: Reusable Bootstrap spinner shown while waiting for backend HTTP requests.
 * Works with: All page components in pages/*.
 */
import { ChangeDetectionStrategy, Component, Input } from '@angular/core';

@Component({
  selector: 'app-loading-spinner',
  standalone: true,
  templateUrl: './loading-spinner.html',
  styleUrl: './loading-spinner.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class LoadingSpinner {
  @Input() message = 'Loading...';
}
