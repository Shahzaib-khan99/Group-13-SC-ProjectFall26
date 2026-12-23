# Online Bakery Ordering System

A Java Swing application for an online bakery. The project follows a screen, controller, domain-model and persistence architecture. It supports customer ordering, future bookings, payment recording, delivery status tracking and administrator management of categories and products.

## Implemented use cases

### Customer screens 

- Sign in and create a customer account.
- View the bakery home screen and navigate to customer workflows.
- Browse categories and products with keyword, availability and price filters.
- Add products to a cart, increase or reduce quantities, remove items and review totals.
- Select a served delivery area and save the delivery address.
- Place an immediate order or book a future delivery.
- Validate customer details, delivery address, selected products, area and payment input.
- Calculate delivery charges, a 10% discount when the delivery-inclusive total is greater than Rs. 1,000, and the amount payable.
- Record successful and failed payments, mask payment details, issue a receipt number and assign a salesman.
- Verify payment before delivery; record ready, pending delivery, delivered and cancelled states.

### Administrator screens

- Sign in through the administrator role.
- View customer, administrator, order and category statistics.
- Add, rename and delete product categories.
- Add, edit and delete products, update their category, description, price and availability.

## Architecture

| Layer | Classes | Responsibility |
|---|---|---|
| Screens | `LoginScreen`, `HomeScreen`, `ViewCategoriesItemsScreen`, `SelectItemsScreen`, `SelectDeliveryAreaScreen`, `PlaceOrderScreen`, `BookOrderScreen`, `PaymentScreen`, `DeliverOrderScreen`, `AdminHomeScreen`, `AdminCategoriesScreen`, `AdminItemsScreen` | Swing user interface and screen navigation |
| Controllers | `OrderController`, `AdminController`, `CatalogController`, `DeliveryAreaController`, `ScreenAccess` | Authentication, validation, catalog filtering, order processing, payment, delivery and admin operations |
| Domain model | `Account`, `Customer`, `Admin`, `BakeryCategory`, `Item`, `Area`, `OrderItem`, `BakeryOrder`, `Payment`, `Salesman`, `Delivery` | Business entities, state and rules |
| Persistence | `Database`, `Table`, `JdbcStore`, `DatabaseConfig` | MySQL JDBC storage with local text-file fallback |

## MySQL database connectivity

The application now supports MySQL through JDBC. It creates the required tables from `database/schema.sql` when a configured MySQL connection is available. The application uses parameterized SQL for inserts, updates and deletes. The MySQL Connector/J driver is a runtime dependency; no third-party type is required to compile the Java source.

### Configure MySQL on Windows

1. Start MySQL Server using MySQL Workbench, XAMPP or your installed MySQL service.
2. Create a database named `online_bakery` in phpMyAdmin or MySQL Workbench:

   ```sql
   CREATE DATABASE online_bakery;
   ```

3. Copy `database/db.properties.example` to `database/db.properties`.
4. Edit `database/db.properties` with your MySQL URL, username and password. For a standard local setup:

   ```properties
   url=jdbc:mysql://localhost:3306/online_bakery?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
   username=root
   password=YOUR_MYSQL_PASSWORD
   ```

5. Add MySQL Connector/J to the project's `lib` folder. With Maven installed, run:

   ```bash
   mvn dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=lib
   ```

   Alternatively, add the `mysql-connector-j` JAR from your MySQL Connector/J installation to `lib`.

6. Run `START_BAKERY.bat`. The launcher compiles the modular Java source and starts the application with `lib` on the runtime classpath. The first run creates the tables and seeds the demo accounts, categories, items and delivery areas if the tables are empty.

The application prints its active storage mode at startup. When MySQL is configured and the driver/server are available, it reports `MySQL`. When MySQL is not configured or cannot be reached, it uses the local text files in `database/` so the project can still run. Set `BAKERY_DB_URL`, `BAKERY_DB_USER` and `BAKERY_DB_PASSWORD` environment variables instead of creating `db.properties` when preferred. System properties `bakery.db.url`, `bakery.db.user` and `bakery.db.password` are also supported.

The MySQL credentials file `database/db.properties` is excluded by `.gitignore` and should not be uploaded to a public repository.

## Run on Windows

1. Extract the complete ZIP file.
2. Open the extracted `bakeryOnlineOrderingfinal` folder.
3. Double-click `START_BAKERY.bat` or run `run_windows.bat`.
4. To run all tests, double-click `START_TESTS.bat` or run `test_windows.bat`.

A full JDK is required to compile the source and run tests. The application source uses Java 8-compatible language features.

## Run on Linux/macOS

```bash
chmod +x run.sh test.sh
./run.sh
```

Run the test suite with:

```bash
./test.sh
```

## Week 15 black-box testing

The project includes black-box test groups for each of the 13 screens. They check the observable outcomes of the user workflows through the controllers and public application interfaces, without depending on private Swing fields or displaying GUI dialogs. The test groups cover:

1. Login
2. Sign up
3. Home and role-based screen access
4. View categories and items
5. Select items and cart quantity boundaries
6. Select delivery area and validate address input
7. Place an immediate order
8. Book a future order
9. Failed and successful payment processing
10. Delivery payment verification and delivery status changes
11. Admin dashboard data
12. Category create, rename and delete
13. Item create, update and delete

The suite runs against an isolated temporary local data folder and does not change the project's demo data. The existing domain-model test checks account, category, order totals, discounts, payment and delivery rules. The startup test checks the demo data, logos and all product/category images.

Run all three groups with `test_windows.bat` or `./test.sh`. The included automated tests run in local-file mode so they do not require a MySQL server. A live MySQL connection still requires a running local MySQL server, a valid `database/db.properties` file and the Connector/J JAR in `lib`.

## Demo accounts

| Role | Username | Password |
|---|---|---|
| Customer | `customer` | `bakery123` |
| Customer | `shahzaib` | `cs322lab` |
| Customer / staff demo | `staff` | `staff123` |
| Admin | `admin` | `admin123` |

New registrations are stored through the active persistence provider. Passwords are stored as SHA-256 hashes.

## Project structure

```text
bakeryOnlineOrderingfinal/
├── src/                    Modular Java source and screens
├── tests/                  Domain, startup and 13 screen-level black-box test groups
├── database/               MySQL schema, configuration example and local data files
├── images/                 Bakery logo, artwork and item/category images
├── lib/                    Place MySQL Connector/J here when using MySQL
├── out/                    Compiled application classes
├── test-out/               Compiled test classes
├── SingleFile/             Original single-file snapshot (legacy; use src/ for this completed build)
├── dist/                   Refreshed executable JAR
├── pom.xml                 Maven project and MySQL Connector/J dependency
├── START_BAKERY.bat        Source-compiling Windows launcher
├── START_TESTS.bat         Windows test launcher
├── run_windows.bat         Windows compile and run script
├── run.sh                  Linux/macOS compile and run script
├── test_windows.bat        Windows test script
└── test.sh                 Linux/macOS test script
```
