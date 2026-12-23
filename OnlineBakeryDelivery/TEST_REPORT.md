# Week 15 Black-Box Test Report

Test suite: `ScreenBlackBoxTestSuite`

Test execution environment: Java headless mode with an isolated temporary data directory and local-file persistence. The GUI is not opened; tests verify the observable results of each screen's public controller actions and application workflows.

| Screen / use case | Main test coverage | Result |
|---|---|---|
| MySQL Configuration | Reads JDBC URL, username and password; checks system-property override | PASS |
| Login | Rejects an incorrect password; authenticates customer and admin roles | PASS |
| Sign Up | Validates required fields; prevents duplicate usernames; signs in a new customer | PASS |
| Home | Selects the correct customer/admin home screen; blocks customer access to admin screens | PASS |
| View Categories and Items | Loads catalog data; searches by name; applies category, stock and price filters | PASS |
| Select Items | Adds items; merges quantities; calculates subtotals; rejects invalid and over-limit quantities | PASS |
| Select Delivery Area | Saves a served area and address; applies delivery charges; rejects unserved areas and invalid addresses | PASS |
| Place Order | Rejects an empty cart; saves immediate orders and order line items; checks totals | PASS |
| Book Order | Checks the booking window; saves a future booking and its status | PASS |
| Payment | Records failed payments; validates card input; masks successful payment details; prevents duplicate payment | PASS |
| Deliver Order | Blocks delivery before payment; records ready, pending, delivered and cancelled states; prevents changes after final states | PASS |
| Admin Home | Returns customer, admin, order and category item counts | PASS |
| Admin Categories | Adds, renames and deletes categories; rejects duplicates and invalid names | PASS |
| Admin Items | Adds, updates and deletes items; handles category, price and availability; blocks unauthorised changes | PASS |

## Execution summary

- Existing domain-model tests: PASS
- Existing project startup and image checks: PASS
- MySQL configuration tests: PASS
- Screen-level black-box groups: 13 of 13 PASS

## Database integration limitation

The project includes JDBC-based MySQL persistence, schema initialization and transaction handling. The automated suite deliberately runs in isolated local-file mode. A live MySQL integration test requires a running MySQL Server, credentials in `database/db.properties`, and the MySQL Connector/J driver in `lib`; those server and driver resources were not included with the uploaded project, so a live connection was not executed in this environment.
