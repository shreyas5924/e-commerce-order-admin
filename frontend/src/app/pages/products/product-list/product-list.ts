/*
 * Purpose: Displays the searchable and category-filterable product list with View, Edit, Deactivate, and Delete actions.
 * Works with: core/services/product.service.ts, core/services/category.service.ts, shared/data-table, shared/confirm-dialog, and shared/error-alert.
 */
import { ChangeDetectionStrategy, Component, OnInit, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { getErrorMessage } from '../../../core/error-message';
import { Category } from '../../../core/models/category.model';
import { Product } from '../../../core/models/product.model';
import { CategoryService } from '../../../core/services/category.service';
import { ProductService } from '../../../core/services/product.service';
import { ConfirmDialog } from '../../../shared/confirm-dialog/confirm-dialog';
import { DataTable, TableColumn } from '../../../shared/data-table/data-table';
import { ErrorAlert } from '../../../shared/error-alert/error-alert';
import { LoadingSpinner } from '../../../shared/loading-spinner/loading-spinner';

@Component({
  selector: 'app-product-list',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, DataTable, ConfirmDialog, ErrorAlert, LoadingSpinner],
  templateUrl: './product-list.html',
  styleUrl: './product-list.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ProductList implements OnInit {
  products = signal<Product[]>([]);
  categories = signal<Category[]>([]);
  loading = signal(false);
  errorMessage = signal('');

  confirmVisible = signal(false);
  confirmTitle = signal('');
  confirmMessage = signal('');
  confirmButtonText = signal('Confirm');
  confirmButtonClass = signal('btn-danger');
  private pendingProduct = signal<Product | null>(null);
  private pendingAction = signal<'delete' | 'deactivate' | null>(null);

  filterForm = new FormGroup({
    search: new FormControl('', { nonNullable: true }),
    categoryId: new FormControl('', { nonNullable: true })
  });

  readonly columns: TableColumn[] = [
    { key: 'sku', label: 'SKU' },
    { key: 'productName', label: 'Product Name' },
    { key: 'categoryName', label: 'Category' },
    { key: 'unitPrice', label: 'Unit Price', type: 'currency' },
    { key: 'stockQuantity', label: 'Stock' },
    { key: 'active', label: 'Status', type: 'active' }
  ];

  constructor(
    private productService: ProductService,
    private categoryService: CategoryService,
    private router: Router
  ) {}

  /**
   * Loads categories for the filter dropdown and the initial product table on page load.
   */
  ngOnInit(): void {
    this.loadCategories();
    this.loadProducts();
  }

  /**
   * Loads categories for the category filter dropdown.
   * Triggered by: page load. Calls: CategoryService.getCategories().
   */
  loadCategories(): void {
    this.categoryService.getCategories().subscribe({
      next: (data) => {
        this.categories.set(data);
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not load categories.'));
      }
    });
  }

  /**
   * Loads products from the backend matching the search box and selected category.
   * Triggered by: page load, Search submit, Clear click, or after delete/deactivate.
   * Calls: ProductService.getProducts().
   */
  loadProducts(): void {
    this.loading.set(true);
    this.errorMessage.set('');
    const searchText = this.filterForm.controls.search.value;
    const rawCat = this.filterForm.controls.categoryId.value;
    const categoryId = rawCat ? Number(rawCat) : null;

    this.productService.getProducts(searchText, categoryId).subscribe({
      next: (data) => {
        this.products.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not load products.'));
        this.loading.set(false);
      }
    });
  }

  /**
   * Applies the search and category filter.
   * Triggered by: Filter form submit or category dropdown change. Calls: loadProducts().
   */
  onFilter(): void {
    this.loadProducts();
  }

  /**
   * Resets search and category filter inputs and reloads all products.
   * Triggered by: Clear button click. Calls: loadProducts().
   */
  onClearFilter(): void {
    this.filterForm.reset({ search: '', categoryId: '' });
    this.loadProducts();
  }

  /**
   * Navigates to the product detail page.
   * Triggered by: DataTable View button.
   */
  onView(product: Product): void {
    this.router.navigate(['/products', product.productId]);
  }

  /**
   * Navigates to the product edit page.
   * Triggered by: DataTable Edit button.
   */
  onEdit(product: Product): void {
    this.router.navigate(['/products', product.productId, 'edit']);
  }

  /**
   * Opens the confirmation modal before deactivating a product.
   * Triggered by: DataTable Deactivate button.
   */
  askDeactivate(product: Product): void {
    this.pendingProduct.set(product);
    this.pendingAction.set('deactivate');
    this.confirmTitle.set('Deactivate Product');
    this.confirmMessage.set(`Deactivate "${product.productName}" (${product.sku})?`);
    this.confirmButtonText.set('Deactivate');
    this.confirmButtonClass.set('btn-warning');
    this.confirmVisible.set(true);
  }

  /**
   * Opens the confirmation modal before deleting a product.
   * Triggered by: DataTable Delete button.
   */
  askDelete(product: Product): void {
    this.pendingProduct.set(product);
    this.pendingAction.set('delete');
    this.confirmTitle.set('Delete Product');
    this.confirmMessage.set(`Delete "${product.productName}" (${product.sku})?`);
    this.confirmButtonText.set('Delete');
    this.confirmButtonClass.set('btn-danger');
    this.confirmVisible.set(true);
  }

  /**
   * Closes the confirmation modal without making changes.
   */
  cancelDialog(): void {
    this.confirmVisible.set(false);
    this.pendingProduct.set(null);
    this.pendingAction.set(null);
  }

  /**
   * Performs the confirmed delete or deactivate call on the backend.
   * Triggered by: ConfirmDialog Confirm button.
   * Calls: ProductService.deleteProduct() or ProductService.updateProduct().
   */
  confirmAction(): void {
    const target = this.pendingProduct();
    const action = this.pendingAction();
    this.confirmVisible.set(false);

    if (!target || !action) {
      return;
    }

    this.errorMessage.set('');
    if (action === 'delete') {
      this.productService.deleteProduct(target.productId).subscribe({
        next: () => {
          this.loadProducts();
        },
        error: (err) => {
          this.errorMessage.set(getErrorMessage(err, 'Could not delete product.'));
        }
      });
    } else if (action === 'deactivate') {
      this.productService
        .updateProduct(target.productId, {
          sku: target.sku,
          productName: target.productName,
          categoryId: target.categoryId,
          unitPrice: target.unitPrice,
          stockQuantity: target.stockQuantity,
          description: target.description,
          active: false
        })
        .subscribe({
          next: () => {
            this.loadProducts();
          },
          error: (err) => {
            this.errorMessage.set(getErrorMessage(err, 'Could not deactivate product.'));
          }
        });
    }
  }

  /**
   * Clears the error alert banner when dismissed.
   */
  clearError(): void {
    this.errorMessage.set('');
  }
}
