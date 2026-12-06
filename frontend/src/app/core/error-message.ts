/*
 * Purpose: Converts HTTP error responses from the Spring Boot GlobalExceptionHandler into readable messages.
 * Works with: shared/error-alert/error-alert.ts and all page components when an API call fails.
 */
import { HttpErrorResponse } from '@angular/common/http';

/**
 * Turns an Angular HttpErrorResponse or unknown error into a plain-English message for the user.
 *
 * @param error error object caught inside subscribe({ error })
 * @param fallback default message if the server did not send details
 * @returns readable error string for ErrorAlert
 */
export function getErrorMessage(error: unknown, fallback = 'Request failed. Please try again.'): string {
  if (!(error instanceof HttpErrorResponse)) {
    return fallback;
  }

  // Status 0 means the browser could not reach the backend server (for example, Spring Boot is stopped).
  if (error.status === 0) {
    return 'Cannot connect to the backend server at http://localhost:8080. Please check that Spring Boot is running.';
  }

  const body = error.error;
  if (body && typeof body === 'object') {
    const fieldErrors = body.fieldErrors as Record<string, string> | undefined;
    if (fieldErrors) {
      const messages: string[] = [];
      for (const key of Object.keys(fieldErrors)) {
        messages.push(fieldErrors[key]);
      }
      if (messages.length > 0) {
        return messages.join(' ');
      }
    }

    if (typeof body.message === 'string' && body.message.trim().length > 0) {
      return body.message;
    }
  }

  return fallback;
}

/**
 * Extracts per-field validation errors returned by Spring Boot (ApiError.fieldErrors).
 *
 * @param error error object caught inside subscribe({ error })
 * @returns map of field name to backend error message
 */
export function getBackendFieldErrors(error: unknown): Record<string, string> {
  if (error instanceof HttpErrorResponse && error.error && typeof error.error === 'object') {
    const fieldErrors = error.error.fieldErrors as Record<string, string> | undefined;
    if (fieldErrors) {
      return fieldErrors;
    }
  }
  return {};
}
