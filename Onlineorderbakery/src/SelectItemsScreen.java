import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

/**
 * Screen 2 - Select Items.
 * The customer chooses the items and the quantity. The chosen items form the "order list".
 * Previous screen: View Categories.   Next screen: Select Delivery Area.
 */
public class SelectItemsScreen extends BaseScreen {

    private static final long serialVersionUID = 1L;
    private static final int MAX_QUANTITY = 20;     // at most 20 pieces of one item

    private JComboBox<String> categoryBox = UI.combo(categoryNames());
    private DefaultTableModel menuModel = UI.tableModel("Item Name", "Price (Rs.)");
    private JTable menuTable = UI.table(menuModel, color);
    private JSpinner quantitySpinner = UI.spinner();
    private DefaultTableModel orderModel = UI.tableModel("Item Name", "Price (Rs.)", "Qty", "Subtotal (Rs.)");
    private JTable orderTable = UI.table(orderModel, color);
    private JLabel totalLabel = UI.label(" ", Font.BOLD, 15, Theme.TEXT);
    private JLabel statusLabel = UI.label(" ", Font.BOLD, 12, color);

    private ArrayList<Item> menuItems = new ArrayList<Item>();    // the items in the left table

    public SelectItemsScreen() {
        super("Select Items", Theme.GREEN, 2);

        content.add(makeMenuCard(), BorderLayout.WEST);
        content.add(makeOrderCard(), BorderLayout.CENTER);

        addLeft("BACK TO MENU", Theme.SECONDARY, e -> Navigator.showCategories(this));
        addRight("CONTINUE TO DELIVERY AREA", color, e -> continueToDeliveryArea());

        showMenu();
        showOrder();
    }

    private static String[] categoryNames() {
        String[] names = new String[BakeryData.CATEGORIES.length + 1];
        names[0] = "All Categories";
        for (int i = 0; i < BakeryData.CATEGORIES.length; i++) {
            names[i + 1] = BakeryData.CATEGORIES[i];
        }
        return names;
    }

    // ---------------------------------------------------------------------
    //  Building the screen
    // ---------------------------------------------------------------------

    /** Left card: the items that can be ordered. */
    private JPanel makeMenuCard() {
        JPanel card = UI.card("AVAILABLE ITEMS", color, new BorderLayout(0, 8));
        card.setPreferredSize(new Dimension(380, 100));

        categoryBox.addActionListener(e -> showMenu());
        JPanel top = UI.panel(new BorderLayout(8, 0));
        top.add(UI.formLabel("Category:"), BorderLayout.WEST);
        top.add(categoryBox, BorderLayout.CENTER);

        menuTable.getColumnModel().getColumn(0).setPreferredWidth(220);
        menuTable.getColumnModel().getColumn(1).setPreferredWidth(90);

        JButton addButton = UI.button("ADD TO ORDER", color);
        addButton.addActionListener(e -> addToOrder());
        JPanel bottom = UI.panel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bottom.add(UI.formLabel("Quantity:"));
        bottom.add(quantitySpinner);
        bottom.add(addButton);

        card.add(top, BorderLayout.NORTH);
        card.add(UI.scroll(menuTable), BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    /** Right card: the order list of the customer. */
    private JPanel makeOrderCard() {
        JPanel card = UI.card("YOUR ORDER LIST", color, new BorderLayout(0, 8));

        int[] widths = {180, 80, 50, 100};
        for (int i = 0; i < widths.length; i++) {
            orderTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JButton plus = UI.smallButton("+ 1", color);
        plus.addActionListener(e -> changeQuantity(1));
        JButton minus = UI.smallButton("- 1", color);
        minus.addActionListener(e -> changeQuantity(-1));
        JButton remove = UI.smallButton("REMOVE", Theme.ERROR);
        remove.addActionListener(e -> removeSelected());
        JButton clear = UI.smallButton("CLEAR ALL", Theme.SECONDARY);
        clear.addActionListener(e -> clearAll());

        JPanel buttons = UI.panel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.add(plus);
        buttons.add(minus);
        buttons.add(remove);
        buttons.add(clear);

        JPanel south = UI.panel(new BorderLayout(0, 6));
        south.add(buttons, BorderLayout.NORTH);
        south.add(totalLabel, BorderLayout.CENTER);
        south.add(statusLabel, BorderLayout.SOUTH);

        card.add(UI.scroll(orderTable), BorderLayout.CENTER);
        card.add(south, BorderLayout.SOUTH);
        return card;
    }

    // ---------------------------------------------------------------------
    //  Showing the data
    // ---------------------------------------------------------------------

    /** Fills the left table with the available items of the chosen category. */
    private void showMenu() {
        menuModel.setRowCount(0);
        menuItems.clear();
        int index = categoryBox.getSelectedIndex();
        for (int i = 0; i < BakeryData.ITEMS.size(); i++) {
            Item item = BakeryData.ITEMS.get(i);
            boolean sameCategory = index <= 0 || item.category.equals(BakeryData.CATEGORIES[index - 1]);
            if (sameCategory && item.available) {      // out of stock items cannot be selected
                menuItems.add(item);
                menuModel.addRow(new Object[]{item.name, item.price});
            }
        }
        if (menuItems.isEmpty()) {
            say("No item available in this category.", Theme.ERROR);
        } else {
            say(" ", color);
        }
    }

    /** Fills the right table with the order list and shows the total. */
    private void showOrder() {
        int selected = orderTable.getSelectedRow();
        orderModel.setRowCount(0);
        for (int i = 0; i < OrderData.items.size(); i++) {
            OrderItem line = OrderData.items.get(i);
            orderModel.addRow(new Object[]{line.name, line.price, line.quantity, line.total()});
        }
        if (selected >= 0 && selected < orderModel.getRowCount()) {
            orderTable.setRowSelectionInterval(selected, selected);
        }
        totalLabel.setText("Items Total:  " + UI.money(OrderData.itemsTotal()));
        refreshHeader();
    }

    private void say(String text, Color textColor) {
        statusLabel.setText(text);
        statusLabel.setForeground(textColor);
    }

    // ---------------------------------------------------------------------
    //  Buttons
    // ---------------------------------------------------------------------

    private void addToOrder() {
        int row = menuTable.getSelectedRow();
        if (row < 0) {
            UI.warn(this, "Please select an item from the list first.");
            return;
        }
        Item item = menuItems.get(row);
        int quantity = (Integer) quantitySpinner.getValue();

        // check: not more than 20 pieces of one item
        OrderItem old = OrderData.findItem(item.name);
        int newTotal = quantity + (old == null ? 0 : old.quantity);
        if (newTotal > MAX_QUANTITY) {
            UI.warn(this, "You can order at most " + MAX_QUANTITY + " pieces of one item.");
            return;
        }

        OrderData.addItem(item.name, item.price, quantity);
        showOrder();
        say(quantity + " x " + item.name + " added to your order.", Theme.SUCCESS);
    }

    /** Makes the quantity of the selected order line bigger (+1) or smaller (-1). */
    private void changeQuantity(int change) {
        int row = orderTable.getSelectedRow();
        if (row < 0) {
            UI.warn(this, "Please select an item in your order list first.");
            return;
        }
        OrderItem line = OrderData.items.get(row);
        int newQuantity = line.quantity + change;
        if (newQuantity > MAX_QUANTITY) {
            UI.warn(this, "You can order at most " + MAX_QUANTITY + " pieces of one item.");
            return;
        }
        if (newQuantity < 1) {
            UI.warn(this, "The quantity cannot be less than 1.\nUse REMOVE to delete the item.");
            return;
        }
        line.quantity = newQuantity;
        showOrder();
    }

    private void removeSelected() {
        int row = orderTable.getSelectedRow();
        if (row < 0) {
            UI.warn(this, "Please select an item in your order list first.");
            return;
        }
        String name = OrderData.items.get(row).name;
        OrderData.items.remove(row);
        showOrder();
        say(name + " removed from your order.", color);
    }

    private void clearAll() {
        if (!OrderData.hasItems()) {
            UI.warn(this, "Your order list is already empty.");
            return;
        }
        if (UI.confirm(this, "Do you want to remove all items from your order?")) {
            OrderData.items.clear();
            showOrder();
            say("Your order list is empty.", color);
        }
    }

    private void continueToDeliveryArea() {
        if (!OrderData.hasItems()) {
            UI.warn(this, "Your order list is empty.\nPlease add at least one item.");
            return;
        }
        Navigator.showDeliveryArea(this);
    }
}
