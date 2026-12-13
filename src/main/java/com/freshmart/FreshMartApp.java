package com.freshmart;

import com.freshmart.enums.Category;
import com.freshmart.enums.OrderStatus;
import com.freshmart.enums.StockStatus;
import com.freshmart.models.Customer;
import com.freshmart.models.Invoice;
import com.freshmart.models.Order;
import com.freshmart.models.OrderItem;
import com.freshmart.models.Product;
import com.freshmart.services.BillingService;
import com.freshmart.services.InventoryService;
import com.freshmart.utils.InputValidator;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Main entry point for the FreshMart console application.
 * Handles the top-level menu loop and routes users to either the Admin or Customer portal.
 */
public class FreshMartApp {
    // Reusable dividers to keep console menus and tables neat
    private static final String LINE = "==========================================================================";
    private static final String THIN_LINE = "--------------------------------------------------------------------------";

    private final InventoryService inventoryService = new InventoryService();
    private final BillingService billingService = new BillingService();
    private final List<Customer> customers = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();

    // Simple counters used to generate sequential customer and order IDs
    private int customerCounter = 1;
    private int orderCounter = 1;

    public static void main(String[] args) {
        FreshMartApp app = new FreshMartApp();
        app.start();
    }

    // Loads default products and runs the main menu until the user exits
    public void start() {
        inventoryService.seedInitialData();
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        printHeader("WELCOME TO FRESHMART GROCERY DELIVERY SYSTEM");

        while (running) {
            System.out.println("\n" + LINE);
            System.out.println("MAIN MENU");
            System.out.println(THIN_LINE);
            System.out.println("[1] Administrator Portal");
            System.out.println("[2] Customer Portal");
            System.out.println("[3] Exit System");
            System.out.println(LINE);

            int choice = InputValidator.readInt(sc, "Select an option [1-3]: ");
            switch (choice) {
                case 1 -> runAdminPortal(sc);
                case 2 -> runCustomerPortal(sc);
                case 3 -> {
                    System.out.println("\nThank you for using FreshMart. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option. Please choose between 1 and 3.");
            }
        }
        sc.close();
    }

    // --- Administrator Portal ---

    // Loops through admin options for managing products and stock levels
    private void runAdminPortal(Scanner sc) {
        boolean inAdminMenu = true;
        while (inAdminMenu) {
            System.out.println("\n" + LINE);
            System.out.println("ADMINISTRATOR PORTAL");
            System.out.println(THIN_LINE);
            System.out.println("[1] View Inventory by Category");
            System.out.println("[2] Add New Product");
            System.out.println("[3] Update Product Details");
            System.out.println("[4] Update Stock Quantity & Status");
            System.out.println("[5] Remove Product");
            System.out.println("[6] Back to Main Menu");
            System.out.println(LINE);

            int choice = InputValidator.readInt(sc, "Select an option [1-6]: ");
            switch (choice) {
                case 1 -> viewInventoryByCategory(sc);
                case 2 -> addNewProduct(sc);
                case 3 -> updateProductDetails(sc);
                case 4 -> updateStockQuantityAndStatus(sc);
                case 5 -> removeProduct(sc);
                case 6 -> inAdminMenu = false;
                default -> System.out.println("Invalid option. Please choose between 1 and 6.");
            }
        }
    }

    private void viewInventoryByCategory(Scanner sc) {
        Category category = selectCategory(sc);
        List<Product> products = inventoryService.filterByCategory(category);
        printProductTable("INVENTORY - " + category.name(), products);
    }

    // Reads new product info from the console and adds it to the inventory
    private void addNewProduct(Scanner sc) {
        System.out.println("\n" + THIN_LINE);
        System.out.println("ADD NEW PRODUCT");
        System.out.println(THIN_LINE);

        String productId = InputValidator.readNonBlankString(sc, "Enter Product ID (e.g., VEG-005): ").toUpperCase();
        String productName = InputValidator.readNonBlankString(sc, "Enter Product Name: ");
        Category category = selectCategory(sc);
        double unitPrice = InputValidator.readDouble(sc, "Enter Unit Price (LKR): ");
        int stockQuantity = InputValidator.readInt(sc, "Enter Initial Stock Quantity: ");

        try {
            Product product = new Product(productId, productName, category, unitPrice, stockQuantity);
            inventoryService.addProduct(product);
            System.out.println("Product added successfully with status: " + product.getStockStatus());
        } catch (IllegalArgumentException e) {
            System.out.println("Error adding product: " + e.getMessage());
        }
    }

    // Updates name, category, and price for an existing product without changing its stock
    private void updateProductDetails(Scanner sc) {
        System.out.println("\n" + THIN_LINE);
        System.out.println("UPDATE PRODUCT DETAILS");
        System.out.println(THIN_LINE);

        String productId = InputValidator.readNonBlankString(sc, "Enter Product ID: ").toUpperCase();
        Product existing = inventoryService.searchById(productId);
        if (existing == null) {
            System.out.println("Product not found: " + productId);
            return;
        }

        System.out.println("Current: " + existing.getProductName()
                + " | Category: " + existing.getCategory()
                + " | Price: LKR " + existing.getUnitPrice());

        String newName = InputValidator.readNonBlankString(sc, "Enter New Product Name: ");
        Category newCategory = selectCategory(sc);
        double newPrice = InputValidator.readDouble(sc, "Enter New Unit Price (LKR): ");

        try {
            Product updated = new Product(productId, newName, newCategory, newPrice, existing.getStockQuantity());
            updated.setStockStatus(existing.getStockStatus());
            inventoryService.updateProduct(updated);
            System.out.println("Product details updated successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error updating product: " + e.getMessage());
        }
    }

    // Lets the admin manually adjust both stock count and availability status
    private void updateStockQuantityAndStatus(Scanner sc) {
        System.out.println("\n" + THIN_LINE);
        System.out.println("UPDATE STOCK QUANTITY & STATUS");
        System.out.println(THIN_LINE);

        String productId = InputValidator.readNonBlankString(sc, "Enter Product ID: ").toUpperCase();
        Product existing = inventoryService.searchById(productId);
        if (existing == null) {
            System.out.println("Product not found: " + productId);
            return;
        }

        System.out.println("Current Product: " + existing.getProductName()
                + " | Qty: " + existing.getStockQuantity()
                + " | Status: " + existing.getStockStatus());

        int newQuantity = InputValidator.readInt(sc, "Enter New Stock Quantity: ");
        StockStatus newStatus = selectStockStatus(sc);

        try {
            inventoryService.updateStock(productId, newQuantity, newStatus);
            System.out.println("Stock updated successfully. New Qty: "
                    + existing.getStockQuantity() + ", Status: " + existing.getStockStatus());
        } catch (IllegalArgumentException e) {
            System.out.println("Error updating stock: " + e.getMessage());
        }
    }

    private void removeProduct(Scanner sc) {
        System.out.println("\n" + THIN_LINE);
        System.out.println("REMOVE PRODUCT");
        System.out.println(THIN_LINE);

        String productId = InputValidator.readNonBlankString(sc, "Enter Product ID to remove: ").toUpperCase();
        boolean removed = inventoryService.removeProduct(productId);
        if (removed) {
            System.out.println("Product " + productId + " removed from inventory.");
        } else {
            System.out.println("Product not found: " + productId);
        }
    }

    // --- Customer Portal ---

    // Logs in an existing customer (or registers a new one) before showing customer actions
    private void runCustomerPortal(Scanner sc) {
        Customer customer = authenticateOrRegisterCustomer(sc);
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n" + LINE);
            System.out.println(
                    "CUSTOMER PORTAL | Welcome, " + customer.getFullName() + " (" + customer.getUserId() + ")");
            System.out.println(THIN_LINE);
            System.out.println("[1] Browse Products by Category");
            System.out.println("[2] Search Products by Name or ID");
            System.out.println("[3] Place Delivery Order");
            System.out.println("[4] View Order History");
            System.out.println("[5] Cancel Order");
            System.out.println("[6] Update Account Details");
            System.out.println("[7] Logout to Main Menu");
            System.out.println(LINE);

            int choice = InputValidator.readInt(sc, "Select an option [1-7]: ");
            switch (choice) {
                case 1 -> browseProductsByCategory(sc);
                case 2 -> searchProducts(sc);
                case 3 -> placeDeliveryOrder(sc, customer);
                case 4 -> viewOrderHistory(customer);
                case 5 -> cancelCustomerOrder(sc, customer);
                case 6 -> updateCustomerAccount(sc, customer);
                case 7 -> {
                    System.out.println("Logged out successfully.");
                    loggedIn = false;
                }
                default -> System.out.println("Invalid option. Please choose between 1 and 7.");
            }
        }
    }

    // Checks if the NIC already exists; if not, collects all 5 required fields to register
    private Customer authenticateOrRegisterCustomer(Scanner sc) {
        System.out.println("\n" + THIN_LINE);
        System.out.println("CUSTOMER AUTHENTICATION / REGISTRATION");
        System.out.println(THIN_LINE);

        String nic = InputValidator.readNonBlankString(sc, "Enter your NIC number: ");
        for (Customer existing : customers) {
            if (existing.getNic().equalsIgnoreCase(nic)) {
                System.out.println("Welcome back, " + existing.getFullName() + "!");
                return existing;
            }
        }

        System.out.println("New customer detected. Please complete registration:");
        String fullName = InputValidator.readNonBlankString(sc, "Full Name: ");
        String contactNumber = InputValidator.readNonBlankString(sc, "Contact Number: ");
        String deliveryAddress = InputValidator.readNonBlankString(sc, "Delivery Address: ");
        String email = InputValidator.readNonBlankString(sc, "Email Address: ");

        String userId = String.format("CUST-%03d", customerCounter++);
        Customer newCustomer = new Customer(userId, fullName, email, nic, contactNumber, deliveryAddress);
        customers.add(newCustomer);
        System.out.println("Registration successful! Your Customer ID is " + userId + ".");
        return newCustomer;
    }

    private void browseProductsByCategory(Scanner sc) {
        Category category = selectCategory(sc);
        List<Product> products = inventoryService.filterByCategory(category);
        printProductTable("CATEGORY: " + category.name(), products);
    }

    // Tries an exact ID match first; if nothing matches, falls back to keyword search
    private void searchProducts(Scanner sc) {
        System.out.println("\n" + THIN_LINE);
        System.out.println("SEARCH PRODUCTS");
        System.out.println(THIN_LINE);
        String query = InputValidator.readNonBlankString(sc, "Enter Product ID or Name keyword: ");

        Product byId = inventoryService.searchById(query.toUpperCase());
        if (byId != null) {
            printProductTable("SEARCH RESULT (ID MATCH)", List.of(byId));
            return;
        }

        List<Product> byName = inventoryService.searchByName(query);
        printProductTable("SEARCH RESULTS FOR '" + query + "'", byName);
    }

    // Guides the customer through building a cart, picking a delivery slot, and confirming the bill
    private void placeDeliveryOrder(Scanner sc, Customer customer) {
        System.out.println("\n" + LINE);
        System.out.println("PLACE DELIVERY ORDER");
        System.out.println(THIN_LINE);
        printProductTable("AVAILABLE PRODUCTS", inventoryService.getAllProducts());

        List<OrderItem> cart = new ArrayList<>();
        boolean addingItems = true;

        // Keep adding IN_STOCK items until the customer types DONE
        while (addingItems) {
            String input = InputValidator
                    .readNonBlankString(sc, "Enter Product ID to add (or 'DONE' to proceed to checkout): ")
                    .toUpperCase();
            if ("DONE".equals(input)) {
                addingItems = false;
                continue;
            }

            Product product = inventoryService.searchById(input);
            if (product == null) {
                System.out.println("Product not found: " + input);
                continue;
            }

            // Only items strictly marked IN_STOCK can be added to an order
            if (product.getStockStatus() != StockStatus.IN_STOCK) {
                System.out.println("Sorry, '" + product.getProductName() + "' is currently " + product.getStockStatus()
                        + " and cannot be ordered.");
                continue;
            }

            int quantity = InputValidator.readInt(sc, "Enter Quantity for " + product.getProductName() + ": ");
            int alreadyInCart = getCartQuantity(cart, input);

            // Make sure total requested quantity (including what's already in the cart) is available
            if (quantity <= 0 || !inventoryService.isItemAvailable(input, quantity + alreadyInCart)) {
                System.out.println("Insufficient IN_STOCK quantity. Available: "
                        + Math.max(0, product.getStockQuantity() - alreadyInCart));
                continue;
            }

            addOrMergeCartItem(cart, product, quantity);
            System.out.println("Added " + quantity + " x " + product.getProductName() + " to cart.");
        }

        if (cart.isEmpty()) {
            System.out.println("Your cart is empty. Order cancelled.");
            return;
        }

        // Get a valid future delivery date (same-day delivery is blocked) and time slot
        LocalDate orderDate = LocalDate.now();
        LocalDate deliveryDate = readValidDeliveryDate(sc, orderDate);
        String deliveryTimeSlot = selectDeliveryTimeSlot(sc);

        // Show the itemized invoice preview before asking for final confirmation
        String orderId = String.format("ORD-%04d", orderCounter);
        Invoice previewInvoice = billingService.calculateBill(orderId, cart);

        System.out.println("\n--- INVOICE PREVIEW ---");
        previewInvoice.printInvoice(customer, cart);

        String confirm = InputValidator.readNonBlankString(sc, "Confirm and place order? [Y/N]: ").toUpperCase();
        if (!"Y".equals(confirm)) {
            System.out.println("Order not confirmed. Returning to Customer Portal.");
            return;
        }

        Order order = new Order(
                orderId,
                customer,
                cart,
                orderDate,
                deliveryDate,
                deliveryTimeSlot,
                OrderStatus.PENDING,
                previewInvoice);

        // Validate all order rules, deduct purchased stock, and save the order
        try {
            order.validateOrder(inventoryService);
            for (OrderItem item : cart) {
                inventoryService.deductStock(item.getProduct().getProductId(), item.getQuantity());
            }
            orders.add(order);
            orderCounter++;
            System.out.println("\nOrder placed successfully! Status: " + order.getStatus());
            System.out.println("--- FINALIZED RECEIPT ---");
            previewInvoice.printInvoice(customer, cart);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Order failed validation: " + e.getMessage());
        }
    }

    // Prints a summary table of all orders placed by the current customer
    private void viewOrderHistory(Customer customer) {
        System.out.println("\n" + LINE);
        System.out.println("ORDER HISTORY - " + customer.getFullName());
        System.out.println(THIN_LINE);

        List<Order> customerOrders = getCustomerOrders(customer);
        if (customerOrders.isEmpty()) {
            System.out.println("No orders found.");
            System.out.println(LINE);
            return;
        }

        System.out.printf("%-10s %-12s %-12s %-20s %-18s %12s%n",
                "Order ID", "Order Date", "Delivery", "Time Slot", "Status", "Total (LKR)");
        System.out.println(THIN_LINE);
        for (Order order : customerOrders) {
            double total = order.getInvoice() != null ? order.getInvoice().getFinalPayableAmount() : 0.0;
            System.out.printf("%-10s %-12s %-12s %-20s %-18s %12.2f%n",
                    order.getOrderId(),
                    order.getOrderDate(),
                    order.getDeliveryDate(),
                    order.getDeliveryTimeSlot(),
                    order.getStatus(),
                    total);
        }
        System.out.println(LINE);
    }

    // Cancels a customer's order if it hasn't gone out for delivery yet, returning items to stock
    private void cancelCustomerOrder(Scanner sc, Customer customer) {
        List<Order> customerOrders = getCustomerOrders(customer);
        if (customerOrders.isEmpty()) {
            System.out.println("\nYou have no orders to cancel.");
            return;
        }

        viewOrderHistory(customer);
        String orderId = InputValidator.readNonBlankString(sc, "Enter Order ID to cancel: ").toUpperCase();

        Order targetOrder = null;
        for (Order order : customerOrders) {
            if (order.getOrderId().equalsIgnoreCase(orderId)) {
                targetOrder = order;
                break;
            }
        }

        if (targetOrder == null) {
            System.out.println("Order not found in your account: " + orderId);
            return;
        }

        try {
            targetOrder.cancelOrder(inventoryService);
            System.out.println("Order " + targetOrder.getOrderId() + " has been CANCELLED and stock restored.");
        } catch (IllegalStateException e) {
            System.out.println("Cancellation rejected: " + e.getMessage());
        }
    }

    private void updateCustomerAccount(Scanner sc, Customer customer) {
        System.out.println("\n" + THIN_LINE);
        System.out.println("UPDATE ACCOUNT DETAILS");
        System.out.println(THIN_LINE);
        customer.displayInfo();

        String fullName = InputValidator.readNonBlankString(sc, "Enter New Full Name: ");
        String contactNumber = InputValidator.readNonBlankString(sc, "Enter New Contact Number: ");
        String deliveryAddress = InputValidator.readNonBlankString(sc, "Enter New Delivery Address: ");
        String email = InputValidator.readNonBlankString(sc, "Enter New Email Address: ");

        customer.setFullName(fullName);
        customer.setContactNumber(contactNumber);
        customer.setDeliveryAddress(deliveryAddress);
        customer.setEmail(email);
        System.out.println("Account details updated successfully.");
    }

    // --- Helper & Console Formatting Methods ---

    private List<Order> getCustomerOrders(Customer customer) {
        List<Order> result = new ArrayList<>();
        for (Order order : orders) {
            if (order.getCustomer().getUserId().equals(customer.getUserId())) {
                result.add(order);
            }
        }
        return result;
    }

    // Checks how many units of a given product are already sitting in the cart
    private int getCartQuantity(List<OrderItem> cart, String productId) {
        int total = 0;
        for (OrderItem item : cart) {
            if (item.getProduct().getProductId().equalsIgnoreCase(productId)) {
                total += item.getQuantity();
            }
        }
        return total;
    }

    // Merges quantities if the product is already in the cart; otherwise adds a new line item
    private void addOrMergeCartItem(List<OrderItem> cart, Product product, int quantity) {
        for (int i = 0; i < cart.size(); i++) {
            OrderItem existing = cart.get(i);
            if (existing.getProduct().getProductId().equalsIgnoreCase(product.getProductId())) {
                cart.set(i, new OrderItem(product, existing.getQuantity() + quantity));
                return;
            }
        }
        cart.add(new OrderItem(product, quantity));
    }

    // Keeps prompting until the customer enters a valid date strictly after today
    private LocalDate readValidDeliveryDate(Scanner sc, LocalDate orderDate) {
        while (true) {
            String dateStr = InputValidator.readNonBlankString(sc,
                    "Enter Delivery Date (YYYY-MM-DD, must be after " + orderDate + "): ");
            try {
                LocalDate deliveryDate = LocalDate.parse(dateStr);
                if (!deliveryDate.isAfter(orderDate)) {
                    System.out.println("Same-day or past delivery is not permitted. Please choose a future date.");
                } else {
                    return deliveryDate;
                }
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please use YYYY-MM-DD.");
            }
        }
    }

    private String selectDeliveryTimeSlot(Scanner sc) {
        while (true) {
            System.out.println("\nSelect Delivery Time Slot:");
            System.out.println("[1] 08:00 AM - 11:00 AM");
            System.out.println("[2] 12:00 PM - 03:00 PM");
            System.out.println("[3] 04:00 PM - 07:00 PM");
            int choice = InputValidator.readInt(sc, "Choose slot [1-3]: ");
            switch (choice) {
                case 1 -> {
                    return "08:00 AM - 11:00 AM";
                }
                case 2 -> {
                    return "12:00 PM - 03:00 PM";
                }
                case 3 -> {
                    return "04:00 PM - 07:00 PM";
                }
                default -> System.out.println("Invalid choice. Please select 1, 2, or 3.");
            }
        }
    }

    private Category selectCategory(Scanner sc) {
        Category[] categories = Category.values();
        while (true) {
            System.out.println("\nSelect Category:");
            for (int i = 0; i < categories.length; i++) {
                System.out.println("[" + (i + 1) + "] " + categories[i].name());
            }
            int choice = InputValidator.readInt(sc, "Choose category [1-" + categories.length + "]: ");
            if (choice >= 1 && choice <= categories.length) {
                return categories[choice - 1];
            }
            System.out.println("Invalid selection. Please try again.");
        }
    }

    private StockStatus selectStockStatus(Scanner sc) {
        StockStatus[] statuses = StockStatus.values();
        while (true) {
            System.out.println("\nSelect Stock Status:");
            for (int i = 0; i < statuses.length; i++) {
                System.out.println("[" + (i + 1) + "] " + statuses[i].name());
            }
            int choice = InputValidator.readInt(sc, "Choose status [1-" + statuses.length + "]: ");
            if (choice >= 1 && choice <= statuses.length) {
                return statuses[choice - 1];
            }
            System.out.println("Invalid selection. Please try again.");
        }
    }

    // Formats a list of products into an aligned console table with stock status badges
    private void printProductTable(String title, List<Product> products) {
        System.out.println("\n" + LINE);
        System.out.println(title);
        System.out.println(THIN_LINE);
        if (products == null || products.isEmpty()) {
            System.out.println("No products found.");
            System.out.println(LINE);
            return;
        }
        System.out.printf("%-10s %-30s %-14s %10s %6s%n",
                "ID", "Product Name", "Category", "Price(LKR)", "Qty");
        System.out.println(THIN_LINE);
        for (Product product : products) {
            String name = product.getProductName();
            if (name.length() > 30) {
                name = name.substring(0, 27) + "...";
            }
            System.out.printf("%-10s %-30s %-14s %10.2f %6d  [%s]%n",
                    product.getProductId(),
                    name,
                    product.getCategory().name(),
                    product.getUnitPrice(),
                    product.getStockQuantity(),
                    product.getStockStatus());
        }
        System.out.println(LINE);
    }

    private void printHeader(String title) {
        System.out.println(LINE);
        System.out.println(title);
        System.out.println(LINE);
    }
}
// java -cp "%TEMP%\freshmart-classes" com.freshmart.FreshMartApp