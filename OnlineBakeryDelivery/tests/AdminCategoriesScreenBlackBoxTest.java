public class AdminCategoriesScreenBlackBoxTest {
    public static void run() {
        BlackBoxTestSupport.loginAdmin();
        String error = AdminController.addCategory("Test Desserts");
        BlackBoxTestSupport.check(error == null, "Admin could not add a category: " + error);
        BlackBoxTestSupport.check(AdminController.addCategory("test desserts") != null,
                "Duplicate category name was accepted.");
        error = AdminController.renameCategory("Test Desserts", "Test Bakery Treats");
        BlackBoxTestSupport.check(error == null && BakeryData.CATEGORIES.contains("Test Bakery Treats"),
                "Admin could not rename a category.");
        error = AdminController.deleteCategory("Test Bakery Treats");
        BlackBoxTestSupport.check(error == null && !BakeryData.CATEGORIES.contains("Test Bakery Treats"),
                "Admin could not delete a category.");
        BlackBoxTestSupport.check(AdminController.addCategory("!") != null,
                "Invalid category text was accepted.");
    }
}
