import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class DomainModelSmokeTest {
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expectIllegalState(Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError(message);
        } catch (IllegalStateException expected) {
            check(expected.getMessage() != null, message);
        }
    }

    public static void main(String[] args) {
        String passwordHash = Account.hashPassword("bakery123");
        Customer customer = new Customer("testcustomer", passwordHash, "Test Customer",
                "03001234567", "12-B", "Street 5", "Islamabad");
        check(customer.matchesPassword("bakery123"), "Customer password verification failed.");
        check(!customer.matchesPassword("wrong-password"), "Incorrect password was accepted.");

        BakeryCategory category = new BakeryCategory(1, "Cakes", true);
        category.rename("Celebration Cakes");
        check(category.matches("celebration cakes"), "Category rename failed.");
        category.setActive(false);
        check(!category.isActive(), "Category active state failed.");

        Area area = new Area("F-7", "Central Islamabad", 100, true);
        List<OrderItem> items = new ArrayList<OrderItem>();
        items.add(new OrderItem("Chocolate Cake", 1500, 1));
        items.add(new OrderItem("Vanilla Cupcake", 220, 2));
        BakeryOrder order = new BakeryOrder("OB-TEST-0001", customer, items, area,
                "12-B", "Street 5", "Islamabad", "Immediate", "Pending", "15-12-2026 05:00 PM");

        check(order.validateForPlacement() == null, "A valid bakery order was rejected.");
        check(order.getItemsSubtotal().compareTo(new BigDecimal("1940.00")) == 0,
                "Order subtotal calculation failed.");
        check(order.getOrderTotal().compareTo(new BigDecimal("2040.00")) == 0,
                "Delivery-inclusive total calculation failed.");
        check(order.getDiscount().compareTo(new BigDecimal("204.00")) == 0,
                "Discount calculation failed.");
        check(order.getFinalAmount().compareTo(new BigDecimal("1836.00")) == 0,
                "Final amount calculation failed.");

        Salesman salesman = Salesman.defaultSalesman();
        Payment payment = Payment.successful("PAY-TEST-1", order.getOrderId(), "Card",
                "****4567", order.getFinalAmount().doubleValue(), "REC-TEST-1", salesman);
        check(payment.isSuccessful(), "Successful payment status was not stored.");
        check("Ahmed Khan".equals(payment.getSalesman().getFullName()), "Salesman assignment failed.");

        Delivery delivery = new Delivery(order.getOrderId(), order.getAddress(),
                order.getDeliveryWhen(), salesman.getFullName());
        expectIllegalState(() -> delivery.updateStatus("Delivered", false),
                "Delivery without payment should be rejected.");
        delivery.updateStatus("Ready for Delivery", true);
        delivery.updateStatus("Delivered", true);
        check(delivery.isDelivered(), "Delivery completion status failed.");
        check(delivery.getDeliveredAt() != null, "Delivery completion timestamp was not stored.");

        System.out.println("PASS: account, category, order totals, discount, payment, salesman, and delivery rules.");
    }
}
