/*
 * Purpose: Displays full details of a single category with Edit, Deactivate, and Delete actions.
 * Works with: core/services/category.service.ts, shared/status-badge, shared/confirm-dialog, shared/error-alert, and shared/loading-spinner.
 */
import { ChangeDetectionStrategy, Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { getErrorMessage } from '../../../core/error-message';
import { Category } from '../../../core/models/category.model';
import { CategoryService } from '../../../core/services/category.service';
import { ConfirmDialog } from '../../../shared/confirm-dialog/confirm-dialog';
import { ErrorAlert } from '../../../shared/error-alert/error-alert';
import { LoadingSpinner } from '../../../shared/loading-spinner/loading-spinner';
import { StatusBadge } from '../../../shared/status-badge/status-badge';

@Component({
  selector: 'app-category-detail',
  standalone: true,
  imports: [RouterLink, StatusBadge, ConfirmDialog, ErrorAlert, LoadingSpinner],
  templateUrl: './category-detail.html',
  styleUrl: './category-detail.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class CategoryDetail implements OnInit {
  category = signal<Category | null>(null);
  loading = signal(false);
  errorMessage = signal('');

  confirmVisible = signal(false);
  confirmTitle = signal('');
  confirmMessage = signal('');
  confirmButtonText = signal('Confirm');
  confirmButtonClass = signal('btn-danger');
  private pendingAction = signal<'delete' | 'deactivate' | null>(null);

  constructor(
    private categoryService: CategoryService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  /**
   * Reads the :id route parameter and loads the category details.
   */
  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.loadCategory(Number(idParam));
    }
  }

  /**
   * Fetches a single category by ID from the backend.
   * Triggered by: opening /categories/:id or after deactivating the category.
   * Calls: CategoryService.getCategoryById().
   */
  loadCategory(id: number): void {
    this.loading.set(true);
    this.errorMessage.set('');
    this.categoryService.getCategoryById(id).subscribe({
      next: (data) => {
        this.category.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not load category.'));
        this.loading.set(false);
      }
    });
  }

  /**
   * Opens confirmation dialog before deactivating the category.
   * Triggered by: Deactivate button click.
   */
  askDeactivate(): void {
    const current = this.category();
    if (!current) {
      return;
    }
    this.pendingAction.set('deactivate');
    this.confirmTitle.set('Deactivate Category');
    this.confirmMessage.set(`Deactivate "${current.categoryName}"?`);
    this.confirmButtonText.set('Deactivate');
    this.confirmButtonClass.set('btn-warning');
    this.confirmVisible.set(true);
  }

  /**
   * Opens confirmation dialog before deleting the category.
   * Triggered by: Delete button click.
   */
  askDelete(): void {
    const current = this.category();
    if (!current) {
      return;
    }
    this.pendingAction.set('delete');
    this.confirmTitle.set('Delete Category');
    this.confirmMessage.set(`Delete category "${current.categoryName}"?`);
    this.confirmButtonText.set('Delete');
    this.confirmButtonClass.set('btn-danger');
    this.confirmVisible.set(true);
  }

  /**
   * Closes the confirmation modal without making changes.
   */
  cancelDialog(): void {
    this.confirmVisible.set(false);
    this.pendingAction.set(null);
  }

  /**
   * Executes the confirmed deactivate or delete request against the backend.
   * Triggered by: ConfirmDialog Confirm button.
   * Calls: CategoryService.updateCategory() or CategoryService.deleteCategory().
   */
  confirmAction(): void {
    const current = this.category();
    const action = this.pendingAction();
    this.confirmVisible.set(false);

    if (!current || !action) {
      return;
    }

    this.errorMessage.set('');
    if (action === 'delete') {
      this.categoryService.deleteCategory(current.categoryId).subscribe({
        next: () => {
          this.router.navigate(['/categories']);
        },
        error: (err) => {
          this.errorMessage.set(getErrorMessage(err, 'Could not delete category.'));
        }
      });
    } else if (action === 'deactivate') {
      this.categoryService
        .updateCategory(current.categoryId, {
          categoryName: current.categoryName,
          description: current.description,
          active: false
        })
        .subscribe({
          next: (updated) => {
            this.category.set(updated);
          },
          error: (err) => {
            this.errorMessage.set(getErrorMessage(err, 'Could not deactivate category.'));
          }
        });
    }
  }

  /**
   * Dismisses the error alert banner.
   */
  clearError(): void {
    this.errorMessage.set('');
  }
}
