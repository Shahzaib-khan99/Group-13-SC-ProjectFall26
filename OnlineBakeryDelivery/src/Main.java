import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Database.open();
                System.out.println("Storage mode: " + Database.storageMode());
                System.out.println(Database.connectionMessage());
                Theme.install();
                new LoginScreen().setVisible(true);
            }
        });
    }
}
