import java.util.ArrayList;

public class OrderData {
    public static ArrayList<OrderItem> items = new ArrayList<OrderItem>();

    public static String area = "";
    public static String house = "";
    public static String street = "";
    public static double deliveryCharges = 0;

    public static String customerName = "";
    public static String phone = "";
    public static String orderId = "";
    public static String orderType = "";
    public static String orderStatus = "";
    public static String deliveryWhen = "";

    public static boolean paid = false;
    public static String paymentId = "";
    public static String receiptNo = "";
    public static String paymentMethod = "";
    public static String salesman = "";

    public static void addItem(String name, double price, int quantity) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name is required.");
        }
        if (!Double.isFinite(price) || price <= 0) {
            throw new IllegalArgumentException("Item price must be greater than zero.");
        }
        if (quantity < 1 || quantity > 20) {
            throw new IllegalArgumentException("Quantity must be between 1 and 20.");
        }
        OrderItem old = findItem(name);
        if (old != null) {
            old.quantity = old.quantity + quantity;
        } else {
            items.add(new OrderItem(name.trim(), price, quantity));
        }
        if (old != null && old.quantity > 20) {
            old.quantity = old.quantity - quantity;
            throw new IllegalArgumentException("You can order at most 20 pieces of one item.");
        }
    }

    public static OrderItem findItem(String name) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).name.equals(name)) {
                return items.get(i);
            }
        }
        return null;
    }

    public static double itemsTotal() {
        double sum = 0;
        for (int i = 0; i < items.size(); i++) {
            sum = sum + items.get(i).total();
        }
        return sum;
    }

    public static int itemCount() {
        int count = 0;
        for (int i = 0; i < items.size(); i++) {
            count = count + items.get(i).quantity;
        }
        return count;
    }

    public static double orderTotal() {
        return itemsTotal() + deliveryCharges;
    }

    public static double discount() {
        if (orderTotal() > 1000) {
            return orderTotal() * 0.10;
        }
        return 0;
    }

    public static double finalAmount() {
        return orderTotal() - discount();
    }

    public static boolean hasItems() {
        return !items.isEmpty();
    }

    public static boolean hasArea() {
        return !area.isEmpty();
    }

    public static boolean hasOrder() {
        return !orderId.isEmpty();
    }

    public static String address() {
        return "House " + house + ", " + street + ", " + area + ", Islamabad";
    }

    public static void clearArea() {
        area = "";
        house = "";
        street = "";
        deliveryCharges = 0;
    }

    public static void clear() {
        items.clear();
        clearArea();
        customerName = "";
        phone = "";
        orderId = "";
        orderType = "";
        orderStatus = "";
        deliveryWhen = "";
        paid = false;
        paymentId = "";
        receiptNo = "";
        paymentMethod = "";
        salesman = "";
    }
}
