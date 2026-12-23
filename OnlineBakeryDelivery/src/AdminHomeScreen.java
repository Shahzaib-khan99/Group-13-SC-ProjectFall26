import javax.swing.*;
import java.awt.*;

public class AdminHomeScreen extends BaseScreen {
    private static final long serialVersionUID = 1L; 

    public AdminHomeScreen() {
        super("Admin Panel", Theme.INDIGO, 0);

        content.add(makeWelcomeCard(), BorderLayout.WEST);
        content.add(makeRightSide(), BorderLayout.CENTER);

        addLeft("HOW TO MANAGE", Theme.SECONDARY, e -> AppMenuBar.showHowToManage(this));
        addLeft("LOG OUT", Theme.PURPLE, e -> Navigator.logout(this));
        addRight("EXIT", Theme.ERROR, e -> AppMenuBar.exitProgram());
    }

    private JPanel makeWelcomeCard() {
        JPanel card = UI.card("", Theme.INDIGO, new BorderLayout());
        card.setPreferredSize(new Dimension(340, 100));

        JPanel column = UI.panel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;

        c.gridy = 0;
        c.insets = new Insets(0, 0, 6, 0);
        column.add(new JLabel(UI.officialLogoIcon(250)), c);

        c.gridy = 1;
        c.insets = new Insets(0, 0, 2, 0);
        column.add(centered("Welcome, " + Session.fullName + "!", Font.BOLD, 17, Theme.TEXT), c);

        c.gridy = 2;
        c.insets = new Insets(0, 0, 14, 0);
        column.add(centered("Administrator", Font.PLAIN, 12, Theme.HINT), c);

        JButton items = UI.button("MANAGE ITEMS", Theme.INDIGO);
        items.setPreferredSize(new Dimension(230, 46));
        items.setFont(Theme.font(Font.BOLD, 14));
        items.addActionListener(e -> Navigator.showAdminItems(this));
        c.gridy = 3;
        c.insets = new Insets(0, 0, 0, 0);
        column.add(items, c);

        card.add(column, BorderLayout.CENTER);
        return card;
    }

    private JLabel centered(String text, int style, int size, Color textColor) {
        JLabel label = UI.label(text, style, size, textColor);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    private JPanel makeRightSide() {
        JPanel right = UI.panel(new GridLayout(2, 1, 12, 12));

        JPanel tiles = UI.panel(new GridLayout(1, 2, 12, 12));
        tiles.add(tile("1", "Manage Categories", "Add, rename or delete categories", Theme.ORANGE,
                e -> Navigator.showAdminCategories(this)));
        tiles.add(tile("2", "Manage Items", "Add, change or delete items", Theme.GREEN,
                e -> Navigator.showAdminItems(this)));
        right.add(tiles);

        right.add(makeStatsCard());
        return right;
    }

    private JPanel makeStatsCard() {
        int available = 0;
        for (int i = 0; i < BakeryData.ITEMS.size(); i++) {
            if (BakeryData.ITEMS.get(i).available) {
                available++;
            }
        }
        int total = BakeryData.ITEMS.size();

        JPanel card = UI.card("BAKERY AT A GLANCE", Theme.INDIGO, new BorderLayout());
        JPanel grid = UI.panel(new GridLayout(2, 3, 12, 12));
        grid.add(stat(String.valueOf(BakeryData.CATEGORIES.size()), "Categories", Theme.ORANGE));
        grid.add(stat(String.valueOf(total), "Items", Theme.GREEN));
        grid.add(stat(String.valueOf(available), "Available items", Theme.SUCCESS));
        grid.add(stat(String.valueOf(total - available), "Out of stock", Theme.ERROR));
        grid.add(stat(String.valueOf(AdminController.countCustomers()), "Customers", Theme.BLUE));
        grid.add(stat(String.valueOf(AdminController.countOrders()), "Orders", Theme.CHOCOLATE));
        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JPanel stat(String number, String text, Color statColor) {
        JPanel box = UI.panel(new GridLayout(2, 1, 0, 0), UI.tint(statColor));
        box.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        JLabel value = UI.label(number, Font.BOLD, 26, statColor);
        JLabel caption = UI.label(text, Font.BOLD, 12, Theme.TEXT);
        box.add(value);
        box.add(caption);
        return box;
    }

    private JButton tile(String number, String title, String text, Color tileColor, java.awt.event.ActionListener action) {
        TileButton tile = new TileButton(number, title, text, tileColor);
        tile.addActionListener(action);
        return tile;
    }
}
