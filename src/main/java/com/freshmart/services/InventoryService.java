package com.freshmart.services;

import com.freshmart.enums.Category;
import com.freshmart.enums.StockStatus;
import com.freshmart.models.OrderItem;
import com.freshmart.models.Product;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages FreshMart's in-memory product catalog using a HashMap for O(1) ID lookups.
 */
public class InventoryService {
    private final Map<String, Product> inventoryMap = new HashMap<>();

    public void addProduct(Product product) {
        validateProduct(product);
        if (inventoryMap.containsKey(product.getProductId())) {
            throw new IllegalArgumentException("Product ID already exists: " + product.getProductId());
        }
        inventoryMap.put(product.getProductId(), product);
    }

    public void updateProduct(Product product) {
        validateProduct(product);
        if (!inventoryMap.containsKey(product.getProductId())) {
            throw new IllegalArgumentException("Product not found: " + product.getProductId());
        }
        inventoryMap.put(product.getProductId(), product);
    }

    public boolean removeProduct(String productId) {
        if (productId == null) {
            return false;
        }
        return inventoryMap.remove(productId) != null;
    }

    public void updateStock(String productId, int newQuantity, StockStatus newStatus) {
        Product product = requireProduct(productId);
        product.setStockQuantity(newQuantity);
        if (newStatus != null) {
            product.setStockStatus(newStatus);
        }
    }

    /**
     * Performs an O(1) product lookup by unique product ID.
     *
     * @param productId the product identifier
     * @return the matching {@link Product}, or {@code null} if not found
     */
    public Product searchById(String productId) {
        if (productId == null) {
            return null;
        }
        return inventoryMap.get(productId);
    }

    /**
     * Performs a case-insensitive substring search across product names.
     *
     * @param keyword the search keyword
     * @return list of matching products
     */
    public List<Product> searchByName(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }
        String lowerKeyword = keyword.toLowerCase();
        List<Product> matches = new ArrayList<>();
        for (Product product : inventoryMap.values()) {
            if (product.getProductName() != null && product.getProductName().toLowerCase().contains(lowerKeyword)) {
                matches.add(product);
            }
        }
        return matches;
    }

    public List<Product> filterByCategory(Category category) {
        if (category == null) {
            return List.of();
        }
        List<Product> matches = new ArrayList<>();
        for (Product product : inventoryMap.values()) {
            if (product.getCategory() == category) {
                matches.add(product);
            }
        }
        return matches;
    }

    public List<Product> getAllProducts() {
        return List.copyOf(inventoryMap.values());
    }

    public boolean isItemAvailable(String productId, int requestedQuantity) {
        if (requestedQuantity <= 0) {
            return false;
        }
        Product product = searchById(productId);
        return product != null
                && product.getStockStatus() == StockStatus.IN_STOCK
                && product.getStockQuantity() >= requestedQuantity;
    }

    /**
     * Verifies that every item in the order is {@code IN_STOCK} with sufficient quantity.
     *
     * @param items the order items to validate
     * @return {@code true} if all items are available
     */
    public boolean checkAllInStock(List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            return false;
        }
        for (OrderItem item : items) {
            if (item == null || item.getProduct() == null) {
                return false;
            }
            if (!isItemAvailable(item.getProduct().getProductId(), item.getQuantity())) {
                return false;
            }
        }
        return true;
    }

    public void deductStock(String productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Deduction quantity must be greater than 0.");
        }
        Product product = requireProduct(productId);
        if (product.getStockQuantity() < quantity) {
            throw new IllegalStateException("Insufficient stock for product: " + productId);
        }
        product.setStockQuantity(product.getStockQuantity() - quantity);
    }

    public void restoreStock(String productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Restoration quantity must be greater than 0.");
        }
        Product product = requireProduct(productId);
        product.setStockQuantity(product.getStockQuantity() + quantity);
    }

    public void seedInitialData() {
        addProduct(new Product("VEG-001", "Organic Carrots (500g)", Category.VEGETABLES, 320.0, 30));
        addProduct(new Product("VEG-002", "Red Onions (1kg)", Category.VEGETABLES, 450.0, 20));
        addProduct(new Product("VEG-003", "Fresh Tomatoes (500g)", Category.VEGETABLES, 280.0, 4));
        addProduct(new Product("VEG-004", "Baby Spinach (250g)", Category.VEGETABLES, 390.0, 0));

        addProduct(new Product("FRT-001", "Red Apples (1kg)", Category.FRUITS, 950.0, 25));
        addProduct(new Product("FRT-002", "Cavendish Bananas (1kg)", Category.FRUITS, 420.0, 18));
        addProduct(new Product("FRT-003", "Alphonso Mangoes (500g)", Category.FRUITS, 680.0, 3));
        addProduct(new Product("FRT-004", "Seedless Grapes (500g)", Category.FRUITS, 1100.0, 0));

        addProduct(new Product("DRY-001", "Fresh Full Cream Milk (1L)", Category.DAIRY, 480.0, 40));
        addProduct(new Product("DRY-002", "Salted Butter (200g)", Category.DAIRY, 850.0, 12));
        addProduct(new Product("DRY-003", "Greek Yogurt (400g)", Category.DAIRY, 620.0, 5));
        addProduct(new Product("DRY-004", "Aged Cheddar Cheese (250g)", Category.DAIRY, 1350.0, 0));

        addProduct(new Product("HSE-001", "Liquid Laundry Detergent (1L)", Category.HOUSEHOLD_ESSENTIALS, 1450.0, 15));
        addProduct(new Product("HSE-002", "Dishwashing Liquid (500ml)", Category.HOUSEHOLD_ESSENTIALS, 540.0, 22));
        addProduct(new Product("HSE-003", "Paper Towels (4-Pack)", Category.HOUSEHOLD_ESSENTIALS, 890.0, 2));
        addProduct(new Product("HSE-004", "Disinfectant Floor Cleaner (1L)", Category.HOUSEHOLD_ESSENTIALS, 980.0, 0));
    }

    private void validateProduct(Product product) {
        if (product == null || product.getProductId() == null || product.getProductId().isBlank()) {
            throw new IllegalArgumentException("Product and product ID must not be null or blank.");
        }
    }

    private Product requireProduct(String productId) {
        Product product = searchById(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found: " + productId);
        }
        return product;
    }
}
