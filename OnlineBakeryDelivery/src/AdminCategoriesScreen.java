import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;

public class AdminCategoriesScreen extends BaseScreen {
    private static final long serialVersionUID = 1L;

    private JTextField nameField = UI.field();
    private JLabel pictureLabel = new JLabel("No picture", SwingConstants.CENTER);
    private DefaultTableModel tableModel = UI.tableModel("Category Name", "Items");
    private JTable table = UI.table(tableModel, color);
    private JLabel statusLabel = UI.label(" ", Font.BOLD, 12, color);

    private File chosenPicture = null;
    private String selectedName = null;
    private boolean loading = false;

    public AdminCategoriesScreen() {
        super("Manage Categories", Theme.ORANGE, 0);

        content.add(makeFormCard(), BorderLayout.WEST);
        content.add(makeTableCard(), BorderLayout.CENTER);

        addLeft("ADMIN HOME", Theme.SECONDARY, e -> Navigator.showAdminHome(this));
        addLeft("CLEAR FORM", Theme.SECONDARY, e -> clearForm());
        addRight("DELETE CATEGORY", Theme.ERROR, e -> deleteCategory());
        addRight("UPDATE CATEGORY", Theme.BLUE, e -> updateCategory());
        addRight("ADD CATEGORY", color, e -> addCategory());

        showCategories();
        showPicture();
    }

    private JPanel makeFormCard() {
        JPanel card = UI.card("CATEGORY DETAILS", color, new BorderLayout(0, 10));
        card.setPreferredSize(new Dimension(330, 100));

        UI.onChange(nameField, () -> UI.markField(nameField, false));
        nameField.setToolTipText("For example: Cakes");

        pictureLabel.setFont(Theme.font(Font.PLAIN, 12));
        pictureLabel.setForeground(Theme.HINT);
        pictureLabel.setPreferredSize(new Dimension(110, 110));
        pictureLabel.setBorder(new LineBorder(Theme.LINE, 1, true));

        JButton choose = UI.smallButton("CHOOSE PICTURE", Theme.BLUE);
        choose.addActionListener(e -> choosePicture());
        JButton remove = UI.smallButton("NO PICTURE", Theme.SECONDARY);
        remove.addActionListener(e -> {
            chosenPicture = null;
            showPicture();
        });

        JPanel pictureButtons = UI.panel(new GridLayout(2, 1, 0, 8));
        pictureButtons.add(choose);
        pictureButtons.add(remove);
        JPanel pictureBox = UI.panel(new BorderLayout(12, 0));
        pictureBox.add(pictureLabel, BorderLayout.WEST);
        JPanel buttonHolder = UI.panel(new GridBagLayout());
        buttonHolder.add(pictureButtons);
        pictureBox.add(buttonHolder, BorderLayout.CENTER);

        JPanel form = UI.panel(new GridBagLayout());
        UI.put(form, UI.formLabel("Category Name:"), 0, 0, 1, 1);
        UI.put(form, nameField, 0, 1, 1, 1);
        UI.put(form, UI.formLabel("Category Picture (optional):"), 0, 2, 1, 1);
        UI.put(form, pictureBox, 0, 3, 1, 1);

        card.add(form, BorderLayout.NORTH);
        card.add(UI.note("Select a category in the table to rename or delete it. "
                + "When a category is deleted, all its items are deleted too.", 250), BorderLayout.SOUTH);
        return card;
    }

    private JPanel makeTableCard() {
        JPanel card = UI.card("ALL CATEGORIES", color, new BorderLayout(0, 6));
        table.getColumnModel().getColumn(0).setPreferredWidth(260);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !loading) {
                rowSelected();
            }
        });
        card.add(UI.scroll(table), BorderLayout.CENTER);
        card.add(statusLabel, BorderLayout.SOUTH);
        return card;
    }

    private void showCategories() {
        loading = true;
        tableModel.setRowCount(0);
        for (int i = 0; i < BakeryData.CATEGORIES.size(); i++) {
            String name = BakeryData.CATEGORIES.get(i);
            tableModel.addRow(new Object[]{name, BakeryData.countItems(name)});
        }
        loading = false;
    }

    private void rowSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        selectedName = tableModel.getValueAt(row, 0).toString();
        nameField.setText(selectedName);
        chosenPicture = null;
        showPicture();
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
            icon = UI.iconOfFile(chosenPicture, 104);
        } else if (selectedName != null) {
            icon = UI.categoryIcon(selectedName, 104);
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
        UI.markField(nameField, false);
        showPicture();
    }

    private void say(String text, Color textColor) {
        statusLabel.setText(text);
        statusLabel.setForeground(textColor);
    }

    private void fail(String error) {
        UI.markField(nameField, true);
        nameField.requestFocusInWindow();
        say(error, Theme.ERROR);
    }

    private void addCategory() {
        String name = nameField.getText().trim();
        String error = Checks.categoryName(name);
        if (error == null) {
            error = AdminController.addCategory(name);
        }
        if (error != null) {
            fail(error);
            return;
        }
        if (chosenPicture != null && !UI.saveCategoryPicture(chosenPicture, name)) {
            UI.warn(this, "The category was saved, but its picture could not be saved.");
        }
        clearForm();
        showCategories();
        say("Category \"" + name + "\" was added.", Theme.SUCCESS);
    }

    private void updateCategory() {
        if (selectedName == null) {
            UI.warn(this, "Please select a category from the table first.");
            return;
        }
        String name = nameField.getText().trim();
        String error = Checks.categoryName(name);
        if (error == null) {
            error = AdminController.renameCategory(selectedName, name);
        }
        if (error != null) {
            fail(error);
            return;
        }
        if (!name.equals(selectedName)) {
            UI.copyCategoryPicture(selectedName, name);
        }
        if (chosenPicture != null && !UI.saveCategoryPicture(chosenPicture, name)) {
            UI.warn(this, "The category was saved, but its picture could not be saved.");
        }
        clearForm();
        showCategories();
        say("Category \"" + name + "\" was updated.", Theme.SUCCESS);
    }

    private void deleteCategory() {
        if (selectedName == null) {
            UI.warn(this, "Please select a category from the table first.");
            return;
        }
        int count = AdminController.countItemsOf(selectedName);
        String text = "Do you want to delete the category \"" + selectedName + "\"?";
        if (count > 0) {
            text = text + "\nIts " + count + (count == 1 ? " item" : " items") + " will be deleted too.";
        }
        if (!UI.confirm(this, text)) {
            return;
        }
        String name = selectedName;
        String error = AdminController.deleteCategory(name);
        if (error != null) {
            say(error, Theme.ERROR);
            return;
        }
        clearForm();
        showCategories();
        say("Category \"" + name + "\" was deleted.", Theme.SUCCESS);
    }
}
