public class SelectDeliveryAreaScreenBlackBoxTest {
    public static void run() {
        OrderData.clear();
        Item item = BlackBoxTestSupport.availableItem();
        OrderData.addItem(item.name, item.price, 1);
        Area served = BlackBoxTestSupport.servedArea();
        String error = DeliveryAreaController.saveSelection(served.name, "12-B", "Street 5");
        BlackBoxTestSupport.check(error == null, "A valid delivery area was rejected: " + error);
        BlackBoxTestSupport.check(OrderData.area.equals(served.name)
                && OrderData.deliveryCharges == served.charges,
                "The selected delivery area or delivery charge was not saved.");
        error = DeliveryAreaController.saveSelection(BlackBoxTestSupport.unservedArea().name, "12-B", "Street 5");
        BlackBoxTestSupport.check(error != null, "An unserved area was accepted.");
        error = DeliveryAreaController.saveSelection(served.name, "", "Street 5");
        BlackBoxTestSupport.check(error != null, "An empty house number was accepted.");
        OrderData.clear();
    }
}
