import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

/**
 * OrderController: the CONTROLLER class.
 * The screens do not touch the database. They give the data to this class and the
 * controller saves it in the tables:
 *
 *   Login screen         -> checkLogin()          (table users)
 *   Place / Book Order   -> saveOrder()           (tables orders, order_items)
 *   Make Payment         -> savePayment()         (table payments, order status)
 *                           saveFailedPayment()
 *   Deliver Order        -> saveDeliveryStatus()  (table deliveries, order status)
 */
public class OrderController {

    // ---------------------------------------------------------------------
    //  Login
    // ---------------------------------------------------------------------

    /** Returns the full name when the username and password are correct, otherwise null. */
    public static String checkLogin(String username, String password) {
        Database.open();
        ArrayList<String[]> rows = Database.users.all();
        for (int i = 0; i < rows.size(); i++) {
            String[] row = rows.get(i);
            if (row[1].equalsIgnoreCase(username) && row[2].equals(hash(password))) {
                return row[3];
            }
        }
        return null;
    }

    /** Passwords are saved as SHA-256 hash, not as plain text. */
    public static String hash(String text) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(text.getBytes("UTF-8"));
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < bytes.length; i++) {
                hex.append(String.format("%02x", bytes[i]));
            }
            return hex.toString();
        } catch (Exception e) {
            return text;     // cannot happen: SHA-256 and UTF-8 exist in every Java
        }
    }

    // ---------------------------------------------------------------------
    //  Orders
    // ---------------------------------------------------------------------

    /**
     * Saves the order of OrderData (customer, address, delivery time, amounts and all items).
     * The screen has to fill OrderData.orderType, orderStatus and deliveryWhen first.
     * Returns the new Order ID (for example OB-20261202-0001) and also puts it in OrderData.orderId.
     */
    public static String saveOrder() {
        Database.open();
        int id = Database.orders.nextId();
        String day = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String orderNo = "OB-" + day + "-" + String.format("%04d", id);

        Database.orders.insert(orderNo, Session.username, OrderData.customerName, OrderData.phone,
                OrderData.house, OrderData.street, "Islamabad", OrderData.area,
                OrderData.orderType, OrderData.orderStatus, OrderData.deliveryWhen,
                String.valueOf(OrderData.itemsTotal()), String.valueOf(OrderData.deliveryCharges),
                String.valueOf(OrderData.discount()), String.valueOf(OrderData.finalAmount()), now());

        Database.orderItems.setAutoSave(false);
        for (int i = 0; i < OrderData.items.size(); i++) {
            OrderItem line = OrderData.items.get(i);
            Database.orderItems.insert(String.valueOf(id), line.name, String.valueOf(line.price),
                    String.valueOf(line.quantity), String.valueOf(line.total()));
        }
        Database.orderItems.save();
        Database.orderItems.setAutoSave(true);

        OrderData.orderId = orderNo;
        return orderNo;
    }

    // ---------------------------------------------------------------------
    //  Payment
    // ---------------------------------------------------------------------

    /** A successful payment: saves it, makes the payment id and receipt number and sets the order status "Paid". */
    public static void savePayment(String method, String details) {
        Database.open();
        long stamp = System.currentTimeMillis();
        OrderData.paid = true;
        OrderData.paymentMethod = method;
        OrderData.paymentId = "PAY-" + stamp;
        OrderData.receiptNo = "REC-" + stamp;
        OrderData.salesman = "Ahmed Khan";
        OrderData.orderStatus = "Paid";

        Database.payments.insert(OrderData.paymentId, String.valueOf(orderKey()), method, hideDetails(details),
                String.valueOf(OrderData.finalAmount()), "Successful", OrderData.receiptNo, OrderData.salesman, now());
        changeOrderStatus("Paid");
    }

    /** A failed payment is also saved (the customer can try again). */
    public static void saveFailedPayment(String method, String details) {
        Database.open();
        Database.payments.insert("PAY-" + System.currentTimeMillis(), String.valueOf(orderKey()), method,
                hideDetails(details), String.valueOf(OrderData.finalAmount()), "Failed", "", "", now());
    }

    // ---------------------------------------------------------------------
    //  Delivery
    // ---------------------------------------------------------------------

    /** Saves a new delivery status ("Ready for Delivery", "Delivered", "Cancelled" ...) of the order. */
    public static void saveDeliveryStatus(String status) {
        Database.open();
        OrderData.orderStatus = status;
        Database.deliveries.insert(String.valueOf(orderKey()), status, now());
        changeOrderStatus(status);
    }

    // ---------------------------------------------------------------------
    //  Small helpers
    // ---------------------------------------------------------------------

    /** The key (order_id) of the current order in the table orders. */
    private static int orderKey() {
        String[] row = Database.orders.findFirst("order_no", OrderData.orderId);
        return row == null ? 0 : Integer.parseInt(row[0]);
    }

    private static void changeOrderStatus(String status) {
        Database.orders.update(orderKey(), "order_status", status);
    }

    /** Card numbers and account numbers are not saved completely: only the last 4 characters. */
    private static String hideDetails(String details) {
        if (details.length() <= 4) {
            return "****";
        }
        return "****" + details.substring(details.length() - 4);
    }

    private static String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }
}
