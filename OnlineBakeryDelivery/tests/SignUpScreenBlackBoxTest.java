public class SignUpScreenBlackBoxTest {
    public static void run() {
        String error = OrderController.signUp(false, "screenuser", "secret123", "Screen User");
        BlackBoxTestSupport.check(error == null, "Valid customer registration was rejected: " + error);
        BlackBoxTestSupport.check(OrderController.signUp(false, "SCREENUSER", "secret123", "Screen User") != null,
                "Duplicate username was accepted without regard to letter case.");
        BlackBoxTestSupport.check(OrderController.signUp(false, "x", "123", "A") != null,
                "Invalid sign-up data was accepted.");
        BlackBoxTestSupport.check(Session.login("screenuser", "secret123"),
                "Newly registered customer could not sign in.");
        Session.logout();
    }
}
