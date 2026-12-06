/*
 * Purpose: Displays full details of one product with Edit, Deactivate, and Delete actions.
 * Works with: core/services/product.service.ts, shared/status-badge, shared/confirm-dialog, shared/error-alert, and shared/loading-spinner.
 */
import { DecimalPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { getErrorMessage } from '../../../core/error-message';
import { Product } from '../../../core/models/product.model';
import { ProductService } from '../../../core/services/product.service';
import { ConfirmDialog } from '../../../shared/confirm-dialog/confirm-dialog';
import { ErrorAlert } from '../../../shared/error-alert/error-alert';
import { LoadingSpinner } from '../../../shared/loading-spinner/loading-spinner';
import { StatusBadge } from '../../../shared/status-badge/status-badge';

@Component({
  selector: 'app-product-detail',
  standalone: true,
  imports: [DecimalPipe, RouterLink, StatusBadge, ConfirmDialog, ErrorAlert, LoadingSpinner],
  templateUrl: './product-detail.html',
  styleUrl: './product-detail.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ProductDetail implements OnInit {
  product = signal<Product | null>(null);
  loading = signal(false);
  errorMessage = signal('');

  confirmVisible = signal(false);
  confirmTitle = signal('');
  confirmMessage = signal('');
  confirmButtonText = signal('Confirm');
  confirmButtonClass = signal('btn-danger');
  private pendingAction = signal<'delete' | 'deactivate' | null>(null);

  constructor(
    private productService: ProductService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  /**
   * Loads the product matching the :id route parameter.
   */
  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.loadProduct(Number(idParam));
    }
  }

  /**
   * Fetches a single product by ID from the backend.
   * Triggered by: opening /products/:id or deactivating the product.
   * Calls: ProductService.getProductById().
   */
  loadProduct(id: number): void {
    this.loading.set(true);
    this.errorMessage.set('');
    this.productService.getProductById(id).subscribe({
      next: (data) => {
        this.product.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not load product.'));
        this.loading.set(false);
      }
    });
  }

  /**
   * Opens confirmation dialog before deactivating the product.
   * Triggered by: Deactivate button click.
   */
  askDeactivate(): void {
    const current = this.product();
    if (!current) {
      return;
    }
    this.pendingAction.set('deactivate');
    this.confirmTitle.set('Deactivate Product');
    this.confirmMessage.set(`Deactivate "${current.productName}" (${current.sku})?`);
    this.confirmButtonText.set('Deactivate');
    this.confirmButtonClass.set('btn-warning');
    this.confirmVisible.set(true);
  }

  /**
   * Opens confirmation dialog before deleting the product.
   * Triggered by: Delete button click.
   */
  askDelete(): void {
    const current = this.product();
    if (!current) {
      return;
    }
    this.pendingAction.set('delete');
    this.confirmTitle.set('Delete Product');
    this.confirmMessage.set(`Delete "${current.productName}" (${current.sku})?`);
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
   * Executes the confirmed delete or deactivate action.
   * Triggered by: ConfirmDialog Confirm button.
   * Calls: ProductService.deleteProduct() or ProductService.updateProduct().
   */
  confirmAction(): void {
    const current = this.product();
    const action = this.pendingAction();
    this.confirmVisible.set(false);

    if (!current || !action) {
      return;
    }

    this.errorMessage.set('');
    if (action === 'delete') {
      this.productService.deleteProduct(current.productId).subscribe({
        next: () => {
          this.router.navigate(['/products']);
        },
        error: (err) => {
          this.errorMessage.set(getErrorMessage(err, 'Could not delete product.'));
        }
      });
    } else if (action === 'deactivate') {
      this.productService
        .updateProduct(current.productId, {
          sku: current.sku,
          productName: current.productName,
          categoryId: current.categoryId,
          unitPrice: current.unitPrice,
          stockQuantity: current.stockQuantity,
          description: current.description,
          active: false
        })
        .subscribe({
          next: (updated) => {
            this.product.set(updated);
          },
          error: (err) => {
            this.errorMessage.set(getErrorMessage(err, 'Could not deactivate product.'));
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
