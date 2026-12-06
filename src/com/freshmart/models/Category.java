package com.freshmart.models;

public enum Category {
    VEGETABLES(300.0, 2000.0, 0.05, 0.05),
    FRUITS(350.0, 2500.0, 0.05, 0.05),
    DAIRY(400.0, 3000.0, 0.08, 0.08),
    HOUSEHOLD_ESSENTIALS(500.0, 4000.0, 0.10, 0.10);

    private final double deliveryFee;
    private final double minOrderValue;
    private final double discountRate;
    private final double taxRate;

    Category(double deliveryFee, double minOrderValue, double discountRate, double taxRate) {
        this.deliveryFee = deliveryFee;
        this.minOrderValue = minOrderValue;
        this.discountRate = discountRate;
        this.taxRate = taxRate;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public double getMinOrderValue() {
        return minOrderValue;
    }

    public double getDiscountRate() {
        return discountRate;
    }

    public double getTaxRate() {
        return taxRate;
    }
}
