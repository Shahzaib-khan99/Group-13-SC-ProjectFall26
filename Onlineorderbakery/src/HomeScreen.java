import javax.swing.*;
import java.awt.*;

/**
 * HomeScreen: the main page of the website.
 * It shows the official logo and a big button for every screen.
 */
public class HomeScreen extends BaseScreen {

    private static final long serialVersionUID = 1L;

    public HomeScreen() {
        super("Main Page", Theme.RASPBERRY, 0);

        content.add(makeWelcomeCard(), BorderLayout.WEST);
        content.add(makeTiles(), BorderLayout.CENTER);

        addLeft("HOW TO ORDER", Theme.SECONDARY, e -> AppMenuBar.showHowToOrder(this));
        addLeft("LOG OUT", Theme.PURPLE, e -> Navigator.logout(this));
        addRight("EXIT", Theme.ERROR, e -> AppMenuBar.exitProgram());
    }

    /** Left side: the big official logo, a welcome text and the START button. */
    private JPanel makeWelcomeCard() {
        JPanel card = UI.card("", Theme.RASPBERRY, new BorderLayout());
        card.setPreferredSize(new Dimension(340, 100));

        JPanel column = UI.panel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;

        // the official logo (it already has the name and the slogan inside)
        c.gridy = 0;
        c.insets = new Insets(0, 0, 6, 0);
        column.add(new JLabel(UI.officialLogoIcon(250)), c);

        c.gridy = 1;
        c.insets = new Insets(0, 0, 2, 0);
        column.add(centered("Welcome, " + Session.fullName + "!", Font.BOLD, 17, Theme.TEXT), c);

        c.gridy = 2;
        c.insets = new Insets(0, 0, 0, 0);
        column.add(centered("Delivery in Islamabad", Font.PLAIN, 12, Theme.HINT), c);
        c.gridy = 3;
        c.insets = new Insets(0, 0, 14, 0);
        column.add(centered(Schedule.openingText(), Font.PLAIN, 12, Theme.HINT), c);

        JButton start = UI.button("START ORDERING", Theme.RASPBERRY);
        start.setPreferredSize(new Dimension(230, 46));
        start.setFont(Theme.font(Font.BOLD, 14));
        start.addActionListener(e -> Navigator.startNewOrder(this));
        c.gridy = 4;
        c.insets = new Insets(0, 0, 0, 0);
        column.add(start, c);

        card.add(column, BorderLayout.CENTER);
        return card;
    }

    private JLabel centered(String text, int style, int size, Color textColor) {
        JLabel label = UI.label(text, style, size, textColor);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    /** Right side: one big coloured tile for every screen. */
    private JPanel makeTiles() {
        JPanel grid = UI.panel(new GridLayout(4, 2, 12, 12));

        grid.add(tile("1", "View Categories", "Look at all bakery items", Theme.ORANGE,
                e -> Navigator.showCategories(this)));
        grid.add(tile("2", "Select Items", "Choose items and quantity", Theme.GREEN,
                e -> Navigator.showSelectItems(this)));
        grid.add(tile("3", "Delivery Area", "Choose area and address", Theme.BLUE,
                e -> Navigator.showDeliveryArea(this)));
        grid.add(tile("4", "Place Order", "Confirm order, choose time", Theme.RASPBERRY,
                e -> Navigator.showPlaceOrder(this)));
        grid.add(tile("4B", "Book Order", "Order for a later day", Theme.PURPLE,
                e -> Navigator.showBookOrder(this)));
        grid.add(tile("5", "Make Payment", "Pay for your order", Theme.TEAL,
                e -> Navigator.showPayment(this)));
        grid.add(tile("6", "Deliver Order", "Staff: deliver the order", Theme.CHOCOLATE,
                e -> Navigator.showDeliverOrder(this)));
        grid.add(tile("+", "New Order", "Start a fresh order", Theme.INDIGO,
                e -> Navigator.startNewOrder(this)));
        return grid;
    }

    private JButton tile(String number, String title, String text, Color tileColor, java.awt.event.ActionListener action) {
        TileButton tile = new TileButton(number, title, text, tileColor);
        tile.addActionListener(action);
        return tile;
    }
}
