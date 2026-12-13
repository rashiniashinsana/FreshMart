package com.freshmart.services;

import com.freshmart.enums.Category;
import com.freshmart.models.Invoice;
import com.freshmart.models.OrderItem;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Computes itemized customer invoices following FreshMart's 5-step billing rules.
 */
public class BillingService {
    public static final double DISCOUNT_THRESHOLD = 10000.0;

    /**
     * Calculates the final invoice for an order in five steps:
     * (1) compute product subtotal,
     * (2) apply category-specific discounts if subtotal exceeds LKR 10,000,
     * (3) select the highest delivery fee among categories in the order,
     * (4) compute category-specific tax on each net discounted category subtotal, and
     * (5) sum net subtotal, delivery fee, and tax into the final payable amount.
     *
     * @param orderId the order identifier
     * @param items   the non-empty list of order items
     * @return a populated {@link Invoice}
     */
    public Invoice calculateBill(String orderId, List<OrderItem> items) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID must not be null or blank.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order items cannot be null or empty.");
        }

        double productTotal = 0.0;
        Map<Category, Double> categorySubtotals = new EnumMap<>(Category.class);

        for (OrderItem item : items) {
            double subtotal = item.getItemSubtotal();
            productTotal += subtotal;
            Category category = item.getProduct().getCategory();
            categorySubtotals.merge(category, subtotal, Double::sum);
        }

        boolean discountEligible = productTotal > DISCOUNT_THRESHOLD;
        double totalDiscount = 0.0;
        double highestDeliveryFee = 0.0;
        double totalTax = 0.0;

        for (Map.Entry<Category, Double> entry : categorySubtotals.entrySet()) {
            Category category = entry.getKey();
            double categorySubtotal = entry.getValue();

            double categoryDiscount = discountEligible ? categorySubtotal * category.getDiscountRate() : 0.0;
            totalDiscount += categoryDiscount;

            if (category.getDeliveryFee() > highestDeliveryFee) {
                highestDeliveryFee = category.getDeliveryFee();
            }

            double netCategorySubtotal = categorySubtotal - categoryDiscount;
            double categoryTax = netCategorySubtotal * category.getTaxRate();
            totalTax += categoryTax;
        }

        double finalPayableAmount = (productTotal - totalDiscount) + highestDeliveryFee + totalTax;
        String invoiceId = "INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        return new Invoice(
                invoiceId,
                orderId,
                LocalDateTime.now(),
                productTotal,
                totalDiscount,
                highestDeliveryFee,
                totalTax,
                finalPayableAmount
        );
    }
}
