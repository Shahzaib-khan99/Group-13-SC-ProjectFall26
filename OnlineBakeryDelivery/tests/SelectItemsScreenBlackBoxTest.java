public class SelectItemsScreenBlackBoxTest {
    public static void run() {
        OrderData.clear();
        Item item = BlackBoxTestSupport.availableItem();
        OrderData.addItem(item.name, item.price, 2);
        OrderData.addItem(item.name, item.price, 3);
        BlackBoxTestSupport.check(OrderData.itemCount() == 5, "Selecting the same item did not update its quantity.");
        BlackBoxTestSupport.check(OrderData.findItem(item.name).total() == item.price * 5,
                "Selected item subtotal is incorrect.");
        BlackBoxTestSupport.expectFailure(IllegalArgumentException.class,
                () -> OrderData.addItem(item.name, item.price, 16),
                "The cart allowed more than 20 of one item.");
        BlackBoxTestSupport.expectFailure(IllegalArgumentException.class,
                () -> OrderData.addItem(item.name, item.price, 0),
                "The cart accepted a zero quantity.");
        BlackBoxTestSupport.check(OrderData.itemCount() == 5,
                "A rejected quantity changed the existing cart.");
        OrderData.clear();
    }
}
