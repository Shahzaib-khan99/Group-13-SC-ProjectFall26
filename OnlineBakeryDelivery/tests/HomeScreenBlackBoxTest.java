public class HomeScreenBlackBoxTest {
    public static void run() {
        BlackBoxTestSupport.check(ScreenAccess.homeScreen(false) == HomeScreen.class,
                "Customer home screen selection is incorrect.");
        BlackBoxTestSupport.check(ScreenAccess.homeScreen(true) == AdminHomeScreen.class,
                "Admin home screen selection is incorrect.");
        BlackBoxTestSupport.check(ScreenAccess.canOpen(HomeScreen.class, false),
                "Customer could not access the customer home screen.");
        BlackBoxTestSupport.check(!ScreenAccess.canOpen(AdminItemsScreen.class, false),
                "Customer access to admin item management was not blocked.");
        BlackBoxTestSupport.check(ScreenAccess.canOpen(AdminItemsScreen.class, true),
                "Admin could not access item management.");
    }
}