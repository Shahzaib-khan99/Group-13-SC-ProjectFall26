import javax.swing.JFrame;

public class Navigator {
    public static void showLogin(JFrame from) {
        open(from, new LoginScreen());
    }

    public static void logout(JFrame from) {
        String text = "Do you want to log out?";
        if (OrderData.hasItems() || OrderData.hasOrder()) {
            text = text + "\nYour current order will be cleared.";
        }
        if (!UI.confirm(from, text)) {
            return;
        }
        OrderData.clear();
        Session.logout();
        showLogin(from);
    }

    public static void showHome(JFrame from) {
        open(from, new HomeScreen());
    }

    public static void showAdminHome(JFrame from) {
        open(from, new AdminHomeScreen());
    }

    public static void showAdminCategories(JFrame from) {
        open(from, new AdminCategoriesScreen());
    }

    public static void showAdminItems(JFrame from) {
        open(from, new AdminItemsScreen());
    }

    public static void showCategories(JFrame from) {
        open(from, new ViewCategoriesItemsScreen());
    }

    public static void showSelectItems(JFrame from) {
        if (isLocked(from)) {
            return;
        }
        open(from, new SelectItemsScreen());
    }

    public static void showDeliveryArea(JFrame from) {
        if (isLocked(from)) {
            return;
        }
        if (!OrderData.hasItems()) {
            UI.warn(from, "Your order list is empty.\nPlease select items first.");
            showSelectItems(from);
            return;
        }
        open(from, new SelectDeliveryAreaScreen());
    }

    public static void showPlaceOrder(JFrame from) {
        if (isLocked(from) || !itemsAndAreaAreReady(from)) {
            return;
        }
        open(from, new PlaceOrderScreen());
    }

    public static void showBookOrder(JFrame from) {
        if (isLocked(from) || !itemsAndAreaAreReady(from)) {
            return;
        }
        open(from, new BookOrderScreen());
    }

    public static void showPayment(JFrame from) {
        if (!OrderData.hasOrder()) {
            UI.warn(from, "Please place or book your order first.\nThe payment is made after the order.");
            showPlaceOrder(from);
            return;
        }
        open(from, new PaymentScreen());
    }

    public static void showDeliverOrder(JFrame from) {
        open(from, new DeliverOrderScreen());
    }

    public static void startNewOrder(JFrame from) {
        if ((OrderData.hasItems() || OrderData.hasOrder())
                && !UI.confirm(from, "Do you want to start a new order?\nThe current order will be cleared.")) {
            return;
        }
        OrderData.clear();
        showCategories(from);
    }

    private static boolean isLocked(JFrame from) {
        if (OrderData.hasOrder()) {
            UI.info(from, "Order " + OrderData.orderId + " is already " + OrderData.orderStatus.toLowerCase() + ".\n"
                    + "To make another order use:  File > New Order");
            return true;
        }
        return false;
    }

    private static boolean itemsAndAreaAreReady(JFrame from) {
        if (!OrderData.hasItems()) {
            UI.warn(from, "Your order list is empty.\nPlease select items first.");
            showSelectItems(from);
            return false;
        }
        if (!OrderData.hasArea()) {
            UI.warn(from, "Please select a valid delivery area first.");
            showDeliveryArea(from);
            return false;
        }
        return true;
    }

    private static void open(JFrame from, JFrame next) {
        if (!Session.loggedIn && !(next instanceof LoginScreen)) {
            next.dispose();
            next = new LoginScreen();
        }
        if (Session.loggedIn && !(next instanceof LoginScreen)) {
            boolean allowed = ScreenAccess.canOpen(next.getClass(), Session.admin);
            if (!allowed) {
                next.dispose();
                next = Session.admin ? new AdminHomeScreen() : new HomeScreen();
            }
        }
        if (from != null && from.getClass() == next.getClass()) {
            next.dispose();
            return;
        }
        if (from != null) {
            next.setBounds(from.getBounds());
            next.setExtendedState(from.getExtendedState());
        }
        next.setVisible(true);
        if (from != null) {
            from.dispose();
        }
    }
}
