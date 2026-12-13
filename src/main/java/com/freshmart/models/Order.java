package com.freshmart.models;

import com.freshmart.enums.OrderStatus;
import com.freshmart.services.InventoryService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {
    private String orderId;
    private Customer customer;
    private List<OrderItem> orderItems;
    private LocalDate orderDate;
    private LocalDate deliveryDate;
    private String deliveryTimeSlot;
    private OrderStatus status;
    private Invoice invoice;

    public Order(
            String orderId,
            Customer customer,
            List<OrderItem> orderItems,
            LocalDate orderDate,
            LocalDate deliveryDate,
            String deliveryTimeSlot,
            OrderStatus status,
            Invoice invoice
    ) {
        this.orderId = orderId;
        this.customer = customer;
        this.orderItems = orderItems != null ? new ArrayList<>(orderItems) : new ArrayList<>();
        this.orderDate = orderDate;
        this.deliveryDate = deliveryDate;
        this.deliveryTimeSlot = deliveryTimeSlot;
        this.status = status != null ? status : OrderStatus.PENDING;
        this.invoice = invoice;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public List<OrderItem> getOrderItems() {
        return Collections.unmodifiableList(orderItems);
    }

    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems != null ? new ArrayList<>(orderItems) : new ArrayList<>();
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public String getDeliveryTimeSlot() {
        return deliveryTimeSlot;
    }

    public void setDeliveryTimeSlot(String deliveryTimeSlot) {
        this.deliveryTimeSlot = deliveryTimeSlot;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public Invoice getInvoice() {
        return invoice;
    }

    public void setInvoice(Invoice invoice) {
        this.invoice = invoice;
    }

/**
 * Validates order business rules: non-empty cart, all items {@code IN_STOCK},
 * minimum order value met, strictly future delivery date (no same-day delivery),
 * and a non-blank delivery time slot.
 *
 * @param inventoryService the inventory service used to verify stock availability
 */
    public void validateOrder(InventoryService inventoryService) {
        if (inventoryService == null) {
            throw new IllegalArgumentException("InventoryService cannot be null.");
        }
        if (orderItems == null || orderItems.isEmpty()) {
            throw new IllegalStateException("Order cannot be validated with an empty cart.");
        }
        if (!inventoryService.checkAllInStock(orderItems)) {
            throw new IllegalStateException("One or more items in the order are unavailable or out of stock.");
        }
        double productTotal = 0.0;
        double requiredMinOrderValue = 0.0;
        for (OrderItem item : orderItems) {
            productTotal += item.getItemSubtotal();
            double categoryMin = item.getProduct().getCategory().getMinOrderValue();
            if (categoryMin > requiredMinOrderValue) {
                requiredMinOrderValue = categoryMin;
            }
        }
        if (productTotal < requiredMinOrderValue) {
            throw new IllegalStateException(
                    String.format("Order subtotal (LKR %.2f) is below the required minimum order value (LKR %.2f).",
                            productTotal, requiredMinOrderValue)
            );
        }
        if (orderDate == null || deliveryDate == null || !deliveryDate.isAfter(orderDate)) {
            throw new IllegalArgumentException("Delivery date must be strictly after the order date (same-day delivery is not allowed).");
        }
        if (deliveryTimeSlot == null || deliveryTimeSlot.isBlank()) {
            throw new IllegalArgumentException("A delivery time slot must be selected.");
        }
    }

    /**
     * Cancels the order if it has not yet reached {@code OUT_FOR_DELIVERY},
     * restoring all ordered quantities back to inventory.
     *
     * @param inventoryService the inventory service used to restore stock
     */
    public void cancelOrder(InventoryService inventoryService) {
        if (inventoryService == null) {
            throw new IllegalArgumentException("InventoryService cannot be null.");
        }
        if (status == OrderStatus.OUT_FOR_DELIVERY
                || status == OrderStatus.DELIVERED
                || status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Order cannot be cancelled in current status: " + status);
        }
        if (status != OrderStatus.PENDING
                && status != OrderStatus.CONFIRMED
                && status != OrderStatus.PROCESSING) {
            throw new IllegalStateException("Order cannot be cancelled in current status: " + status);
        }

        for (OrderItem item : orderItems) {
            inventoryService.restoreStock(item.getProduct().getProductId(), item.getQuantity());
        }
        this.status = OrderStatus.CANCELLED;
    }
}
