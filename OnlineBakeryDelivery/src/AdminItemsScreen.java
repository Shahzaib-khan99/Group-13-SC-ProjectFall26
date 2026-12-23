import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;  
import java.io.File;
import java.util.ArrayList;

public class AdminItemsScreen extends BaseScreen {
    private static final long serialVersionUID = 1L;

    private JComboBox<String> categoryBox = UI.combo(categoryNames(false));
    private JTextField nameField = UI.field();
    private JTextField descriptionField = UI.field();
    private JTextField priceField = UI.field();
    private JComboBox<String> availableBox = UI.combo("Available", "Out of Stock");
    private JLabel pictureLabel = new JLabel("No picture", SwingConstants.CENTER);

    private JTextField searchField = UI.field();
    private JComboBox<String> filterBox = UI.combo(categoryNames(true));
    private DefaultTableModel tableModel = UI.tableModel("Item Name", "Category", "Price (Rs.)", "Availability");
    private JTable table = UI.table(tableModel, color);
    private JLabel statusLabel = UI.label(" ", Font.BOLD, 12, color);

    private ArrayList<Item> shownItems = new ArrayList<Item>();
    private File chosenPicture = null;
    private String selectedName = null;
    private JTextField badField = null;
    private boolean loading = false;

    public AdminItemsScreen() {
        super("Manage Items", Theme.GREEN, 0);

        content.add(makeFormCard(), BorderLayout.WEST);
        content.add(makeRightSide(), BorderLayout.CENTER);

        addLeft("ADMIN HOME", Theme.SECONDARY, e -> Navigator.showAdminHome(this));
        addLeft("CLEAR FORM", Theme.SECONDARY, e -> clearForm());
        addRight("DELETE ITEM", Theme.ERROR, e -> deleteItem());
        addRight("UPDATE ITEM", Theme.BLUE, e -> updateItem());
        addRight("ADD ITEM", color, e -> addItem());

        showItems();
        showPicture();
    }

    private static String[] categoryNames(boolean withAll) {
        ArrayList<String> names = new ArrayList<String>();
        if (withAll) {
            names.add("All Categories");
        }
        names.addAll(BakeryData.CATEGORIES);
        return names.toArray(new String[0]);
    }

    private JPanel makeFormCard() {
        JPanel card = UI.card("ITEM DETAILS", color, new BorderLayout(0, 8));
        card.setPreferredSize(new Dimension(360, 100));

        UI.onChange(nameField, () -> UI.markField(nameField, false));
        UI.onChange(descriptionField, () -> UI.markField(descriptionField, false));
        UI.onChange(priceField, () -> UI.markField(priceField, false));
        nameField.setToolTipText("For example: Chocolate Cake");
        descriptionField.setToolTipText("A short description (maximum 120 characters)");
        priceField.setToolTipText("For example: 1500 or 249.50");

        pictureLabel.setFont(Theme.font(Font.PLAIN, 12));
        pictureLabel.setForeground(Theme.HINT);
        pictureLabel.setPreferredSize(new Dimension(84, 84));
        pictureLabel.setBorder(new LineBorder(Theme.LINE, 1, true));

        JButton choose = UI.smallButton("CHOOSE PICTURE", Theme.BLUE);
        choose.addActionListener(e -> choosePicture());
        JButton remove = UI.smallButton("NO PICTURE", Theme.SECONDARY);
        remove.addActionListener(e -> {
            chosenPicture = null;
            showPicture();
        });
        JPanel pictureButtons = UI.panel(new GridLayout(2, 1, 0, 6));
        pictureButtons.add(choose);
        pictureButtons.add(remove);
        JPanel buttonHolder = UI.panel(new GridBagLayout());
        buttonHolder.add(pictureButtons);
        JPanel pictureBox = UI.panel(new BorderLayout(12, 0));
        pictureBox.add(pictureLabel, BorderLayout.WEST);
        pictureBox.add(buttonHolder, BorderLayout.CENTER);

        JPanel form = UI.panel(new GridBagLayout());
        UI.addRow(form, 0, "Category:", categoryBox);
        UI.addRow(form, 1, "Item Name:", nameField);
        UI.addRow(form, 2, "Description:", descriptionField);
        UI.addRow(form, 3, "Price (Rs.):", priceField);
        UI.addRow(form, 4, "Availability:", availableBox);
        UI.addRow(form, 5, "Picture:", pictureBox);

        card.add(form, BorderLayout.NORTH);
        card.add(UI.note("Select an item in the table to change or delete it. "
                + "Customers see every change at once.", 290), BorderLayout.SOUTH);
        return card;
    }

    private JPanel makeRightSide() {
        JPanel right = UI.panel(new BorderLayout(0, 12));
        right.add(makeFilterCard(), BorderLayout.NORTH);
        right.add(makeTableCard(), BorderLayout.CENTER);
        return right;
    }

    private JPanel makeFilterCard() {
        JPanel card = UI.card("SEARCH AND FILTER", color, new BorderLayout());
        JPanel form = UI.panel(new GridBagLayout());

        searchField.setToolTipText("Type a part of an item name");
        UI.onChange(searchField, () -> {
            if (!loading) {
                showItems();
            }
        });
        filterBox.addActionListener(e -> {
            if (!loading) {
                showItems();
            }
        });

        UI.put(form, UI.formLabel("Search Item:"), 0, 0, 1, 0.12);
        UI.put(form, searchField, 1, 0, 1, 0.45);
        UI.put(form, UI.formLabel("Category:"), 2, 0, 1, 0.12);
        UI.put(form, filterBox, 3, 0, 1, 0.31);
        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private JPanel makeTableCard() {
        JPanel card = UI.card("BAKERY ITEMS", color, new BorderLayout(0, 6));
        int[] widths = {170, 110, 90, 100};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !loading) {
                rowSelected();
            }
        });
        card.add(UI.scroll(table), BorderLayout.CENTER);
        card.add(statusLabel, BorderLayout.SOUTH);
        return card;
    }

    private void showItems() {
        loading = true;
        tableModel.setRowCount(0);
        shownItems.clear();

        String search = searchField.getText().trim();
        String error = Checks.search(search);
        if (error != null) {
            loading = false;
            say(error, Theme.ERROR);
            return;
        }
        int filter = filterBox.getSelectedIndex();
        String category = filter > 0 ? BakeryData.CATEGORIES.get(filter - 1) : "";

        for (int i = 0; i < BakeryData.ITEMS.size(); i++) {
            Item item = BakeryData.ITEMS.get(i);
            if (!category.isEmpty() && !item.category.equals(category)) {
                continue;
            }
            if (!item.name.toLowerCase().contains(search.toLowerCase())) {
                continue;
            }
            shownItems.add(item);
            tableModel.addRow(new Object[]{item.name, item.category, item.price, item.availabilityText()});
        }
        loading = false;
        if (shownItems.isEmpty()) {
            say("No item found.", Theme.ERROR);
        } else {
            say("Showing " + shownItems.size() + (shownItems.size() == 1 ? " item" : " items"), color);
        }
    }

    private void rowSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shownItems.size()) {
            return;
        }
        Item item = shownItems.get(row);
        selectedName = item.name;
        categoryBox.setSelectedItem(item.category);
        nameField.setText(item.name);
        descriptionField.setText(item.description);
        priceField.setText(priceText(item.price));
        availableBox.setSelectedIndex(item.available ? 0 : 1);
        chosenPicture = null;
        showPicture();
    }

    private String priceText(double price) {
        if (price == Math.floor(price)) {
            return String.valueOf((long) price);
        }
        return String.valueOf(price);
    }

    private void choosePicture() {
        File file = UI.choosePicture(this);
        if (file != null) {
            chosenPicture = file;
            showPicture();
        }
    }

    private void showPicture() {
        ImageIcon icon = null;
        if (chosenPicture != null) {
            icon = UI.iconOfFile(chosenPicture, 78);
        } else if (selectedName != null) {
            icon = UI.itemIcon(selectedName, 78);
        }
        pictureLabel.setIcon(icon);
        pictureLabel.setText(icon == null ? "No picture" : "");
    }

    private void clearForm() {
        loading = true;
        table.clearSelection();
        loading = false;
        selectedName = null;
        chosenPicture = null;
        nameField.setText("");
        descriptionField.setText("");
        priceField.setText("");
        availableBox.setSelectedIndex(0);
        if (categoryBox.getItemCount() > 0) {
            categoryBox.setSelectedIndex(0);
        }
        UI.markField(nameField, false);
        UI.markField(descriptionField, false);
        UI.markField(priceField, false);
        showPicture();
    }

    private void say(String text, Color textColor) {
        statusLabel.setText(text);
        statusLabel.setForeground(textColor);
    }

    private String checkForm() {
        if (categoryBox.getItemCount() == 0) {
            badField = null;
            return "There is no category yet. Please add a category first.";
        }
        badField = nameField;
        String error = Checks.itemName(nameField.getText().trim());
        if (error == null) {
            badField = descriptionField;
            error = Checks.description(descriptionField.getText().trim());
        }
        if (error == null) {
            badField = priceField;
            error = Checks.price(priceField.getText().trim());
        }
        return error;
    }

    private void fail(String error) {
        if (badField != null) {
            UI.markField(badField, true);
            badField.requestFocusInWindow();
        }
        say(error, Theme.ERROR);
    }

    private void addItem() {
        String error = checkForm();
        String name = nameField.getText().trim();
        if (error == null) {
            error = AdminController.addItem((String) categoryBox.getSelectedItem(), name,
                    descriptionField.getText().trim(), Double.parseDouble(priceField.getText().trim()),
                    availableBox.getSelectedIndex() == 0);
            badField = nameField;
        }
        if (error != null) {
            fail(error);
            return;
        }
        if (chosenPicture != null && !UI.saveItemPicture(chosenPicture, name)) {
            UI.warn(this, "The item was saved, but its picture could not be saved.");
        }
        clearForm();
        showItems();
        say("Item \"" + name + "\" was added.", Theme.SUCCESS);
    }

    private void updateItem() {
        if (selectedName == null) {
            UI.warn(this, "Please select an item from the table first.");
            return;
        }
        String error = checkForm();
        String name = nameField.getText().trim();
        if (error == null) {
            error = AdminController.updateItem(selectedName, (String) categoryBox.getSelectedItem(), name,
                    descriptionField.getText().trim(), Double.parseDouble(priceField.getText().trim()),
                    availableBox.getSelectedIndex() == 0);
            badField = nameField;
        }
        if (error != null) {
            fail(error);
            return;
        }
        if (!name.equals(selectedName)) {
            UI.copyItemPicture(selectedName, name);
        }
        if (chosenPicture != null && !UI.saveItemPicture(chosenPicture, name)) {
            UI.warn(this, "The item was saved, but its picture could not be saved.");
        }
        clearForm();
        showItems();
        say("Item \"" + name + "\" was updated.", Theme.SUCCESS);
    }

    private void deleteItem() {
        if (selectedName == null) {
            UI.warn(this, "Please select an item from the table first.");
            return;
        }
        if (!UI.confirm(this, "Do you want to delete the item \"" + selectedName + "\"?")) {
            return;
        }
        String name = selectedName;
        String error = AdminController.deleteItem(name);
        if (error != null) {
            say(error, Theme.ERROR);
            return;
        }
        clearForm();
        showItems();
        say("Item \"" + name + "\" was deleted.", Theme.SUCCESS);
    }
}
