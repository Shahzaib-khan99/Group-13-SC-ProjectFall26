import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class AppMenuBar extends JMenuBar {
    private static final long serialVersionUID = 1L;
    private JFrame frame;

    public AppMenuBar(JFrame frame, Color color) {
        this.frame = frame;
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE));

        if (Session.admin) {
            JMenu adminFile = menu("File", color);
            item(adminFile, "Admin Home", "ctrl H", e -> Navigator.showAdminHome(frame));
            adminFile.addSeparator();
            item(adminFile, "Log Out", "ctrl L", e -> Navigator.logout(frame));
            item(adminFile, "Exit", "ctrl Q", e -> exitProgram());

            JMenu manage = menu("Manage", color);
            item(manage, "Categories", null, e -> Navigator.showAdminCategories(frame));
            item(manage, "Items", null, e -> Navigator.showAdminItems(frame));

            JMenu adminHelp = menu("Help", color);
            item(adminHelp, "How to Manage", null, e -> showHowToManage(frame));
            item(adminHelp, "About Online Bakery", null, e -> showAbout());
            return;
        }

        JMenu file = menu("File", color);
        item(file, "Home", "ctrl H", e -> Navigator.showHome(frame));
        item(file, "New Order", "ctrl N", e -> Navigator.startNewOrder(frame));
        file.addSeparator();
        item(file, "Log Out", "ctrl L", e -> Navigator.logout(frame));
        item(file, "Exit", "ctrl Q", e -> exitProgram());

        JMenu order = menu("Order", color);
        item(order, "1.  View Categories and Items", null, e -> Navigator.showCategories(frame));
        item(order, "2.  Select Items", null, e -> Navigator.showSelectItems(frame));
        item(order, "3.  Select Delivery Area", null, e -> Navigator.showDeliveryArea(frame));
        item(order, "4.  Place Order", null, e -> Navigator.showPlaceOrder(frame));
        item(order, "4.  Book Order (for later)", null, e -> Navigator.showBookOrder(frame));
        item(order, "5.  Make Payment", null, e -> Navigator.showPayment(frame));

        JMenu staff = menu("Staff", color);
        item(staff, "6.  Deliver Order", null, e -> Navigator.showDeliverOrder(frame));

        JMenu help = menu("Help", color);
        item(help, "How to Order", null, e -> showHowToOrder(frame));
        item(help, "About Online Bakery", null, e -> showAbout());
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(getBackground());
        g.fillRect(0, 0, getWidth(), getHeight());
    }

    private JMenu menu(String text, Color color) {
        JMenu menu = new JMenu(text);
        menu.setFont(Theme.font(Font.BOLD, 13));
        menu.setForeground(color);
        add(menu);
        return menu;
    }

    private void item(JMenu menu, String text, String shortcut, ActionListener action) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(Theme.font(Font.PLAIN, 13));
        if (shortcut != null) {
            item.setAccelerator(KeyStroke.getKeyStroke(shortcut));
        }
        item.addActionListener(action);
        menu.add(item);
    }

    public static void exitProgram() {
        if (UI.confirm(null, "Do you want to exit Online Bakery?")) {
            System.exit(0);
        }
    }

    public static void showHowToOrder(Component parent) {
        UI.info(parent, "How to order:\n\n"
                + "1.  View Categories and Items - look at the bakery items.\n"
                + "2.  Select Items - choose the items and the quantity.\n"
                + "3.  Select Delivery Area - choose your area and enter your address.\n"
                + "4.  Place Order - enter your details and choose the delivery time\n"
                + "     (or Book Order to get the order on a later day).\n"
                + "5.  Make Payment - pay for the order.\n"
                + "6.  Deliver Order - the salesman delivers the order.");
    }

    public static void showHowToManage(Component parent) {
        UI.info(parent, "How to manage the bakery:\n\n"
                + "1.  Categories - add a new category, rename it or delete it.\n"
                + "2.  Items - add a new item, change its details or delete it.\n"
                + "3.  Every change is saved in the database and the customers\n"
                + "     see it at once on their screens.");
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(frame,
                "Online Bakery\nOrdering and delivery system for an Islamabad bakery.\n\n"
                        + "CS 322 Software Construction - Week 11 Lab",
                "About Online Bakery", JOptionPane.INFORMATION_MESSAGE, UI.logoIcon(80));
    }
}
