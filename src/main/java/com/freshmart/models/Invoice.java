package com.freshmart.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Invoice {
    private final String invoiceId;
    private final String orderId;
    private final LocalDateTime generatedTimestamp;
    private final double productTotal;
    private final double discountAmount;
    private final double deliveryFee;
    private final double taxAmount;
    private final double finalPayableAmount;

    public Invoice(
            String invoiceId,
            String orderId,
            LocalDateTime generatedTimestamp,
            double productTotal,
            double discountAmount,
            double deliveryFee,
            double taxAmount,
            double finalPayableAmount
    ) {
        this.invoiceId = invoiceId;
        this.orderId = orderId;
        this.generatedTimestamp = generatedTimestamp;
        this.productTotal = productTotal;
        this.discountAmount = discountAmount;
        this.deliveryFee = deliveryFee;
        this.taxAmount = taxAmount;
        this.finalPayableAmount = finalPayableAmount;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public String getOrderId() {
        return orderId;
    }

    public LocalDateTime getGeneratedTimestamp() {
        return generatedTimestamp;
    }

    public double getProductTotal() {
        return productTotal;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public double getFinalPayableAmount() {
        return finalPayableAmount;
    }

    public void printInvoice(Customer customer, List<OrderItem> items) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String divider = "+---------------------------------------------------------------------------------------+";
        String thinDivider = "|---------------------------------------------------------------------------------------|";

        System.out.println(divider);
        System.out.printf("| %-85s |%n", "FRESHMART GROCERY DELIVERY - TAX INVOICE");
        System.out.println(divider);
        System.out.printf("| %-42s %-42s |%n", "Invoice ID: " + invoiceId, "Order ID: " + orderId);
        System.out.printf("| %-85s |%n", "Generated : " + generatedTimestamp.format(formatter));

        if (customer != null) {
            System.out.println(thinDivider);
            System.out.printf("| %-85s |%n", "Customer  : " + customer.getFullName() + " (" + customer.getUserId() + ")");
            System.out.printf("| %-85s |%n", "Email     : " + customer.getEmail());
            System.out.printf("| %-85s |%n", "Contact   : " + customer.getContactNumber());
            System.out.printf("| %-85s |%n", "Address   : " + customer.getDeliveryAddress());
        }

        System.out.println(thinDivider);
        System.out.printf("| %-8s %-24s %-20s %4s %11s %13s |%n", "ID", "Item", "Category", "Qty", "Unit(LKR)", "Total(LKR)");
        System.out.println(thinDivider);

        if (items != null) {
            for (OrderItem item : items) {
                Product product = item.getProduct();
                String name = product.getProductName();
                if (name.length() > 24) {
                    name = name.substring(0, 21) + "...";
                }
                System.out.printf(
                        "| %-8s %-24s %-20s %4d %11.2f %13.2f |%n",
                        product.getProductId(),
                        name,
                        product.getCategory().name(),
                        item.getQuantity(),
                        product.getUnitPrice(),
                        item.getItemSubtotal()
                );
            }
        }

        System.out.println(thinDivider);
        System.out.printf("| %-70s %14.2f |%n", "Product Subtotal (LKR):", productTotal);
        System.out.printf("| %-70s %14.2f |%n", "Category Discounts (LKR):", -discountAmount);
        System.out.printf("| %-70s %14.2f |%n", "Delivery Fee (LKR):", deliveryFee);
        System.out.printf("| %-70s %14.2f |%n", "Tax Amount (LKR):", taxAmount);
        System.out.println(thinDivider);
        System.out.printf("| %-70s %14.2f |%n", "FINAL PAYABLE AMOUNT (LKR):", finalPayableAmount);
        System.out.println(divider);
    }
}
