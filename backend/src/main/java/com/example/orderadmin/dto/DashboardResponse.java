/*
 * Purpose: Response DTO holding all counts, total sales, delayed order count, and recent orders for the dashboard.
 * Works with: service/DashboardService.java, controller/DashboardController.java, and dto/OrderResponse.java.
 */
package com.example.orderadmin.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class DashboardResponse {

    private long totalCategories;
    private long activeProducts;
    private long totalCustomers;
    private long draftOrders;
    private long confirmedOrders;
    private long fulfilledOrders;
    private long cancelledOrders;
    private BigDecimal totalSales;
    private long delayedOrders;
    private List<OrderResponse> recentOrders = new ArrayList<>();

    /**
     * Default constructor.
     */
    public DashboardResponse() {
    }

    /**
     * Creates a DashboardResponse populated with all summary counts and recent orders.
     */
    public DashboardResponse(
            long totalCategories,
            long activeProducts,
            long totalCustomers,
            long draftOrders,
            long confirmedOrders,
            long fulfilledOrders,
            long cancelledOrders,
            BigDecimal totalSales,
            long delayedOrders,
            List<OrderResponse> recentOrders) {
        this.totalCategories = totalCategories;
        this.activeProducts = activeProducts;
        this.totalCustomers = totalCustomers;
        this.draftOrders = draftOrders;
        this.confirmedOrders = confirmedOrders;
        this.fulfilledOrders = fulfilledOrders;
        this.cancelledOrders = cancelledOrders;
        this.totalSales = totalSales;
        this.delayedOrders = delayedOrders;
        this.recentOrders = recentOrders;
    }

    /**
     * Returns total number of categories.
     */
    public long getTotalCategories() {
        return totalCategories;
    }

    /**
     * Sets total number of categories.
     */
    public void setTotalCategories(long totalCategories) {
        this.totalCategories = totalCategories;
    }

    /**
     * Returns count of active products.
     */
    public long getActiveProducts() {
        return activeProducts;
    }

    /**
     * Sets count of active products.
     */
    public void setActiveProducts(long activeProducts) {
        this.activeProducts = activeProducts;
    }

    /**
     * Returns total number of customers.
     */
    public long getTotalCustomers() {
        return totalCustomers;
    }

    /**
     * Sets total number of customers.
     */
    public void setTotalCustomers(long totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    /**
     * Returns count of DRAFT orders.
     */
    public long getDraftOrders() {
        return draftOrders;
    }

    /**
     * Sets count of DRAFT orders.
     */
    public void setDraftOrders(long draftOrders) {
        this.draftOrders = draftOrders;
    }

    /**
     * Returns count of CONFIRMED orders.
     */
    public long getConfirmedOrders() {
        return confirmedOrders;
    }

    /**
     * Sets count of CONFIRMED orders.
     */
    public void setConfirmedOrders(long confirmedOrders) {
        this.confirmedOrders = confirmedOrders;
    }

    /**
     * Returns count of FULFILLED orders.
     */
    public long getFulfilledOrders() {
        return fulfilledOrders;
    }

    /**
     * Sets count of FULFILLED orders.
     */
    public void setFulfilledOrders(long fulfilledOrders) {
        this.fulfilledOrders = fulfilledOrders;
    }

    /**
     * Returns count of CANCELLED orders.
     */
    public long getCancelledOrders() {
        return cancelledOrders;
    }

    /**
     * Sets count of CANCELLED orders.
     */
    public void setCancelledOrders(long cancelledOrders) {
        this.cancelledOrders = cancelledOrders;
    }

    /**
     * Returns total sales across CONFIRMED and FULFILLED orders.
     */
    public BigDecimal getTotalSales() {
        return totalSales;
    }

    /**
     * Sets total sales across CONFIRMED and FULFILLED orders.
     */
    public void setTotalSales(BigDecimal totalSales) {
        this.totalSales = totalSales;
    }

    /**
     * Returns count of delayed DRAFT or CONFIRMED orders older than 3 days.
     */
    public long getDelayedOrders() {
        return delayedOrders;
    }

    /**
     * Sets count of delayed orders.
     */
    public void setDelayedOrders(long delayedOrders) {
        this.delayedOrders = delayedOrders;
    }

    /**
     * Returns up to 5 most recent orders.
     */
    public List<OrderResponse> getRecentOrders() {
        return recentOrders;
    }

    /**
     * Sets up to 5 most recent orders.
     */
    public void setRecentOrders(List<OrderResponse> recentOrders) {
        this.recentOrders = recentOrders;
    }
}
