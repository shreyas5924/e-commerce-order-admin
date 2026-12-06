/*
 * Purpose: REST controller exposing the dashboard summary endpoint under /api/dashboard/summary.
 * Works with: service/DashboardService.java, dto/DashboardResponse.java, and exception/GlobalExceptionHandler.java.
 */
package com.example.orderadmin.controller;

import com.example.orderadmin.dto.DashboardResponse;
import com.example.orderadmin.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// @RestController handles REST requests and writes JSON responses.
// @RequestMapping sets "/api/dashboard" as the base path for dashboard endpoints.
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Injects DashboardService through the constructor.
     *
     * @param dashboardService service aggregating counts, sales totals, and recent orders
     */
    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * Returns all dashboard summary metrics and the 5 most recent orders.
     * Request comes from: Angular dashboard page -> DashboardService.getSummary() (or Postman)
     * API: GET /api/dashboard/summary
     * Calls next: DashboardService.getSummary()
     * Returns: 200 OK with DashboardResponse JSON.
     *
     * @return HTTP 200 response containing dashboard counts and recent orders
     */
    @GetMapping("/summary")
    public ResponseEntity<DashboardResponse> getSummary() {
        DashboardResponse summary = dashboardService.getSummary();
        return ResponseEntity.ok(summary);
    }
}
