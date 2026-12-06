/*
 * Purpose: Calculates order line totals, subtotal, tax amount, and grand total using BigDecimal.
 * Works with: application.properties (app.tax-rate), entity/SalesOrder.java, entity/OrderItem.java,
 *             service/SalesOrderService.java, and service/OrderItemService.java.
 */
package com.example.orderadmin.service;

import com.example.orderadmin.entity.OrderItem;
import com.example.orderadmin.entity.SalesOrder;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

// @Service registers this helper as a Spring bean shared by SalesOrderService and OrderItemService.
@Service
public class OrderCalculationService {

    private final BigDecimal taxRate;

    /**
     * Reads app.tax-rate from application.properties (defaults to 0.18 if omitted).
     *
     * @param taxRate configured decimal tax rate (for example 0.18 for 18%)
     */
    // @Value injects a setting value from application.properties into the constructor parameter.
    public OrderCalculationService(@Value("${app.tax-rate:0.18}") BigDecimal taxRate) {
        this.taxRate = taxRate;
    }

    /**
     * Calculates lineTotal = unitPrice * quantity, rounded to 2 decimal places (HALF_UP).
     *
     * @param unitPrice price per unit copied from the product
     * @param quantity number of units ordered
     * @return calculated line total
     */
    public BigDecimal calculateLineTotal(BigDecimal unitPrice, int quantity) {
        return unitPrice
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Recalculates every item line total plus the order's subtotal, taxAmount, and grandTotal.
     *
     * @param order sales order whose totals should be updated
     */
    public void recalculateOrderTotals(SalesOrder order) {
        BigDecimal subtotal = BigDecimal.ZERO;
        List<OrderItem> items = order.getItems();

        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);
            BigDecimal lineTotal = calculateLineTotal(item.getUnitPrice(), item.getQuantity());
            item.setLineTotal(lineTotal);
            subtotal = subtotal.add(lineTotal);
        }

        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal taxAmount = subtotal.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal grandTotal = subtotal.add(taxAmount).setScale(2, RoundingMode.HALF_UP);

        order.setSubtotal(subtotal);
        order.setTaxAmount(taxAmount);
        order.setGrandTotal(grandTotal);
    }
}
