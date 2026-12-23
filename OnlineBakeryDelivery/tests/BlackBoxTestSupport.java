import java.time.LocalDate;

public class BlackBoxTestSupport {
    public static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void expectFailure(Class<? extends Throwable> type, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable error) {
            if (type.isInstance(error)) {
                return;
            }
            throw new AssertionError(message + ": unexpected " + error.getClass().getSimpleName(), error);
        }
        throw new AssertionError(message);
    }

    public static void loginCustomer() {
        Session.logout();
        check(Session.login("customer", "bakery123"), "Customer login failed during test setup.");
    }

    public static void loginAdmin() {
        Session.logout();
        check(Session.login("admin", "admin123", true), "Admin login failed during test setup.");
    }

    public static Item availableItem() {
        for (Item item : BakeryData.ITEMS) {
            if (item.available) {
                return item;
            }
        }
        throw new AssertionError("No available bakery item exists.");
    }

    public static Area servedArea() {
        for (Area area : BakeryData.AREAS) {
            if (area.delivers) {
                return area;
            }
        }
        throw new AssertionError("No served delivery area exists.");
    }

    public static Area unservedArea() {
        for (Area area : BakeryData.AREAS) {
            if (!area.delivers) {
                return area;
            }
        }
        throw new AssertionError("No unserved delivery area exists.");
    }

    public static String prepareAndSaveOrder(String type) {
        loginCustomer();
        OrderData.clear();
        Item item = availableItem();
        Area area = servedArea();
        OrderData.addItem(item.name, item.price, 1);
        String error = DeliveryAreaController.saveSelection(area.name, "12-B", "Street 5");
        check(error == null, "Could not save delivery details: " + error);
        OrderData.customerName = "Test Customer";
        OrderData.phone = "03123456789";
        OrderData.orderType = type;
        OrderData.orderStatus = "Placed now".equals(type) ? "Placed" : "Booked";
        LocalDate date = LocalDate.now().plusDays("Placed now".equals(type) ? 2 : Schedule.BOOK_FROM);
        OrderData.deliveryWhen = date.format(Schedule.DAY) + " at 12:00 PM";
        return OrderController.saveOrder();
    }

    public static String rowValue(Table table, String keyColumn, String key, String valueColumn) {
        String[] row = table.findFirst(keyColumn, key);
        return row == null ? null : table.get(row, valueColumn);
    }
}
