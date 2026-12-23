public class PlaceOrderScreenBlackBoxTest {
    public static void run() {
        OrderData.clear();
        BlackBoxTestSupport.loginCustomer();
        BlackBoxTestSupport.expectFailure(IllegalStateException.class,
                () -> OrderController.saveOrder(), "An empty cart was saved as an order.");
        String orderNo = BlackBoxTestSupport.prepareAndSaveOrder("Placed now");
        String[] order = Database.orders.findFirst("order_no", orderNo);
        BlackBoxTestSupport.check(order != null, "Placed order was not saved.");
        BlackBoxTestSupport.check("Placed now".equals(order[9]) && "Placed".equals(order[10]),
                "Immediate order type or status is incorrect.");
        BlackBoxTestSupport.check(Database.orderItems.findAll("order_id", order[0]).size() == 1,
                "Order line items were not saved with the order.");
        BlackBoxTestSupport.check(Double.parseDouble(order[15]) > 0,
                "Final payable amount was not calculated.");
        OrderData.clear();
    }
}
