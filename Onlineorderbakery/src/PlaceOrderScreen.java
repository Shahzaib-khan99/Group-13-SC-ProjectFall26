import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

/**
 * Screen 4 - Place Order.
 * The customer sees the order summary, enters his details and chooses the delivery
 * date and time (within the next 7 days). Then he places the order.
 * For a later day he can use BOOK ORDER FOR LATER instead.
 * Previous screen: Select Delivery Area.   Next screen: Make Payment.
 */
public class PlaceOrderScreen extends BaseScreen {

    private static final long serialVersionUID = 1L;

    private JTextField nameField = UI.field();
    private JTextField phoneField = UI.field();
    private JTextField houseField = UI.field();
    private JTextField streetField = UI.field();
    private JTextField cityField = UI.field();
    private JComboBox<String> dateBox = UI.combo();
    private JComboBox<String> timeBox = UI.combo();
    private JLabel messageLabel = UI.label(" ", Font.BOLD, 12, color);

    private JButton backButton, changeButton, cancelButton, homeButton;
    private JButton bookButton, placeButton, paymentButton;

    private ArrayList<LocalDate> dates = new ArrayList<LocalDate>();   // dates in the date box
    private ArrayList<LocalTime> times = new ArrayList<LocalTime>();   // times in the time box
    private boolean loading = false;
    private boolean placed = false;

    public PlaceOrderScreen() {
        super("Place Order", Theme.RASPBERRY, 4);

        content.add(new OrderSummaryCard(color), BorderLayout.WEST);
        JPanel right = UI.panel(new BorderLayout(0, 12));
        right.add(makeDetailsCard(), BorderLayout.NORTH);
        right.add(makeScheduleCard(), BorderLayout.CENTER);
        content.add(right, BorderLayout.CENTER);

        // footer buttons
        backButton = addLeft("BACK TO AREA", Theme.SECONDARY, e -> {
            rememberNameAndPhone();
            Navigator.showDeliveryArea(this);
        });
        changeButton = addLeft("CHANGE ORDER", Theme.SECONDARY, e -> {
            rememberNameAndPhone();
            Navigator.showSelectItems(this);
        });
        cancelButton = addLeft("CANCEL ORDER", Theme.ERROR, e -> cancelOrder());
        homeButton = addLeft("HOME", Theme.SECONDARY, e -> Navigator.showHome(this));
        homeButton.setVisible(false);
        bookButton = addRight("BOOK ORDER FOR LATER", Theme.PURPLE, e -> bookForLater());
        placeButton = addRight("PLACE ORDER", color, e -> placeOrder());
        paymentButton = addRight("GO TO PAYMENT", Theme.TEAL, e -> Navigator.showPayment(this));
        paymentButton.setVisible(false);

        // the house and street come from the Select Delivery Area screen (the customer may change them)
        nameField.setText(OrderData.customerName);
        phoneField.setText(OrderData.phone);
        houseField.setText(OrderData.house);
        streetField.setText(OrderData.street);
        cityField.setText("Islamabad");

        fillDates();
    }

    // ---------------------------------------------------------------------
    //  Building the screen
    // ---------------------------------------------------------------------

    private JPanel makeDetailsCard() {
        JPanel card = UI.card("DELIVERY DETAILS", color, new GridBagLayout());

        nameField.setToolTipText("For example: Ali Khan");
        phoneField.setToolTipText("For example: 0312-3456789");
        houseField.setToolTipText("For example: 12 or 12-B");
        streetField.setToolTipText("For example: Street 5");
        cityField.setToolTipText("The bakery delivers only in Islamabad");
        JTextField[] fields = {nameField, phoneField, houseField, streetField, cityField};
        for (int i = 0; i < fields.length; i++) {
            UI.onChange(fields[i], () -> inputChanged());
        }

        JLabel areaValue = UI.label(OrderData.area, Font.BOLD, 13, color);

        UI.put(card, UI.formLabel("Customer Name:"), 0, 0, 1, 0.15);
        UI.put(card, nameField, 1, 0, 1, 0.35);
        UI.put(card, UI.formLabel("Phone Number:"), 2, 0, 1, 0.15);
        UI.put(card, phoneField, 3, 0, 1, 0.35);
        UI.put(card, UI.formLabel("House Number:"), 0, 1, 1, 0.15);
        UI.put(card, houseField, 1, 1, 1, 0.35);
        UI.put(card, UI.formLabel("Street:"), 2, 1, 1, 0.15);
        UI.put(card, streetField, 3, 1, 1, 0.35);
        UI.put(card, UI.formLabel("City:"), 0, 2, 1, 0.15);
        UI.put(card, cityField, 1, 2, 1, 0.35);
        UI.put(card, UI.formLabel("Delivery Area:"), 2, 2, 1, 0.15);
        UI.put(card, areaValue, 3, 2, 1, 0.35);
        UI.put(card, messageLabel, 0, 3, 4, 1.0);
        return card;
    }

    private JPanel makeScheduleCard() {
        JPanel card = UI.card("DELIVERY DATE AND TIME", color, new GridBagLayout());

        dateBox.addActionListener(e -> {
            if (!loading) {
                fillTimes();
            }
        });

        UI.put(card, UI.formLabel("Delivery Date:"), 0, 0, 1, 0.15);
        UI.put(card, dateBox, 1, 0, 1, 0.35);
        UI.put(card, UI.formLabel("Delivery Time:"), 2, 0, 1, 0.15);
        UI.put(card, timeBox, 3, 0, 1, 0.35);
        UI.put(card, UI.note("The bakery delivers from " + Schedule.openingText() + ".<br>"
                + "Please choose a time at least " + Schedule.LEAD_HOURS + " hours from now.<br>"
                + "This screen is for delivery within the next " + Schedule.PLACE_DAYS + " days. "
                + "For a later day use BOOK ORDER FOR LATER.", 520), 0, 1, 4, 1.0);

        // the card must stay small: put it on the top of a panel
        JPanel holder = UI.panel(new BorderLayout());
        holder.add(card, BorderLayout.NORTH);
        return holder;
    }

    // ---------------------------------------------------------------------
    //  Date and time
    // ---------------------------------------------------------------------

    /** Fills the date box with the days that still have a free time slot. */
    private void fillDates() {
        LocalDateTime earliest = LocalDateTime.now().plusHours(Schedule.LEAD_HOURS);
        dates.clear();
        ArrayList<String> labels = new ArrayList<String>();
        for (int i = 0; i <= Schedule.PLACE_DAYS; i++) {
            LocalDate day = LocalDate.now().plusDays(i);
            if (!Schedule.slots(day, earliest).isEmpty()) {
                dates.add(day);
                labels.add(day.format(Schedule.DAY));
            }
        }
        loading = true;
        dateBox.setModel(new DefaultComboBoxModel<String>(labels.toArray(new String[0])));
        loading = false;
        fillTimes();
    }

    /** Fills the time box with the free times of the chosen date. */
    private void fillTimes() {
        times.clear();
        ArrayList<String> labels = new ArrayList<String>();
        int index = dateBox.getSelectedIndex();
        if (index >= 0 && index < dates.size()) {
            LocalDateTime earliest = LocalDateTime.now().plusHours(Schedule.LEAD_HOURS);
            times.addAll(Schedule.slots(dates.get(index), earliest));
        }
        for (int i = 0; i < times.size(); i++) {
            labels.add(times.get(i).format(Schedule.CLOCK));
        }
        timeBox.setModel(new DefaultComboBoxModel<String>(labels.toArray(new String[0])));
    }

    /** The date and time chosen by the customer (or null). */
    private LocalDateTime selectedWhen() {
        int d = dateBox.getSelectedIndex();
        int t = timeBox.getSelectedIndex();
        if (d < 0 || d >= dates.size() || t < 0 || t >= times.size()) {
            return null;
        }
        return LocalDateTime.of(dates.get(d), times.get(t));
    }

    // ---------------------------------------------------------------------
    //  Buttons
    // ---------------------------------------------------------------------

    /** PLACE ORDER: checks all details, then creates the order. */
    private void placeOrder() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String house = houseField.getText().trim();
        String street = streetField.getText().trim();
        String city = cityField.getText().trim();

        // check every field, the first wrong one is marked red
        JTextField badField = nameField;
        String error = Checks.name(name);
        if (error == null) {
            badField = phoneField;
            error = Checks.phone(phone);
        }
        if (error == null) {
            badField = houseField;
            error = Checks.house(house);
        }
        if (error == null) {
            badField = streetField;
            error = Checks.street(street);
        }
        if (error == null) {
            badField = cityField;
            error = Checks.city(city);
        }
        if (error != null) {
            UI.markField(badField, true);
            badField.requestFocusInWindow();
            say(error, Theme.ERROR);
            UI.warn(this, error);
            return;
        }

        // check the delivery time
        LocalDateTime when = selectedWhen();
        if (when == null) {
            UI.warn(this, "Please select a delivery date and time.");
            return;
        }
        if (when.isBefore(LocalDateTime.now().plusHours(Schedule.LEAD_HOURS))) {
            fillDates();
            error = "The selected time is too close. Please choose a time at least " + Schedule.LEAD_HOURS + " hours from now.";
            say(error, Theme.ERROR);
            UI.warn(this, error);
            return;
        }

        // everything is correct: create the order
        OrderData.customerName = name;
        OrderData.phone = phone;
        OrderData.house = house;
        OrderData.street = street;
        OrderData.orderType = "Placed now";
        OrderData.orderStatus = "Placed";
        OrderData.deliveryWhen = when.format(Schedule.DAY) + " at " + when.format(Schedule.CLOCK);
        OrderController.saveOrder();           // the controller saves the order in the database
        placed = true;
        showPlacedState();

        UI.info(this, "Your order is placed!\n\n"
                + "Order ID: " + OrderData.orderId
                + "\nOrder Status: " + OrderData.orderStatus
                + "\nCustomer: " + name
                + "\nDelivery Address: " + OrderData.address()
                + "\nDelivery: " + OrderData.deliveryWhen
                + "\nTotal Amount: " + UI.money(OrderData.orderTotal())
                + "\n\nPlease go to payment.");
    }

    /** After the order is placed the form is locked and the payment button appears. */
    private void showPlacedState() {
        JComponent[] inputs = {nameField, phoneField, houseField, streetField, cityField, dateBox, timeBox};
        for (int i = 0; i < inputs.length; i++) {
            inputs[i].setEnabled(false);
        }
        JButton[] hide = {backButton, changeButton, cancelButton, bookButton, placeButton};
        for (int i = 0; i < hide.length; i++) {
            hide[i].setVisible(false);
        }
        homeButton.setVisible(true);
        paymentButton.setVisible(true);
        say("Order " + OrderData.orderId + " is placed. Click GO TO PAYMENT to pay.", Theme.SUCCESS);
    }

    /** BOOK ORDER FOR LATER: opens the Book Order screen (the typed details are kept). */
    private void bookForLater() {
        OrderData.customerName = nameField.getText().trim();
        OrderData.phone = phoneField.getText().trim();
        OrderData.house = houseField.getText().trim();
        OrderData.street = streetField.getText().trim();
        Navigator.showBookOrder(this);
    }

    /** Keeps the typed name and phone, so they are still there when the customer comes back. */
    private void rememberNameAndPhone() {
        OrderData.customerName = nameField.getText().trim();
        OrderData.phone = phoneField.getText().trim();
    }

    /** CANCEL ORDER: the order is not created, everything is cleared. */
    private void cancelOrder() {
        if (UI.confirm(this, "Do you want to cancel this order?\nThe order will not be created.")) {
            OrderData.clear();
            Navigator.showHome(this);
        }
    }

    private void inputChanged() {
        JTextField[] fields = {nameField, phoneField, houseField, streetField, cityField};
        for (int i = 0; i < fields.length; i++) {
            UI.markField(fields[i], false);
        }
        if (!placed) {
            say(" ", color);
        }
    }

    private void say(String text, Color textColor) {
        messageLabel.setText("<html><body style='width:520px'>" + text + "</body></html>");
        messageLabel.setForeground(textColor);
    }
}
