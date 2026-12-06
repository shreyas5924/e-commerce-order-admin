/*
 * Purpose: Fetches dashboard summary counts, sales totals, delayed order counts, and recent orders.
 * Works with: core/api-url.ts, core/models/dashboard.model.ts, pages/dashboard/dashboard.ts, and backend DashboardController.java.
 */
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api-url';
import { DashboardSummary } from '../models/dashboard.model';

@Injectable({
  providedIn: 'root'
})
export class DashboardService {
  private readonly url = `${API_URL}/dashboard/summary`;

  constructor(private http: HttpClient) {}

  /**
   * Loads the dashboard summary payload from the backend.
   * Called by: Dashboard.loadSummary() in pages/dashboard/dashboard.ts
   * Calls: GET http://localhost:8080/api/dashboard/summary -> DashboardController.getSummary()
   */
  getSummary(): Observable<DashboardSummary> {
    return this.http.get<DashboardSummary>(this.url);
  }
}
