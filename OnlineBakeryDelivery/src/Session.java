public class Session {
    public static boolean loggedIn = false;
    public static String username = "";
    public static String fullName = "";
    public static boolean admin = false;

    public static boolean login(String user, String password) {
        return login(user, password, false);
    }

    public static boolean login(String user, String password, boolean asAdmin) {
        String name = OrderController.checkLogin(user, password, asAdmin);
        if (name == null) {
            return false;
        }
        loggedIn = true;
        username = user.toLowerCase();
        fullName = name;
        admin = asAdmin;
        return true;
    }

    public static void logout() {
        loggedIn = false;
        username = "";
        fullName = "";
        admin = false;
    }

    public static String demoUsername() {
        return "customer";
    }

    public static String demoPassword() {
        return "bakery123";
    }

    public static String demoAdminUsername() {
        return "admin";
    }

    public static String demoAdminPassword() {
        return "admin123";
    }
}
