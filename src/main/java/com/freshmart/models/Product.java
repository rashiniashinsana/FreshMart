package com.freshmart.models;

import com.freshmart.enums.Category;
import com.freshmart.enums.StockStatus;

public class Product {
    private static final int LOW_STOCK_THRESHOLD = 5;

    private String productId;
    private String productName;
    private Category category;
    private double unitPrice;
    private int stockQuantity;
    private StockStatus stockStatus;

    public Product(String productId, String productName, Category category, double unitPrice, int stockQuantity) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        setUnitPrice(unitPrice);
        setStockQuantity(stockQuantity);
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        if (unitPrice <= 0) {
            throw new IllegalArgumentException("Unit price must be greater than 0.");
        }
        this.unitPrice = unitPrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        this.stockQuantity = stockQuantity;
        updateStockStatusAutomatically();
    }

    public StockStatus getStockStatus() {
        return stockStatus;
    }

    public void setStockStatus(StockStatus stockStatus) {
        this.stockStatus = stockStatus;
    }

    public void updateStockStatusAutomatically() {
        if (stockQuantity == 0) {
            this.stockStatus = StockStatus.OUT_OF_STOCK;
        } else if (stockQuantity <= LOW_STOCK_THRESHOLD) {
            this.stockStatus = StockStatus.LOW_STOCK;
        } else {
            this.stockStatus = StockStatus.IN_STOCK;
        }
    }
}
