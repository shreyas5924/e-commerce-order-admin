/*
 * Purpose: Root Angular application configuration providing the router and HttpClient without zone.js.
 * Works with: main.ts, app.routes.ts, and all core/services/*.service.ts classes.
 */
import { provideHttpClient } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    // Registers Angular HttpClient for all backend API services.
    provideHttpClient()
  ]
};
