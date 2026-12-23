public class AdminItemsScreenBlackBoxTest {
    public static void run() {
        BlackBoxTestSupport.loginAdmin();
        String error = AdminController.addItem("Pastries", "Test Cinnamon Roll",
                "Black box test product", 350, true);
        BlackBoxTestSupport.check(error == null, "Admin could not add a bakery item: " + error);
        BlackBoxTestSupport.check(AdminController.addItem("Pastries", "Test Cinnamon Roll",
                "Duplicate test product", 300, true) != null,
                "Duplicate item name was accepted.");
        error = AdminController.updateItem("Test Cinnamon Roll", "Cakes", "Test Cinnamon Roll Updated",
                "Updated black box product", 425.50, false);
        BlackBoxTestSupport.check(error == null, "Admin could not update a bakery item: " + error);
        Item updated = null;
        for (Item item : BakeryData.ITEMS) {
            if (item.name.equals("Test Cinnamon Roll Updated")) {
                updated = item;
                break;
            }
        }
        BlackBoxTestSupport.check(updated != null && !updated.available && updated.price == 425.50,
                "Item update did not change the category, price, name and availability.");
        error = AdminController.deleteItem("Test Cinnamon Roll Updated");
        BlackBoxTestSupport.check(error == null, "Admin could not delete a bakery item.");
        BlackBoxTestSupport.check(AdminController.addItem("Cakes", "Bad Item", "Invalid", -5, true) != null,
                "An invalid item price was accepted.");
        BlackBoxTestSupport.expectFailure(SecurityException.class,
                () -> {
                    Session.logout();
                    AdminController.addCategory("Customer Cannot Add");
                }, "A logged-out visitor could access admin category management.");
    }
}
