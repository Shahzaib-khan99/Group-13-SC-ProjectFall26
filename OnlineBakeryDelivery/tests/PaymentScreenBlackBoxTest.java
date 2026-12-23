public class PaymentScreenBlackBoxTest {
    public static void run() {
        OrderData.clear();
        String orderNo = BlackBoxTestSupport.prepareAndSaveOrder("Placed now");
        int before = Database.payments.count();
        OrderController.saveFailedPayment("Credit Card", "FAIL");
        BlackBoxTestSupport.check(!OrderData.paid && Database.payments.count() == before + 1,
                "A failed payment was not recorded correctly.");
        String error = Checks.paymentDetails("Credit Card", "1234");
        BlackBoxTestSupport.check(error != null, "Invalid card details passed payment validation.");
        OrderController.savePayment("Credit Card", "4111111111111111");
        BlackBoxTestSupport.check(OrderData.paid && !OrderData.receiptNo.isEmpty()
                && "Ahmed Khan".equals(OrderData.salesman),
                "Successful payment did not generate a receipt and assign a salesman.");
        String[] payment = Database.payments.findFirst("receipt_no", OrderData.receiptNo);
        BlackBoxTestSupport.check(payment != null && "Successful".equals(payment[6])
                && "****1111".equals(payment[4]),
                "Successful payment status or masked card details were not saved.");
        BlackBoxTestSupport.check("Paid".equals(BlackBoxTestSupport.rowValue(Database.orders,
                "order_no", orderNo, "order_status")), "Paid status was not reflected on the order.");
        BlackBoxTestSupport.expectFailure(IllegalStateException.class,
                () -> OrderController.savePayment("Credit Card", "4111111111111111"),
                "The same order was charged twice.");
        OrderData.clear();
    }
}
