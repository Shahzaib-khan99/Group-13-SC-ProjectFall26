import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

/**
 * Screen 4B - Book Order.
 * The customer books the order for a later day (8 to 60 days from today).
 * He enters his details and chooses the order deadline (delivery date and time).
 * Previous screen: Place Order / Select Delivery Area.   Next screen: Make Payment.
 */
public class BookOrderScreen extends BaseScreen {

    private static final long serialVersionUID = 1L;

    private JTextField nameField = UI.field();
    private JTextField phoneField = UI.field();
    private JTextField houseField = UI.field();
    private JTextField streetField = UI.field();
    private JTextField cityField = UI.field();
    private JComboBox<String> dateBox = UI.combo();
    private JComboBox<String> timeBox = UI.combo();
    private JLabel messageLabel = UI.label(" ", Font.BOLD, 12, color);
    private JLabel orderIdValue = UI.valueLabel("Generated after booking");
    private JLabel statusValue = UI.valueLabel("Not Booked");

    private JButton backButton, changeButton, cancelButton, homeButton;
    private JButton bookButton, paymentButton;

    private ArrayList<LocalDate> dates = new ArrayList<LocalDate>();
    private ArrayList<LocalTime> times = new ArrayList<LocalTime>();
    private boolean loading = false;
    private boolean booked = false;

    public BookOrderScreen() {
        super("Book Order", Theme.PURPLE, 4);

        content.add(new OrderSummaryCard(color), BorderLayout.WEST);

        JPanel lower = UI.panel(new BorderLayout(0, 12));
        lower.add(makeDeadlineCard(), BorderLayout.NORTH);
        lower.add(makeConfirmationCard(), BorderLayout.CENTER);
        JPanel right = UI.panel(new BorderLayout(0, 12));
        right.add(makeDetailsCard(), BorderLayout.NORTH);
        right.add(lower, BorderLayout.CENTER);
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
        bookButton = addRight("BOOK ORDER", color, e -> bookOrder());
        paymentButton = addRight("GO TO PAYMENT", Theme.TEAL, e -> Navigator.showPayment(this));
        paymentButton.setVisible(false);

        // details typed on the Place Order screen are shown here again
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
        JPanel card = UI.card("CUSTOMER DELIVERY DETAILS", color, new GridBagLayout());

        nameField.setToolTipText("For example: Ali Khan");
        phoneField.setToolTipText("For example: 0312-3456789");
        houseField.setToolTipText("For example: 12 or 12-B");
        streetField.setToolTipText("For example: Street 5");
        cityField.setToolTipText("The bakery delivers only in Islamabad");
        JTextField[] fields = {nameField, phoneField, houseField, streetField, cityField};
        for (int i = 0; i < fields.length; i++) {
            UI.onChange(fields[i], () -> inputChanged());
        }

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
        UI.put(card, UI.label(OrderData.area, Font.BOLD, 13, color), 3, 2, 1, 0.35);
        return card;
    }

    private JPanel makeDeadlineCard() {
        JPanel card = UI.card("ORDER DEADLINE", color, new GridBagLayout());

        dateBox.addActionListener(e -> {
            if (!loading) {
                fillTimes();
            }
        });

        UI.put(card, UI.formLabel("Delivery Date:"), 0, 0, 1, 0.15);
        UI.put(card, dateBox, 1, 0, 1, 0.35);
        UI.put(card, UI.formLabel("Delivery Time:"), 2, 0, 1, 0.15);
        UI.put(card, timeBox, 3, 0, 1, 0.35);
        UI.put(card, UI.note("Booking is for delivery " + Schedule.BOOK_FROM + " to " + Schedule.BOOK_TO
                + " days from today, between " + Schedule.openingText() + ".", 520), 0, 1, 4, 1.0);
        return card;
    }

    private JPanel makeConfirmationCard() {
        JPanel card = UI.card("BOOKING CONFIRMATION", color, new GridBagLayout());
        UI.put(card, UI.formLabel("Order ID:"), 0, 0, 1, 0.15);
        UI.put(card, orderIdValue, 1, 0, 1, 0.35);
        UI.put(card, UI.formLabel("Order Status:"), 2, 0, 1, 0.15);
        UI.put(card, statusValue, 3, 0, 1, 0.35);
        UI.put(card, messageLabel, 0, 1, 4, 1.0);

        JPanel holder = UI.panel(new BorderLayout());
        holder.add(card, BorderLayout.NORTH);
        return holder;
    }

    // ---------------------------------------------------------------------
    //  Date and time
    // ---------------------------------------------------------------------

    /** Fills the date box with the days from today + 8 to today + 60. */
    private void fillDates() {
        dates.clear();
        ArrayList<String> labels = new ArrayList<String>();
        for (int i = Schedule.BOOK_FROM; i <= Schedule.BOOK_TO; i++) {
            LocalDate day = LocalDate.now().plusDays(i);
            dates.add(day);
            labels.add(day.format(Schedule.DAY));
        }
        loading = true;
        dateBox.setModel(new DefaultComboBoxModel<String>(labels.toArray(new String[0])));
        loading = false;
        fillTimes();
    }

    private void fillTimes() {
        times.clear();
        ArrayList<String> labels = new ArrayList<String>();
        int index = dateBox.getSelectedIndex();
        if (index >= 0 && index < dates.size()) {
            times.addAll(Schedule.slots(dates.get(index), LocalDateTime.MIN));
        }
        for (int i = 0; i < times.size(); i++) {
            labels.add(times.get(i).format(Schedule.CLOCK));
        }
        timeBox.setModel(new DefaultComboBoxModel<String>(labels.toArray(new String[0])));
    }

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

    /** BOOK ORDER: checks all details, then books the order. */
    private void bookOrder() {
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

        // check the deadline
        LocalDateTime when = selectedWhen();
        if (when == null) {
            UI.warn(this, "Please select the delivery date and time.");
            return;
        }
        long days = ChronoUnit.DAYS.between(LocalDate.now(), when.toLocalDate());
        if (days < Schedule.BOOK_FROM || days > Schedule.BOOK_TO) {
            error = "The deadline must be " + Schedule.BOOK_FROM + " to " + Schedule.BOOK_TO + " days from today.";
            say(error, Theme.ERROR);
            UI.warn(this, error);
            return;
        }

        // everything is correct: book the order
        OrderData.customerName = name;
        OrderData.phone = phone;
        OrderData.house = house;
        OrderData.street = street;
        OrderData.orderType = "Booked for later";
        OrderData.orderStatus = "Booked";
        OrderData.deliveryWhen = when.format(Schedule.DAY) + " at " + when.format(Schedule.CLOCK);
        OrderController.saveOrder();           // the controller saves the order in the database
        booked = true;
        showBookedState();

        UI.info(this, "Booking successful!\n\n"
                + "Order ID: " + OrderData.orderId
                + "\nOrder Status: " + OrderData.orderStatus
                + "\nDeadline: " + OrderData.deliveryWhen
                + "\nTotal Amount: " + UI.money(OrderData.orderTotal())
                + "\n\nYou can now go to payment.");
    }

    /** After booking the form is locked and the payment button appears. */
    private void showBookedState() {
        JComponent[] inputs = {nameField, phoneField, houseField, streetField, cityField, dateBox, timeBox};
        for (int i = 0; i < inputs.length; i++) {
            inputs[i].setEnabled(false);
        }
        JButton[] hide = {backButton, changeButton, cancelButton, bookButton};
        for (int i = 0; i < hide.length; i++) {
            hide[i].setVisible(false);
        }
        homeButton.setVisible(true);
        paymentButton.setVisible(true);
        orderIdValue.setText(OrderData.orderId);
        statusValue.setText("Booked");
        statusValue.setForeground(Theme.SUCCESS);
        say("Order booked for " + OrderData.deliveryWhen + ". Click GO TO PAYMENT to pay.", Theme.SUCCESS);
    }

    /** Keeps the typed name and phone, so they are still there when the customer comes back. */
    private void rememberNameAndPhone() {
        OrderData.customerName = nameField.getText().trim();
        OrderData.phone = phoneField.getText().trim();
    }

    /** CANCEL ORDER: the booking is not created, everything is cleared. */
    private void cancelOrder() {
        if (UI.confirm(this, "Do you want to cancel this booking?\nThe order will not be created.")) {
            OrderData.clear();
            Navigator.showHome(this);
        }
    }

    private void inputChanged() {
        JTextField[] fields = {nameField, phoneField, houseField, streetField, cityField};
        for (int i = 0; i < fields.length; i++) {
            UI.markField(fields[i], false);
        }
        if (!booked) {
            say(" ", color);
        }
    }

    private void say(String text, Color textColor) {
        messageLabel.setText("<html><body style='width:520px'>" + text + "</body></html>");
        messageLabel.setForeground(textColor);
    }
}
