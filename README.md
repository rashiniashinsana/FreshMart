# FreshMart Grocery Delivery System

A pure Java (JDK 17+) console-based object-oriented application for managing grocery inventory, customer registration, order validation, 5-step billing, and invoice generation. Developed for **Kingston University Module CI6115 (Programming III – Patterns and Algorithms)**.

---

## Project Structure

```text
FreshMart/
└── src/
    └── main/
        └── java/
            └── com/
                └── freshmart/
                    ├── FreshMartApp.java
                    ├── enums/
                    │   ├── Category.java
                    │   ├── OrderStatus.java
                    │   └── StockStatus.java
                    ├── models/
                    │   ├── Admin.java
                    │   ├── Customer.java
                    │   ├── Invoice.java
                    │   ├── Order.java
                    │   ├── OrderItem.java
                    │   ├── Product.java
                    │   └── User.java
                    ├── services/
                    │   ├── BillingService.java
                    │   └── InventoryService.java
                    └── utils/
                        └── InputValidator.java
```

---

## Features

### Administrator Portal
- View inventory filtered by category
- Add new products with automatic stock status assignment
- Update existing product details (name, category, unit price)
- Update stock quantities and stock statuses (`IN_STOCK`, `LOW_STOCK`, `OUT_OF_STOCK`)
- Remove products from inventory

### Customer Portal
- Authenticate by NIC or register a new customer profile (Full Name, Contact Number, Delivery Address, Email)
- Maintain/update customer account details
- Browse products by category or search by Product ID / Name (case-insensitive)
- Place delivery orders with stock validation, future delivery date selection, time slot selection, and itemized ASCII invoice preview
- View order history
- Cancel eligible orders (`PENDING`, `CONFIRMED`, `PROCESSING`) with automatic stock restoration

---

## Business Rules

### Product Categories

| Category | Delivery Fee (LKR) | Minimum Order Value (LKR) | Discount Rate | Tax Rate |
| :--- | :---: | :---: | :---: | :---: |
| `VEGETABLES` | 300.00 | 2,000.00 | 5% | 5% |
| `FRUITS` | 350.00 | 2,500.00 | 5% | 5% |
| `DAIRY` | 400.00 | 3,000.00 | 8% | 8% |
| `HOUSEHOLD_ESSENTIALS` | 500.00 | 4,000.00 | 10% | 10% |

### 5-Step Billing Calculation (`BillingService`)
1. **Product Subtotal**: Sum of `unitPrice * quantity` across all order items.
2. **Category-Specific Discounts**: Applied per category if `productTotal > 10,000.00` LKR; otherwise `0.00`.
3. **Delivery Fee**: Highest `deliveryFee` among all categories present in the order.
4. **Category Tax**: Applied per category on the net discounted subtotal: `(categorySubtotal - categoryDiscount) * taxRate`.
5. **Final Payable Amount**: `(productTotal - totalDiscounts) + deliveryFee + totalTax`.

### Order Validation & Cancellation (`Order`)
- Cart must contain at least one item, and all items must have `IN_STOCK` status with sufficient quantity.
- Order subtotal must meet the highest `minOrderValue` among the categories in the cart.
- Same-day and past deliveries are forbidden (`deliveryDate` must be strictly after `orderDate`).
- A delivery time slot must be selected.
- Orders can only be cancelled while in `PENDING`, `CONFIRMED`, or `PROCESSING` status (rejected if `OUT_FOR_DELIVERY`, `DELIVERED`, or `CANCELLED`).

---

## How to Run

### Option 1: NetBeans IDE
1. Open the `FreshMart` project in NetBeans.
2. Right-click `FreshMartApp.java` under `com.freshmart` and select **Run File** (`Shift + F6`), or press **F6** to run the project.

### Option 2: Command Prompt (CMD)
From the project root (`d:\ESU\Second Sem\Programming 3\Assignment 2\FreshMart`):
```cmd
if not exist "build\classes" mkdir "build\classes" && javac -d build\classes src\main\java\com\freshmart\enums\*.java src\main\java\com\freshmart\models\*.java src\main\java\com\freshmart\services\*.java src\main\java\com\freshmart\utils\*.java src\main\java\com\freshmart\FreshMartApp.java && java -cp build\classes com.freshmart.FreshMartApp
```

### Option 3: PowerShell
From the project root:
```powershell
New-Item -ItemType Directory -Path "build\classes" -Force | Out-Null; javac -d build\classes src\main\java\com\freshmart\enums\*.java src\main\java\com\freshmart\models\*.java src\main\java\com\freshmart\services\*.java src\main\java\com\freshmart\utils\*.java src\main\java\com\freshmart\FreshMartApp.java; java -cp build\classes com.freshmart.FreshMartApp
```
