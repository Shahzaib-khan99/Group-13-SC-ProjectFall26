public class AdminHomeScreenBlackBoxTest {
    public static void run() {
        BlackBoxTestSupport.loginAdmin();
        BlackBoxTestSupport.check(AdminController.countCustomers() > 0,
                "Admin dashboard customer count is missing.");
        BlackBoxTestSupport.check(AdminController.countAdmins() > 0,
                "Admin dashboard administrator count is missing.");
        BlackBoxTestSupport.check(AdminController.countOrders() > 0,
                "Admin dashboard order count did not include saved orders.");
        BlackBoxTestSupport.check(AdminController.countItemsOf("Cakes") > 0,
                "Admin dashboard category item count is incorrect.");
    }
}
