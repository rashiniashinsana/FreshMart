package com.freshmart.models;

public class OrderItem {
    private final Product product;
    private final int quantity;
    private final double itemSubtotal;

    public OrderItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0.");
        }
        this.product = product;
        this.quantity = quantity;
        this.itemSubtotal = product.getUnitPrice() * quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getItemSubtotal() {
        return itemSubtotal;
    }
}
