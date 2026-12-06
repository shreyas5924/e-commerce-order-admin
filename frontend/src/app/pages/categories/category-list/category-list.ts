/*
 * Purpose: Displays the searchable list of categories with View, Edit, Deactivate, and Delete actions.
 * Works with: core/services/category.service.ts, shared/data-table, shared/confirm-dialog, shared/error-alert, and shared/loading-spinner.
 */
import { ChangeDetectionStrategy, Component, OnInit, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { getErrorMessage } from '../../../core/error-message';
import { Category } from '../../../core/models/category.model';
import { CategoryService } from '../../../core/services/category.service';
import { ConfirmDialog } from '../../../shared/confirm-dialog/confirm-dialog';
import { DataTable, TableColumn } from '../../../shared/data-table/data-table';
import { ErrorAlert } from '../../../shared/error-alert/error-alert';
import { LoadingSpinner } from '../../../shared/loading-spinner/loading-spinner';

@Component({
  selector: 'app-category-list',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, DataTable, ConfirmDialog, ErrorAlert, LoadingSpinner],
  templateUrl: './category-list.html',
  styleUrl: './category-list.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class CategoryList implements OnInit {
  categories = signal<Category[]>([]);
  loading = signal(false);
  errorMessage = signal('');

  confirmVisible = signal(false);
  confirmTitle = signal('');
  confirmMessage = signal('');
  confirmButtonText = signal('Confirm');
  confirmButtonClass = signal('btn-danger');
  private pendingCategory = signal<Category | null>(null);
  private pendingAction = signal<'delete' | 'deactivate' | null>(null);

  searchForm = new FormGroup({
    search: new FormControl('', { nonNullable: true })
  });

  readonly columns: TableColumn[] = [
    { key: 'categoryId', label: 'ID' },
    { key: 'categoryName', label: 'Category Name' },
    { key: 'description', label: 'Description' },
    { key: 'active', label: 'Status', type: 'active' }
  ];

  constructor(
    private categoryService: CategoryService,
    private router: Router
  ) {}

  /**
   * Loads the category list when the page opens.
   */
  ngOnInit(): void {
    this.loadCategories();
  }

  /**
   * Fetches categories from the backend using the current search text.
   * Triggered by: page load, Search button click, or list refresh after delete/deactivate.
   * Calls: CategoryService.getCategories().
   */
  loadCategories(): void {
    this.loading.set(true);
    this.errorMessage.set('');
    this.categoryService.getCategories(this.searchForm.controls.search.value).subscribe({
      next: (data) => {
        this.categories.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not load categories.'));
        this.loading.set(false);
      }
    });
  }

  /**
   * Runs a filtered search when the user submits the search bar.
   * Triggered by: Search form submit. Calls: loadCategories() -> CategoryService.getCategories().
   */
  onSearch(): void {
    this.loadCategories();
  }

  /**
   * Clears the search box and reloads all categories.
   * Triggered by: Clear button click. Calls: loadCategories() -> CategoryService.getCategories().
   */
  onClearSearch(): void {
    this.searchForm.reset();
    this.loadCategories();
  }

  /**
   * Opens the category detail page when the user clicks View on a row.
   * Triggered by: DataTable View button. Navigates to /categories/:id.
   */
  onView(category: Category): void {
    this.router.navigate(['/categories', category.categoryId]);
  }

  /**
   * Opens the category edit form when the user clicks Edit on a row.
   * Triggered by: DataTable Edit button. Navigates to /categories/:id/edit.
   */
  onEdit(category: Category): void {
    this.router.navigate(['/categories', category.categoryId, 'edit']);
  }

  /**
   * Opens a confirmation dialog before deactivating an active category.
   * Triggered by: DataTable Deactivate button.
   */
  askDeactivate(category: Category): void {
    this.pendingCategory.set(category);
    this.pendingAction.set('deactivate');
    this.confirmTitle.set('Deactivate Category');
    this.confirmMessage.set(
      `Deactivate "${category.categoryName}"? Existing products remain, but new products cannot be added to it.`
    );
    this.confirmButtonText.set('Deactivate');
    this.confirmButtonClass.set('btn-warning');
    this.confirmVisible.set(true);
  }

  /**
   * Opens a confirmation dialog before deleting a category.
   * Triggered by: DataTable Delete button.
   */
  askDelete(category: Category): void {
    this.pendingCategory.set(category);
    this.pendingAction.set('delete');
    this.confirmTitle.set('Delete Category');
    this.confirmMessage.set(`Delete category "${category.categoryName}"? This cannot be undone.`);
    this.confirmButtonText.set('Delete');
    this.confirmButtonClass.set('btn-danger');
    this.confirmVisible.set(true);
  }

  /**
   * Closes the confirmation dialog without making any API call.
   * Triggered by: ConfirmDialog Cancel button.
   */
  cancelDialog(): void {
    this.confirmVisible.set(false);
    this.pendingCategory.set(null);
    this.pendingAction.set(null);
  }

  /**
   * Executes the confirmed delete or deactivate action against the backend.
   * Triggered by: ConfirmDialog Confirm button.
   * Calls: CategoryService.deleteCategory() or CategoryService.updateCategory().
   */
  confirmAction(): void {
    const target = this.pendingCategory();
    const action = this.pendingAction();
    this.confirmVisible.set(false);

    if (!target || !action) {
      return;
    }

    this.errorMessage.set('');
    if (action === 'delete') {
      this.categoryService.deleteCategory(target.categoryId).subscribe({
        next: () => {
          this.loadCategories();
        },
        error: (err) => {
          this.errorMessage.set(getErrorMessage(err, 'Could not delete category.'));
        }
      });
    } else if (action === 'deactivate') {
      this.categoryService
        .updateCategory(target.categoryId, {
          categoryName: target.categoryName,
          description: target.description,
          active: false
        })
        .subscribe({
          next: () => {
            this.loadCategories();
          },
          error: (err) => {
            this.errorMessage.set(getErrorMessage(err, 'Could not deactivate category.'));
          }
        });
    }
  }

  /**
   * Clears the error alert banner when the user dismisses it.
   */
  clearError(): void {
    this.errorMessage.set('');
  }
}
