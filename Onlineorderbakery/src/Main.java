import javax.swing.SwingUtilities;

/**
 * Main: start the Online Bakery website from here.
 * It opens the Login page. The main page and the other screens open after the login.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Database.open();      // opens the tables (folder "database")
                Theme.install();
                new LoginScreen().setVisible(true);
            }
        });
    }
}
