public class DeliverOrderScreenBlackBoxTest {
    public static void run() {
        OrderData.clear();
        BlackBoxTestSupport.prepareAndSaveOrder("Placed now");
        BlackBoxTestSupport.expectFailure(IllegalStateException.class,
                () -> OrderController.saveDeliveryStatus("Delivered"),
                "An unpaid order was delivered.");
        OrderController.savePayment("Credit Card", "4111111111111111");
        OrderController.saveDeliveryStatus("Ready for Delivery");
        OrderController.saveDeliveryStatus("Pending Delivery");
        OrderController.saveDeliveryStatus("Delivered");
        BlackBoxTestSupport.check("Delivered".equals(OrderData.orderStatus),
                "Delivery completion status was not updated.");
        String[] saved = Database.orders.findFirst("order_no", OrderData.orderId);
        BlackBoxTestSupport.check(saved != null && "Delivered".equals(saved[10]),
                "Delivered status was not saved to the order record.");
        BlackBoxTestSupport.check(Database.deliveries.findAll("order_id", saved[0]).size() == 3,
                "Delivery status history was not recorded.");
        BlackBoxTestSupport.expectFailure(IllegalStateException.class,
                () -> OrderController.saveDeliveryStatus("Pending Delivery"),
                "A delivered order was allowed to return to an earlier delivery state.");
        OrderData.clear();
        BlackBoxTestSupport.prepareAndSaveOrder("Placed now");
        OrderController.saveDeliveryStatus("Cancelled");
        BlackBoxTestSupport.expectFailure(IllegalStateException.class,
                () -> OrderController.saveDeliveryStatus("Ready for Delivery"),
                "A cancelled order was allowed to move back into delivery.");
        OrderData.clear();
    }
}
