/*
 * Purpose: Reactive form component for creating a new category or editing an existing one.
 * Works with: core/services/category.service.ts, shared/field-error, shared/error-alert, shared/loading-spinner, and app.routes.ts.
 */
import { ChangeDetectionStrategy, Component, OnInit, signal } from '@angular/core';
import {
  AbstractControl,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  Validators
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { getBackendFieldErrors, getErrorMessage } from '../../../core/error-message';
import { CategoryRequest } from '../../../core/models/category.model';
import { CategoryService } from '../../../core/services/category.service';
import { ErrorAlert } from '../../../shared/error-alert/error-alert';
import { FieldError } from '../../../shared/field-error/field-error';
import { LoadingSpinner } from '../../../shared/loading-spinner/loading-spinner';

/**
 * Validates that trimmed text is not empty and stays between min and max characters.
 */
function trimmedLengthValidator(min: number, max: number) {
  return (control: AbstractControl): ValidationErrors | null => {
    const raw = typeof control.value === 'string' ? control.value : '';
    const trimmed = raw.trim();
    if (trimmed.length === 0) {
      return { required: true };
    }
    if (trimmed.length < min) {
      return { minlength: { requiredLength: min, actualLength: trimmed.length } };
    }
    if (trimmed.length > max) {
      return { maxlength: { requiredLength: max, actualLength: trimmed.length } };
    }
    return null;
  };
}

@Component({
  selector: 'app-category-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, ErrorAlert, FieldError, LoadingSpinner],
  templateUrl: './category-form.html',
  styleUrl: './category-form.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class CategoryForm implements OnInit {
  categoryId = signal<number | null>(null);
  isEditMode = signal(false);
  loading = signal(false);
  saving = signal(false);
  submitted = signal(false);
  errorMessage = signal('');
  backendFieldErrors = signal<Record<string, string>>({});

  form = new FormGroup({
    categoryName: new FormControl('', {
      nonNullable: true,
      validators: [trimmedLengthValidator(2, 100)]
    }),
    description: new FormControl('', {
      nonNullable: true,
      validators: [Validators.maxLength(255)]
    }),
    active: new FormControl(true, { nonNullable: true })
  });

  constructor(
    private categoryService: CategoryService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  /**
   * Checks the route :id parameter and loads existing category data when in edit mode.
   */
  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      const parsedId = Number(idParam);
      this.categoryId.set(parsedId);
      this.isEditMode.set(true);
      this.loadCategory(parsedId);
    }
  }

  /**
   * Loads an existing category to fill the form in edit mode.
   * Triggered by: opening /categories/:id/edit. Calls: CategoryService.getCategoryById().
   */
  loadCategory(id: number): void {
    this.loading.set(true);
    this.errorMessage.set('');
    this.categoryService.getCategoryById(id).subscribe({
      next: (category) => {
        this.form.patchValue({
          categoryName: category.categoryName,
          description: category.description ?? '',
          active: category.active
        });
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(getErrorMessage(err, 'Could not load category details.'));
        this.loading.set(false);
      }
    });
  }

  /**
   * Validates the form and saves either a new category (POST) or edits an existing one (PUT).
   * Triggered by: Save Category button click.
   * Calls: CategoryService.createCategory() or CategoryService.updateCategory().
   */
  saveCategory(): void {
    this.submitted.set(true);
    this.form.markAllAsTouched();
    this.errorMessage.set('');
    this.backendFieldErrors.set({});

    if (this.form.invalid) {
      return;
    }

    const raw = this.form.getRawValue();
    const trimmedDesc = raw.description.trim();
    const request: CategoryRequest = {
      categoryName: raw.categoryName.trim(),
      description: trimmedDesc.length > 0 ? trimmedDesc : null,
      active: raw.active
    };

    this.saving.set(true);
    const id = this.categoryId();
    if (this.isEditMode() && id !== null) {
      this.categoryService.updateCategory(id, request).subscribe({
        next: () => {
          this.saving.set(false);
          this.router.navigate(['/categories']);
        },
        error: (err) => {
          this.saving.set(false);
          this.backendFieldErrors.set(getBackendFieldErrors(err));
          this.errorMessage.set(getErrorMessage(err, 'Could not update category.'));
        }
      });
    } else {
      this.categoryService.createCategory(request).subscribe({
        next: () => {
          this.saving.set(false);
          this.router.navigate(['/categories']);
        },
        error: (err) => {
          this.saving.set(false);
          this.backendFieldErrors.set(getBackendFieldErrors(err));
          this.errorMessage.set(getErrorMessage(err, 'Could not create category.'));
        }
      });
    }
  }

  /**
   * Returns the validation message for a form field, or an empty string if valid/untouched.
   */
  getError(fieldName: 'categoryName' | 'description'): string {
    const backendMessage = this.backendFieldErrors()[fieldName];
    if (backendMessage) {
      return backendMessage;
    }

    const control = this.form.controls[fieldName];
    if (!control.invalid || (!control.touched && !this.submitted())) {
      return '';
    }

    if (fieldName === 'categoryName') {
      if (control.hasError('required')) {
        return 'Category name is required.';
      }
      if (control.hasError('minlength')) {
        return 'Category name must be at least 2 characters.';
      }
      if (control.hasError('maxlength')) {
        return 'Category name must be 100 characters or less.';
      }
    }

    if (fieldName === 'description' && control.hasError('maxlength')) {
      return 'Description must be 255 characters or less.';
    }

    return 'Invalid value.';
  }

  /**
   * Clears the alert banner when dismissed by the user.
   */
  clearError(): void {
    this.errorMessage.set('');
  }
}
