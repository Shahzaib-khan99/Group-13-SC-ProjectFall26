import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

/**
 * Screen 1 - View Categories and Items.
 * The customer looks at the bakery categories and items. He can search and filter.
 * Next screen: Select Items.
 */
public class ViewCategoriesItemsScreen extends BaseScreen {

    private static final long serialVersionUID = 1L;

    private DefaultListModel<String> categoryModel = new DefaultListModel<String>();
    private JList<String> categoryList = new JList<String>(categoryModel);
    private JTextField searchField = UI.field();
    private JComboBox<String> availabilityBox = UI.combo("All Items", "Available Only", "Out of Stock Only");
    private JComboBox<String> priceBox = UI.combo("All Prices", "Under Rs. 300", "Rs. 300 - 500", "Above Rs. 500");
    private DefaultTableModel tableModel = UI.tableModel("Item Name", "Description", "Price (Rs.)", "Availability");
    private JTable table = UI.table(tableModel, color);
    private JLabel statusLabel = UI.label(" ", Font.BOLD, 12, color);

    // the small preview of the selected item (picture + name + price)
    private JLabel previewPicture = new JLabel();
    private JLabel previewName = UI.label(" ", Font.BOLD, 13, Theme.TEXT);
    private JLabel previewPrice = UI.label(" ", Font.BOLD, 13, color);
    private JLabel previewState = UI.label(" ", Font.BOLD, 12, Theme.HINT);

    private ArrayList<Item> shownItems = new ArrayList<Item>();   // the items in the table (same order as the rows)
    private boolean loading = false;                              // true while the program changes the filters itself

    public ViewCategoriesItemsScreen() {
        super("View Categories and Items", Theme.ORANGE, 1);

        content.add(makeCategoryCard(), BorderLayout.WEST);
        content.add(makeRightSide(), BorderLayout.CENTER);

        // footer buttons
        addLeft("HOME", Theme.SECONDARY, e -> Navigator.showHome(this));
        addLeft("RESET FILTERS", Theme.SECONDARY, e -> resetFilters());
        addRight("VIEW DETAILS", Theme.BLUE, e -> showDetails());
        addRight("SELECT ITEMS", color, e -> selectItems());

        fillCategories();
        showItems();
    }

    // ---------------------------------------------------------------------
    //  Building the screen
    // ---------------------------------------------------------------------

    /** Left card: list of categories. */
    private JPanel makeCategoryCard() {
        JPanel card = UI.card("BAKERY CATEGORIES", color, new BorderLayout(0, 8));
        card.setPreferredSize(new Dimension(230, 100));

        categoryList.setFixedCellHeight(36);
        categoryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        categoryList.setCellRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, false);
                setFont(Theme.font(Font.PLAIN, 13));
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setIconTextGap(10);
                if (index == 0) {
                    setIcon(UI.logoIcon(30));                                   // "All Categories"
                } else {
                    setIcon(UI.categoryIcon(BakeryData.CATEGORIES[index - 1], 30));
                }
                setBackground(selected ? color : Color.WHITE);
                if (selected) {
                    setForeground(Color.WHITE);
                } else if (value.toString().endsWith("(0)")) {
                    setForeground(Theme.HINT);
                } else {
                    setForeground(Theme.TEXT);
                }
                return this;
            }
        });
        categoryList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !loading) {
                showItems();
            }
        });

        card.add(UI.scroll(categoryList), BorderLayout.CENTER);
        card.add(UI.note("Select a category to see its items.", 190), BorderLayout.SOUTH);
        return card;
    }

    /** Right side: search card on top, items table below. */
    private JPanel makeRightSide() {
        JPanel right = UI.panel(new BorderLayout(0, 12));
        right.add(makeFilterCard(), BorderLayout.NORTH);
        right.add(makeItemsCard(), BorderLayout.CENTER);
        return right;
    }

    private JPanel makeFilterCard() {
        JPanel card = UI.card("SEARCH AND FILTER", color, new BorderLayout(14, 0));
        JPanel form = UI.panel(new GridBagLayout());

        searchField.setToolTipText("Type a part of an item name, for example: cake");
        UI.onChange(searchField, () -> {
            if (!loading) {
                showItems();
            }
        });
        availabilityBox.addActionListener(e -> {
            if (!loading) {
                showItems();
            }
        });
        priceBox.addActionListener(e -> {
            if (!loading) {
                showItems();
            }
        });

        UI.put(form, UI.formLabel("Search Item:"), 0, 0, 1, 0.12);
        UI.put(form, searchField, 1, 0, 3, 0.88);
        UI.put(form, UI.formLabel("Availability:"), 0, 1, 1, 0.12);
        UI.put(form, availabilityBox, 1, 1, 1, 0.38);
        UI.put(form, UI.formLabel("Price Range:"), 2, 1, 1, 0.12);
        UI.put(form, priceBox, 3, 1, 1, 0.38);

        card.add(form, BorderLayout.CENTER);
        card.add(makePreview(), BorderLayout.EAST);
        return card;
    }

    /** Small box on the right of the filter card: picture, name and price of the selected item. */
    private JPanel makePreview() {
        JPanel box = UI.panel(new BorderLayout(10, 0), Color.WHITE);
        box.setPreferredSize(new Dimension(285, 96));
        box.setBorder(BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder(Theme.LINE, 1, true), new EmptyBorder(4, 8, 4, 8)));

        previewPicture.setPreferredSize(new Dimension(84, 84));
        box.add(previewPicture, BorderLayout.WEST);

        JPanel texts = UI.panel(new GridLayout(3, 1, 0, 0));
        texts.add(previewName);
        texts.add(previewPrice);
        texts.add(previewState);
        box.add(texts, BorderLayout.CENTER);

        updatePreview();
        return box;
    }

    /** Shows the picture of the selected item (or a hint when no item is selected). */
    private void updatePreview() {
        Item item = selectedItem();
        if (item == null) {
            previewPicture.setIcon(UI.logoIcon(76));
            previewName.setText("Select an item");
            previewPrice.setText("to see its picture");
            previewPrice.setForeground(Theme.HINT);
            previewState.setText(" ");
            return;
        }
        previewPicture.setIcon(UI.itemIcon(item.name, 84));
        previewName.setText(item.name);
        previewPrice.setText(UI.money(item.price));
        previewPrice.setForeground(color);
        previewState.setText(item.availabilityText());
        previewState.setForeground(item.available ? Theme.SUCCESS : Theme.ERROR);
    }

    private JPanel makeItemsCard() {
        JPanel card = UI.card("BAKERY ITEMS", color, new BorderLayout(0, 6));

        int[] widths = {150, 250, 90, 100};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updatePreview();
            }
        });
        // double click on an item shows its details
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showDetails();
                }
            }
        });

        card.add(UI.scroll(table), BorderLayout.CENTER);
        card.add(statusLabel, BorderLayout.SOUTH);
        return card;
    }

    // ---------------------------------------------------------------------
    //  Showing the data
    // ---------------------------------------------------------------------

    /** Fills the category list: "All Categories (32)", "Cakes (4)" ... */
    private void fillCategories() {
        loading = true;
        categoryModel.clear();
        categoryModel.addElement("All Categories (" + BakeryData.countItems(null) + ")");
        for (int i = 0; i < BakeryData.CATEGORIES.length; i++) {
            String name = BakeryData.CATEGORIES[i];
            categoryModel.addElement(name + " (" + BakeryData.countItems(name) + ")");
        }
        categoryList.setSelectedIndex(0);
        loading = false;
    }

    /** Fills the table with the items that match the category, search and filters. */
    private void showItems() {
        tableModel.setRowCount(0);
        shownItems.clear();

        String search = searchField.getText().trim();
        String error = Checks.search(search);
        if (error != null) {
            say(error, Theme.ERROR);
            return;
        }

        // selected category (index 0 = all categories)
        int categoryIndex = categoryList.getSelectedIndex();
        String category = "";
        String categoryName = "all categories";
        if (categoryIndex > 0) {
            category = BakeryData.CATEGORIES[categoryIndex - 1];
            categoryName = category;
        }

        int available = 0;
        for (int i = 0; i < BakeryData.ITEMS.size(); i++) {
            Item item = BakeryData.ITEMS.get(i);
            if (!category.isEmpty() && !item.category.equals(category)) {
                continue;
            }
            if (!item.name.toLowerCase().contains(search.toLowerCase())) {
                continue;
            }
            if (availabilityBox.getSelectedIndex() == 1 && !item.available) {
                continue;
            }
            if (availabilityBox.getSelectedIndex() == 2 && item.available) {
                continue;
            }
            if (!priceIsInRange(item.price)) {
                continue;
            }
            shownItems.add(item);
            tableModel.addRow(new Object[]{item.name, item.description, item.price, item.availabilityText()});
            if (item.available) {
                available++;
            }
        }

        if (shownItems.isEmpty()) {
            say("No item available.", Theme.ERROR);
        } else {
            int shown = shownItems.size();
            say("Showing " + shown + (shown == 1 ? " item" : " items") + " in " + categoryName
                    + "   |   " + available + " available, " + (shown - available) + " out of stock", color);
        }
    }

    private boolean priceIsInRange(double price) {
        int choice = priceBox.getSelectedIndex();
        if (choice == 1) {
            return price < 300;
        } else if (choice == 2) {
            return price >= 300 && price <= 500;
        } else if (choice == 3) {
            return price > 500;
        }
        return true;   // all prices
    }

    private void say(String text, Color textColor) {
        statusLabel.setText(text);
        statusLabel.setForeground(textColor);
    }

    // ---------------------------------------------------------------------
    //  Buttons
    // ---------------------------------------------------------------------

    private void resetFilters() {
        loading = true;
        searchField.setText("");
        availabilityBox.setSelectedIndex(0);
        priceBox.setSelectedIndex(0);
        categoryList.setSelectedIndex(0);
        loading = false;
        showItems();
    }

    /** The item that is selected in the table (or null). */
    private Item selectedItem() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shownItems.size()) {
            return null;
        }
        return shownItems.get(row);
    }

    private void showDetails() {
        Item item = selectedItem();
        if (item == null) {
            UI.warn(this, "Please select an item from the table first.");
            return;
        }
        String text = "Item Name: " + item.name
                + "\nCategory: " + item.category
                + "\nDescription: " + item.description
                + "\nPrice: " + UI.money(item.price)
                + "\nAvailability: " + item.availabilityText();
        if (!item.available) {
            text = text + "\n\nThis item is currently out of stock.";
        }
        UI.infoWithPicture(this, text, UI.itemIcon(item.name, 96));
    }

    /** Goes to the Select Items screen. A selected item is added to the order (1 piece). */
    private void selectItems() {
        Item item = selectedItem();
        if (item != null) {
            if (!item.available) {
                UI.warn(this, item.name + " is out of stock.\nPlease choose an available item.");
                return;
            }
            OrderData.addItem(item.name, item.price, 1);
        }
        Navigator.showSelectItems(this);
    }
}
