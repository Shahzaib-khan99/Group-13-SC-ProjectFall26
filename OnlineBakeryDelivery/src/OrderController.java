import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Arrays;

public class OrderController {
    private static final String[] PAYMENT_METHODS = {
        "Credit Card", "Debit Card", "JazzCash", "EasyPaisa", "Bank Transfer"
    };

    public static String checkLogin(String username, String password) {
        return checkLogin(username, password, false);
    }

    public static String checkLogin(String username, String password, boolean admin) {
        Database.open();
        if (username == null || password == null) {
            return null;
        }
        ArrayList<String[]> rows = admin ? Database.admins.all() : Database.users.all();
        for (int i = 0; i < rows.size(); i++) {
            String[] row = rows.get(i);
            if (row[1].equalsIgnoreCase(username.trim()) && row[2].equals(hash(password))) {
                return row[3];
            }
        }
        return null;
    }

    public static boolean usernameExists(String username) {
        Database.open();
        if (username == null) {
            return false;
        }
        String normalized = username.trim().toLowerCase();
        return Database.users.findAll("username", normalized).size() > 0
                || Database.admins.findAll("username", normalized).size() > 0;
    }

    public static String signUp(boolean admin, String username, String password, String fullName) {
        Database.open();
        String error = Checks.username(username == null ? "" : username.trim());
        if (error == null) {
            error = Checks.password(password == null ? "" : password);
        }
        if (error == null) {
            error = Checks.fullName(fullName == null ? "" : fullName.trim());
        }
        if (error != null) {
            return error;
        }
        if (usernameExists(username)) {
            return "This username is already taken. Please choose another one.";
        }
        if (admin) {
            Database.admins.insert(username.trim().toLowerCase(), hash(password), fullName.trim(), now());
        } else {
            Database.users.insert(username.trim().toLowerCase(), hash(password), fullName.trim());
        }
        return null;
    }

    public static String hash(String text) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(text.getBytes("UTF-8"));
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < bytes.length; i++) {
                hex.append(String.format("%02x", bytes[i]));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Password hashing is unavailable.", e);
        }
    }

    public static String saveOrder() {
        Database.open();
        if (!Session.loggedIn || Session.admin) {
            throw new IllegalStateException("A customer must be signed in before placing an order.");
        }
        if (Database.users.findFirst("username", Session.username) == null) {
            throw new IllegalStateException("The signed-in customer account could not be found.");
        }
        String error = Checks.name(OrderData.customerName == null ? "" : OrderData.customerName.trim());
        if (error == null) {
            error = Checks.phone(OrderData.phone == null ? "" : OrderData.phone.trim());
        }
        if (error == null) {
            error = Checks.house(OrderData.house == null ? "" : OrderData.house.trim());
        }
        if (error == null) {
            error = Checks.street(OrderData.street == null ? "" : OrderData.street.trim());
        }
        if (error != null) {
            throw new IllegalStateException(error);
        }
        if (!OrderData.hasItems()) {
            throw new IllegalStateException("At least one bakery item is required.");
        }
        if (OrderData.deliveryWhen == null || OrderData.deliveryWhen.trim().isEmpty()) {
            throw new IllegalStateException("A delivery date and time are required.");
        }
        if (!"Placed now".equals(OrderData.orderType) && !"Booked for later".equals(OrderData.orderType)) {
            throw new IllegalStateException("Select an immediate order or a future booking.");
        }
        Area selectedArea = null;
        for (Area area : BakeryData.AREAS) {
            if (area.name.equalsIgnoreCase(OrderData.area)) {
                selectedArea = area;
                break;
            }
        }
        if (selectedArea == null || !selectedArea.delivers) {
            throw new IllegalStateException("Please select an available delivery area.");
        }
        for (OrderItem line : OrderData.items) {
            if (line.quantity < 1 || line.quantity > 20 || !Double.isFinite(line.price) || line.price <= 0) {
                throw new IllegalStateException("Each order item must have a valid price and a quantity from 1 to 20.");
            }
        }
        OrderData.deliveryCharges = selectedArea.charges;
        Customer customer = new Customer(Session.username, "", OrderData.customerName,
                OrderData.phone, OrderData.house, OrderData.street, "Islamabad");
        BakeryOrder domainOrder = new BakeryOrder("", customer, OrderData.items, selectedArea,
                OrderData.house, OrderData.street, "Islamabad", OrderData.orderType,
                OrderData.orderStatus, OrderData.deliveryWhen);
        error = domainOrder.validateForPlacement();
        if (error != null) {
            throw new IllegalStateException(error);
        }
        if (OrderData.orderStatus == null || OrderData.orderStatus.trim().isEmpty()) {
            OrderData.orderStatus = "Placed now".equals(OrderData.orderType) ? "Placed" : "Booked";
        }
        String orderNo = createOrderNumber();
        int orderKey;
        Database.beginTransaction();
        try {
            orderKey = Database.orders.insert(orderNo, Session.username, OrderData.customerName, OrderData.phone,
                    OrderData.house, OrderData.street, "Islamabad", OrderData.area,
                    OrderData.orderType, OrderData.orderStatus, OrderData.deliveryWhen,
                    String.valueOf(OrderData.itemsTotal()), String.valueOf(OrderData.deliveryCharges),
                    String.valueOf(OrderData.discount()), String.valueOf(OrderData.finalAmount()), now());
            for (int i = 0; i < OrderData.items.size(); i++) {
                OrderItem line = OrderData.items.get(i);
                Database.orderItems.insert(String.valueOf(orderKey), line.name, String.valueOf(line.price),
                        String.valueOf(line.quantity), String.valueOf(line.total()));
            }
            Database.commitTransaction();
        } catch (RuntimeException e) {
            Database.rollbackTransaction();
            throw e;
        }
        OrderData.orderId = orderNo;
        return orderNo;
    }

    public static void savePayment(String method, String details) {
        Database.open();
        int key = orderKey();
        if (key <= 0) {
            throw new IllegalStateException("The order must be saved before payment.");
        }
        if (OrderData.paid) {
            throw new IllegalStateException("This order has already been paid.");
        }
        if (!isPaymentMethod(method)) {
            throw new IllegalArgumentException("Choose a supported payment method.");
        }
        String error = Checks.paymentDetails(method, details == null ? "" : details.trim());
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
        long stamp = System.currentTimeMillis();
        String paymentId = "PAY-" + stamp;
        String receiptNo = "REC-" + stamp;
        Salesman salesman = Salesman.defaultSalesman();
        Payment payment = Payment.successful(paymentId, OrderData.orderId, method,
                hideDetails(details), OrderData.finalAmount(), receiptNo, salesman);
        Database.beginTransaction();
        try {
            Database.payments.insert(payment.getPaymentId(), String.valueOf(key), payment.getMethod(),
                    payment.getMaskedDetails(), payment.getAmount().toPlainString(), payment.getStatusText(),
                    payment.getReceiptNumber(), salesman.getFullName(), now());
            Database.orders.update(key, "order_status", "Paid");
            Database.commitTransaction();
        } catch (RuntimeException e) {
            Database.rollbackTransaction();
            throw e;
        }
        OrderData.paid = true;
        OrderData.paymentMethod = method;
        OrderData.paymentId = paymentId;
        OrderData.receiptNo = receiptNo;
        OrderData.salesman = salesman.getFullName();
        OrderData.orderStatus = "Paid";
    }

    public static void saveFailedPayment(String method, String details) {
        Database.open();
        int key = orderKey();
        if (key <= 0) {
            throw new IllegalStateException("The order must be saved before payment.");
        }
        if (!isPaymentMethod(method)) {
            throw new IllegalArgumentException("Choose a supported payment method.");
        }
        Database.payments.insert("PAY-" + System.currentTimeMillis(), String.valueOf(key), method,
                hideDetails(details), String.valueOf(OrderData.finalAmount()), "Failed", "", "", now());
    }

    public static void saveDeliveryStatus(String status) {
        Database.open();
        int key = orderKey();
        if (key <= 0) {
            throw new IllegalStateException("The order must be saved before delivery can be updated.");
        }
        String nextStatus = status == null ? "" : status.trim();
        if ("Delivered".equalsIgnoreCase(OrderData.orderStatus)
                || "Cancelled".equalsIgnoreCase(OrderData.orderStatus)) {
            throw new IllegalStateException("A delivered or cancelled order cannot be changed again.");
        }
        Delivery delivery = new Delivery(OrderData.orderId, OrderData.address(), OrderData.deliveryWhen, OrderData.salesman);
        delivery.updateStatus(nextStatus, OrderData.paid);
        Database.beginTransaction();
        try {
            Database.deliveries.insert(String.valueOf(key), nextStatus, now());
            Database.orders.update(key, "order_status", nextStatus);
            Database.commitTransaction();
        } catch (RuntimeException e) {
            Database.rollbackTransaction();
            throw e;
        }
        OrderData.orderStatus = nextStatus;
    }

    private static String createOrderNumber() {
        String day = new SimpleDateFormat("yyyyMMdd").format(new Date());
        int suffix = Math.abs((int) (System.nanoTime() % 1000000));
        return "OB-" + day + "-" + String.format("%06d", suffix);
    }

    private static boolean isPaymentMethod(String method) {
        return method != null && Arrays.asList(PAYMENT_METHODS).contains(method);
    }

    private static int orderKey() {
        if (OrderData.orderId == null || OrderData.orderId.trim().isEmpty()) {
            return 0;
        }
        String[] row = Database.orders.findFirst("order_no", OrderData.orderId);
        return row == null ? 0 : Integer.parseInt(row[0]);
    }

    private static String hideDetails(String details) {
        String value = details == null ? "" : details.replaceAll("\\s", "");
        if (value.length() <= 4) {
            return "****";
        }
        return "****" + value.substring(value.length() - 4);
    }

    public static String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }
}
