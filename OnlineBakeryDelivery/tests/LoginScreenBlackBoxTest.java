public class LoginScreenBlackBoxTest {
    public static void run() {
        Session.logout();
        BlackBoxTestSupport.check(!Session.login("customer", "wrong-password"),
                "Login screen accepted an incorrect password.");
        BlackBoxTestSupport.check(Session.login("customer", "bakery123"),
                "Login screen rejected a valid customer account.");
        BlackBoxTestSupport.check(!Session.admin && "customer".equals(Session.username),
                "Customer login did not create the correct session.");
        Session.logout();
        BlackBoxTestSupport.check(Session.login("admin", "admin123", true),
                "Login screen rejected a valid admin account.");
        BlackBoxTestSupport.check(Session.admin, "Admin login did not set the admin role.");
        Session.logout();
    }
}
