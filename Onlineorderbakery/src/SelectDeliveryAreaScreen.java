import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

/**
 * Screen 3 - Select Delivery Area.
 * The customer chooses the delivery area from the list and enters house number and street.
 * The screen checks the area and the address, and shows the delivery charges.
 * Previous screen: Select Items.   Next screen: Place Order.
 */
public class SelectDeliveryAreaScreen extends BaseScreen {

    private static final long serialVersionUID = 1L;

    private JComboBox<String> zoneBox;
    private JTextField searchField = UI.field();
    private JTextField houseField = UI.field();
    private JTextField streetField = UI.field();
    private DefaultTableModel areaModel = UI.tableModel("Area Name", "Zone");
    private JTable areaTable = UI.table(areaModel, color);
    private JLabel listStatus = UI.label(" ", Font.BOLD, 12, color);
    private JLabel selectedLabel = UI.label("None selected", Font.BOLD, 13, Theme.HINT);
    private JLabel messageLabel = UI.label(" ", Font.BOLD, 12, color);

    // delivery information (right bottom card)
    private JLabel orderValue = UI.valueLabel("-");
    private JLabel areaValue = UI.valueLabel("-");
    private JLabel statusValue = UI.valueLabel("-");
    private JLabel chargesValue = UI.valueLabel("-");
    private JLabel totalValue = UI.valueLabel("-");

    private ArrayList<Area> shownAreas = new ArrayList<Area>();   // the areas in the table (same order as the rows)
    private boolean loading = false;     // true while the program changes the fields itself
    private boolean saved = false;       // true after SUBMIT DETAILS was successful

    public SelectDeliveryAreaScreen() {
        super("Select Delivery Area", Theme.BLUE, 3);

        content.add(makeAreasCard(), BorderLayout.WEST);
        JPanel right = UI.panel(new BorderLayout(0, 12));
        right.add(makeAddressCard(), BorderLayout.NORTH);
        right.add(makeResultCard(), BorderLayout.CENTER);
        content.add(right, BorderLayout.CENTER);

        addLeft("BACK TO ITEMS", Theme.SECONDARY, e -> Navigator.showSelectItems(this));
        addLeft("CANCEL", Theme.ERROR, e -> cancel());
        addRight("CONTINUE TO PLACE ORDER", color, e -> continueOrder());

        showAreas();
        restoreSavedArea();
    }

    // ---------------------------------------------------------------------
    //  Building the screen
    // ---------------------------------------------------------------------

    /** Left card: zone filter, search box and the list of areas. */
    private JPanel makeAreasCard() {
        JPanel card = UI.card("DELIVERY AREAS", color, new BorderLayout(0, 8));
        card.setPreferredSize(new Dimension(360, 100));

        ArrayList<String> zones = BakeryData.zones();
        String[] zoneNames = new String[zones.size() + 1];
        zoneNames[0] = "All Zones";
        for (int i = 0; i < zones.size(); i++) {
            zoneNames[i + 1] = zones.get(i);
        }
        zoneBox = UI.combo(zoneNames);
        zoneBox.addActionListener(e -> {
            if (!loading) {
                showAreas();
            }
        });

        searchField.setToolTipText("Type a part of an area name, for example: F-7 or bahria");
        UI.onChange(searchField, () -> {
            if (!loading) {
                showAreas();
            }
        });

        JPanel filters = UI.panel(new GridBagLayout());
        UI.addRow(filters, 0, "Zone:", zoneBox);
        UI.addRow(filters, 1, "Search Area:", searchField);

        areaTable.getColumnModel().getColumn(0).setPreferredWidth(140);
        areaTable.getColumnModel().getColumn(1).setPreferredWidth(170);
        areaTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !loading) {
                selectionChanged();
            }
        });

        card.add(filters, BorderLayout.NORTH);
        card.add(UI.scroll(areaTable), BorderLayout.CENTER);
        card.add(listStatus, BorderLayout.SOUTH);
        return card;
    }

    /** Right top card: house number and street. */
    private JPanel makeAddressCard() {
        JPanel card = UI.card("ADDRESS DETAILS", color, new GridBagLayout());

        houseField.setToolTipText("For example: 12 or 12-B");
        streetField.setToolTipText("For example: Street 5");
        UI.onChange(houseField, () -> inputChanged());
        UI.onChange(streetField, () -> inputChanged());

        JButton submit = UI.button("SUBMIT DETAILS", color);
        submit.addActionListener(e -> submit());
        JButton clear = UI.button("CLEAR", Theme.SECONDARY);
        clear.addActionListener(e -> clearAll());
        JPanel buttons = UI.panel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(submit);
        buttons.add(clear);

        UI.addRow(card, 0, "Selected Area:", selectedLabel);
        UI.addRow(card, 1, "House Number:", houseField);
        UI.addRow(card, 2, "Street:", streetField);
        UI.put(card, messageLabel, 0, 3, 2, 1.0);
        UI.put(card, buttons, 0, 4, 2, 1.0);
        return card;
    }

    /** Right bottom card: area status and delivery charges. */
    private JPanel makeResultCard() {
        JPanel card = UI.card("DELIVERY INFORMATION", color, new BorderLayout(0, 8));
        JPanel grid = UI.panel(new GridBagLayout());

        orderValue.setText(UI.money(OrderData.itemsTotal()));
        UI.addRow(grid, 0, "Items Total:", orderValue);
        UI.addRow(grid, 1, "Area Name:", areaValue);
        UI.addRow(grid, 2, "Area Status:", statusValue);
        UI.addRow(grid, 3, "Delivery Charges:", chargesValue);
        UI.addRow(grid, 4, "Total With Delivery:", totalValue);

        card.add(grid, BorderLayout.NORTH);
        card.add(UI.note("The area status and the delivery charges are shown after you click SUBMIT DETAILS.", 380),
                BorderLayout.SOUTH);
        return card;
    }

    // ---------------------------------------------------------------------
    //  Showing the data
    // ---------------------------------------------------------------------

    /** Fills the table with the areas that match the zone and the search text. */
    private void showAreas() {
        String search = searchField.getText().trim();
        String zone = (String) zoneBox.getSelectedItem();
        String error = Checks.search(search);

        loading = true;
        areaModel.setRowCount(0);
        shownAreas.clear();
        if (error == null) {
            for (int i = 0; i < BakeryData.AREAS.size(); i++) {
                Area area = BakeryData.AREAS.get(i);
                boolean sameZone = zone.equals("All Zones") || area.zone.equals(zone);
                boolean sameText = area.name.toLowerCase().contains(search.toLowerCase());
                if (sameZone && sameText) {
                    shownAreas.add(area);
                    areaModel.addRow(new Object[]{area.name, area.zone});
                }
            }
        }
        loading = false;

        if (error != null) {
            listStatus.setText("Invalid search. Use letters, numbers or spaces only.");
            listStatus.setForeground(Theme.ERROR);
        } else if (shownAreas.isEmpty()) {
            listStatus.setText("No area found.");
            listStatus.setForeground(Theme.ERROR);
        } else {
            listStatus.setText("Showing " + shownAreas.size() + " of " + BakeryData.AREAS.size() + " areas");
            listStatus.setForeground(color);
        }
        selectionChanged();
    }

    /** When the customer comes back to this screen, the saved area and address are shown again. */
    private void restoreSavedArea() {
        if (!OrderData.hasArea()) {
            return;
        }
        loading = true;
        houseField.setText(OrderData.house);
        streetField.setText(OrderData.street);
        for (int i = 0; i < shownAreas.size(); i++) {
            if (shownAreas.get(i).name.equals(OrderData.area)) {
                areaTable.setRowSelectionInterval(i, i);
                areaTable.scrollRectToVisible(areaTable.getCellRect(i, 0, true));
                selectedLabel.setText(OrderData.area);
                selectedLabel.setForeground(color);
                showResult(shownAreas.get(i), true);
            }
        }
        loading = false;
        saved = true;
        say("Delivery area is saved with your order.", Theme.SUCCESS);
    }

    /** The area that is selected in the table (or null). */
    private Area selectedArea() {
        int row = areaTable.getSelectedRow();
        if (row < 0 || row >= shownAreas.size()) {
            return null;
        }
        return shownAreas.get(row);
    }

    private void selectionChanged() {
        Area area = selectedArea();
        if (area == null) {
            selectedLabel.setText("None selected");
            selectedLabel.setForeground(Theme.HINT);
        } else {
            selectedLabel.setText(area.name);
            selectedLabel.setForeground(color);
        }
        inputChanged();
    }

    /** Any change in the area or address means the saved details are not valid any more. */
    private void inputChanged() {
        if (loading) {
            return;
        }
        UI.markField(houseField, false);
        UI.markField(streetField, false);
        clearResult();
        saved = false;
        say(" ", color);
    }

    private void showResult(Area area, boolean valid) {
        areaValue.setText(area.name);
        statusValue.setText(valid ? "Valid" : "Not Valid");
        statusValue.setForeground(valid ? Theme.SUCCESS : Theme.ERROR);
        chargesValue.setText(valid ? UI.money(area.charges) : "-");
        totalValue.setText(valid ? UI.money(OrderData.itemsTotal() + area.charges) : "-");
    }

    private void clearResult() {
        JLabel[] labels = {areaValue, statusValue, chargesValue, totalValue};
        for (int i = 0; i < labels.length; i++) {
            labels[i].setText("-");
            labels[i].setForeground(Theme.TEXT);
        }
    }

    private void say(String text, Color textColor) {
        messageLabel.setText("<html><body style='width:330px'>" + text + "</body></html>");
        messageLabel.setForeground(textColor);
    }

    // ---------------------------------------------------------------------
    //  Buttons
    // ---------------------------------------------------------------------

    /** SUBMIT DETAILS: checks the area and the address, then saves them in the order. */
    private void submit() {
        Area area = selectedArea();
        if (area == null) {
            UI.warn(this, "Please select a delivery area from the list first.");
            return;
        }

        // check 1: does the bakery deliver in this area?
        if (!area.delivers) {
            saved = false;
            showResult(area, false);
            say("Delivery is not available in " + area.name + ". Please select another area.", Theme.ERROR);
            UI.warn(this, "Delivery is not available in " + area.name + ".\nPlease select another area.");
            return;
        }

        // check 2: house number and street
        String house = houseField.getText().trim();
        String street = streetField.getText().trim();
        String error = Checks.house(house);
        JTextField badField = houseField;
        if (error == null) {
            error = Checks.street(street);
            badField = streetField;
        }
        if (error != null) {
            saved = false;
            clearResult();
            UI.markField(badField, true);
            badField.requestFocusInWindow();
            say(error, Theme.ERROR);
            UI.warn(this, error);
            return;
        }

        // everything is correct: save in the order
        OrderData.area = area.name;
        OrderData.house = house;
        OrderData.street = street;
        OrderData.deliveryCharges = area.charges;
        saved = true;
        showResult(area, true);
        say("Delivery area saved with your order.", Theme.SUCCESS);
    }

    private void clearAll() {
        loading = true;
        houseField.setText("");
        streetField.setText("");
        searchField.setText("");
        zoneBox.setSelectedIndex(0);
        loading = false;
        showAreas();
    }

    /** CANCEL: the area is not saved, back to the Select Items screen. */
    private void cancel() {
        if (UI.confirm(this, "Do you want to cancel selecting the delivery area?")) {
            OrderData.clearArea();
            Navigator.showSelectItems(this);
        }
    }

    private void continueOrder() {
        if (!saved) {
            UI.warn(this, "Please select an area, enter the address details and click SUBMIT DETAILS first.");
            return;
        }
        Navigator.showPlaceOrder(this);
    }
}
