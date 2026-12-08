import javax.swing.JFrame;

/**
 * Navigator: the LINKAGE between all screens is written in this one file.
 * Every screen (and the menu) calls these methods to open another screen.
 * Each method first checks the rules (for example: no items = cannot choose the delivery area).
 *
 * Order of the screens:
 *   Login -> Home -> View Categories -> Select Items -> Select Delivery Area
 *         -> Place Order (or Book Order) -> Make Payment -> Deliver Order
 * Only the Login page can be opened without a login.
 */
public class Navigator {

    public static void showLogin(JFrame from) {
        open(from, new LoginScreen());
    }

    /** Logs the user out and goes back to the login page (asks first). */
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

    /** Starts a new order (asks first when there is already an order). */
    public static void startNewOrder(JFrame from) {
        if ((OrderData.hasItems() || OrderData.hasOrder())
                && !UI.confirm(from, "Do you want to start a new order?\nThe current order will be cleared.")) {
            return;
        }
        OrderData.clear();
        showCategories(from);
    }

    // ---------------------------------------------------------------------

    /** After the order is placed the items and the area cannot be changed any more. */
    private static boolean isLocked(JFrame from) {
        if (OrderData.hasOrder()) {
            UI.info(from, "Order " + OrderData.orderId + " is already " + OrderData.orderStatus.toLowerCase() + ".\n"
                    + "To make another order use:  File > New Order");
            return true;
        }
        return false;
    }

    /** Place Order and Book Order need items and a delivery area. */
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

    /** Shows the next screen and closes the old one (the new screen gets the same place and size). */
    private static void open(JFrame from, JFrame next) {
        if (!Session.loggedIn && !(next instanceof LoginScreen)) {
            next.dispose();                 // nobody is logged in: only the login page can be shown
            next = new LoginScreen();
        }
        if (from != null && from.getClass() == next.getClass()) {
            next.dispose();      // we are already on this screen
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
