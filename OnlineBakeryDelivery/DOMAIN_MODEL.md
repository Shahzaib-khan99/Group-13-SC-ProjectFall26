# Online Bakery — Domain Model

The application keeps presentation screens, controllers, persistence, and bakery-domain entities separate. Swing/JDK classes such as `JFrame`, `JPanel`, `JButton`, `ActionListener`, `String`, and collection classes are framework/library types; they are used by the application and are not reimplemented as custom domain entities.

## Domain classes

| Domain class | Responsibility | Related use cases |
|---|---|---|
| `Account` | Common account identity and SHA-256 password verification | Login, Sign Up |
| `Customer` | Customer account and customer/contact/address information | Sign Up, Place Order, Book Order |
| `Admin` | Administrator account and creation metadata | Admin Login, Admin Sign Up |
| `BakeryCategory` | Category identity, name, active state, and rename behavior | View Categories, Manage Categories |
| `Item` | Bakery item details, price, availability, and price validation | View Items, Select Items, Manage Items |
| `Area` | Delivery area, delivery zone, charges, and availability | Select Delivery Area |
| `OrderItem` | One item and quantity inside an order; calculates line total | Select Items, Place Order, Book Order |
| `BakeryOrder` | Order aggregate, customer/address, selected items, delivery area, status, totals, discount, and placement validation | Place Order, Book Order, Make Payment, Deliver Order |
| `Payment` | Payment method, masked details, amount, status, receipt, and assigned salesman | Make Payment |
| `Salesman` | Salesman identity, availability, and default assignment | Make Payment, Deliver Order |
| `Delivery` | Delivery status and delivery-completion rules | Deliver Order |

`OrderData` remains the current-order/session holder used by the existing screens. It creates a `BakeryOrder` domain object, and the order controller now uses the domain model for validation and saved totals. Payment and delivery actions also create and update their corresponding domain objects.

## Application use-case mapping

- **Login / Sign Up:** `Account`, `Customer`, and `Admin`.
- **View Categories / Items:** `BakeryCategory` and `Item`.
- **Select Items:** `Item` and `OrderItem`.
- **Select Delivery Area:** `Area`.
- **Place Order / Book Order:** `Customer`, `BakeryOrder`, `OrderItem`, and `Area`.
- **Make Payment:** `Payment` and `Salesman`.
- **Deliver Order:** `Delivery`, `BakeryOrder`, and `Salesman`.
- **Admin category/item maintenance:** `Admin`, `BakeryCategory`, and `Item`.

## Run

On Windows, run `run_windows.bat` from the `BakeryOrdering` folder. The modular source is in `src/`; the optional consolidated source is in `SingleFile/`.
