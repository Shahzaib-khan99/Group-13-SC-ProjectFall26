/**
 * Session: who is logged in. The website opens with the login page,
 * and the other screens can only be opened after a successful login.
 * (The users are in the table "users" of the database.)
 */
public class Session {

    public static boolean loggedIn = false;
    public static String username = "";
    public static String fullName = "";

    /** Asks the controller (table users). Returns true and logs the user in when username and password are correct. */
    public static boolean login(String user, String password) {
        String name = OrderController.checkLogin(user, password);
        if (name == null) {
            return false;
        }
        loggedIn = true;
        username = user.toLowerCase();
        fullName = name;
        return true;
    }

    public static void logout() {
        loggedIn = false;
        username = "";
        fullName = "";
    }

    /** The demo account that is shown on the login page. */
    public static String demoUsername() {
        return "customer";
    }

    public static String demoPassword() {
        return "bakery123";
    }
}
