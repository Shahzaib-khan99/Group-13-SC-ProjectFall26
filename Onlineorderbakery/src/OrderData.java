import java.util.ArrayList;

/**
 * OrderData: the order of the customer. Every screen reads and writes the order here,
 * so the information travels from one screen to the next (this is the "linkage").
 * Everything is "static", so there is only one order at a time.
 */
public class OrderData {

    // Step 2: items chosen on the Select Items screen
    public static ArrayList<OrderItem> items = new ArrayList<OrderItem>();

    // Step 3: delivery area and address chosen on the Select Delivery Area screen
    public static String area = "";
    public static String house = "";
    public static String street = "";
    public static double deliveryCharges = 0;

    // Step 4: customer and order details (Place Order or Book Order screen)
    public static String customerName = "";
    public static String phone = "";
    public static String orderId = "";
    public static String orderType = "";      // "Placed now" or "Booked for later"
    public static String orderStatus = "";    // "Placed", "Booked", "Delivered", "Cancelled" ...
    public static String deliveryWhen = "";   // delivery date and time as text

    // Step 5: payment (Make Payment screen)
    public static boolean paid = false;
    public static String paymentId = "";
    public static String receiptNo = "";
    public static String paymentMethod = "";
    public static String salesman = "";

    // ---------------------------------------------------------------------
    //  Items
    // ---------------------------------------------------------------------

    /** Adds an item. If the item is already in the list, only its quantity grows. */
    public static void addItem(String name, double price, int quantity) {
        OrderItem old = findItem(name);
        if (old != null) {
            old.quantity = old.quantity + quantity;
        } else {
            items.add(new OrderItem(name, price, quantity));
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

    // ---------------------------------------------------------------------
    //  Amounts
    // ---------------------------------------------------------------------

    /** Total price of all items (without delivery charges). */
    public static double itemsTotal() {
        double sum = 0;
        for (int i = 0; i < items.size(); i++) {
            sum = sum + items.get(i).total();
        }
        return sum;
    }

    /** Number of pieces in the order (for example 2 cakes + 3 cookies = 5). */
    public static int itemCount() {
        int count = 0;
        for (int i = 0; i < items.size(); i++) {
            count = count + items.get(i).quantity;
        }
        return count;
    }

    /** Items total + delivery charges. */
    public static double orderTotal() {
        return itemsTotal() + deliveryCharges;
    }

    /** 10% discount when the order total is more than Rs. 1000. */
    public static double discount() {
        if (orderTotal() > 1000) {
            return orderTotal() * 0.10;
        }
        return 0;
    }

    /** Amount the customer has to pay. */
    public static double finalAmount() {
        return orderTotal() - discount();
    }

    // ---------------------------------------------------------------------
    //  Questions that the screens ask
    // ---------------------------------------------------------------------

    public static boolean hasItems() {
        return !items.isEmpty();
    }

    public static boolean hasArea() {
        return !area.isEmpty();
    }

    /** True after the order is placed or booked. */
    public static boolean hasOrder() {
        return !orderId.isEmpty();
    }

    public static String address() {
        return "House " + house + ", " + street + ", " + area + ", Islamabad";
    }

    // ---------------------------------------------------------------------
    //  Clearing
    // ---------------------------------------------------------------------

    /** Forgets the delivery area (used when the customer cancels the area selection). */
    public static void clearArea() {
        area = "";
        house = "";
        street = "";
        deliveryCharges = 0;
    }

    /** Starts a completely new order. */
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
