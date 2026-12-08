import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Screen 5 - Make Payment.
 * The customer sees the amount (with the discount), chooses the payment method and pays.
 * After a successful payment a salesman is assigned to the order.
 * Previous screen: Place Order / Book Order.   Next screen: Deliver Order (staff).
 */
public class PaymentScreen extends BaseScreen {

    private static final long serialVersionUID = 1L;

    private JComboBox<String> methodBox = UI.combo("Select Payment Method", "Credit Card", "Debit Card",
            "JazzCash", "EasyPaisa", "Bank Transfer");
    private JTextField detailsField = UI.field();
    private JLabel hintLabel = UI.note(Checks.paymentHint(""), 330);
    private JLabel messageLabel = UI.label(" ", Font.BOLD, 12, color);

    private JLabel paymentIdValue = UI.valueLabel("Not Generated");
    private JLabel statusValue = UI.valueLabel("Unpaid");
    private JLabel receiptValue = UI.valueLabel("Not Generated");
    private JLabel salesmanValue = UI.valueLabel("Not Assigned");

    private JButton payButton, cancelButton, homeButton, deliverButton;

    public PaymentScreen() {
        super("Make Payment", Theme.TEAL, 5);

        JPanel left = UI.panel(new BorderLayout(0, 12));
        left.add(makeSummaryCard(), BorderLayout.NORTH);
        left.add(makePaymentCard(), BorderLayout.CENTER);
        left.setPreferredSize(new Dimension(470, 100));

        JPanel right = UI.panel(new BorderLayout(0, 12));
        right.add(makeItemsCard(), BorderLayout.CENTER);
        right.add(makeConfirmationCard(), BorderLayout.SOUTH);

        content.add(left, BorderLayout.WEST);
        content.add(right, BorderLayout.CENTER);

        // footer buttons
        homeButton = addLeft("HOME", Theme.SECONDARY, e -> Navigator.showHome(this));
        cancelButton = addLeft("CANCEL PAYMENT", Theme.ERROR, e -> cancelPayment());
        payButton = addRight("PAY NOW", color, e -> payNow());
        deliverButton = addRight("GO TO DELIVER ORDER (STAFF)", Theme.CHOCOLATE, e -> Navigator.showDeliverOrder(this));
        deliverButton.setVisible(false);

        if (OrderData.paid) {
            showPaidState();      // the order is already paid
        }
    }

    // ---------------------------------------------------------------------
    //  Building the screen
    // ---------------------------------------------------------------------

    /** Order id, amounts and discount. */
    private JPanel makeSummaryCard() {
        JPanel card = UI.card("ORDER SUMMARY", color, new GridBagLayout());
        UI.addRow(card, 0, "Order ID:", UI.valueLabel(OrderData.orderId));
        UI.addRow(card, 1, "Order Type:", UI.valueLabel(OrderData.orderType));
        UI.addRow(card, 2, "Delivery:", UI.valueLabel(OrderData.deliveryWhen));
        UI.addRow(card, 3, "Order Subtotal:", UI.valueLabel(UI.money(OrderData.orderTotal())));
        UI.addRow(card, 4, "Discount Amount:", UI.label(UI.money(OrderData.discount()), Font.BOLD, 13, Theme.SUCCESS));
        UI.addRow(card, 5, "Final Amount:", UI.label(UI.money(OrderData.finalAmount()), Font.BOLD, 18, color));
        UI.put(card, UI.note("A 10% discount is given when the order total is more than Rs. 1,000.", 420), 0, 6, 2, 1.0);
        return card;
    }

    /** Payment method and details. */
    private JPanel makePaymentCard() {
        JPanel card = UI.card("PAYMENT INFORMATION", color, new GridBagLayout());

        methodBox.addActionListener(e -> {
            hintLabel.setText(note(Checks.paymentHint(selectedMethod())));
            inputChanged();
        });
        UI.onChange(detailsField, () -> inputChanged());

        UI.addRow(card, 0, "Payment Method:", methodBox);
        UI.addRow(card, 1, "Payment Details:", detailsField);
        UI.put(card, hintLabel, 0, 2, 2, 1.0);
        UI.put(card, messageLabel, 0, 3, 2, 1.0);

        JPanel holder = UI.panel(new BorderLayout());
        holder.add(card, BorderLayout.NORTH);
        return holder;
    }

    /** The items of the order. */
    private JPanel makeItemsCard() {
        JPanel card = UI.card("ORDER ITEMS", color, new BorderLayout());
        DefaultTableModel model = UI.tableModel("Item Name", "Qty", "Subtotal (Rs.)");
        for (int i = 0; i < OrderData.items.size(); i++) {
            OrderItem line = OrderData.items.get(i);
            model.addRow(new Object[]{line.name, line.quantity, line.total()});
        }
        JTable table = UI.table(model, color);
        table.getColumnModel().getColumn(0).setPreferredWidth(200);
        table.getColumnModel().getColumn(1).setPreferredWidth(50);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        card.add(UI.scroll(table), BorderLayout.CENTER);
        return card;
    }

    /** Result of the payment. */
    private JPanel makeConfirmationCard() {
        JPanel card = UI.card("PAYMENT CONFIRMATION", color, new GridBagLayout());
        UI.addRow(card, 0, "Payment ID:", paymentIdValue);
        UI.addRow(card, 1, "Payment Status:", statusValue);
        UI.addRow(card, 2, "Receipt Number:", receiptValue);
        UI.addRow(card, 3, "Salesman Name:", salesmanValue);
        return card;
    }

    // ---------------------------------------------------------------------
    //  Buttons
    // ---------------------------------------------------------------------

    private String selectedMethod() {
        if (methodBox.getSelectedIndex() == 0) {
            return "";
        }
        return (String) methodBox.getSelectedItem();
    }

    /** PAY NOW: checks the payment details and completes the payment. */
    private void payNow() {
        if (OrderData.paid) {
            UI.warn(this, "This order is already paid.");
            return;
        }

        String method = selectedMethod();
        if (method.isEmpty()) {
            UI.warn(this, "Please select a payment method.");
            return;
        }

        String details = detailsField.getText().trim();

        // test: typing FAIL shows a failed payment
        if (details.equalsIgnoreCase("FAIL")) {
            OrderController.saveFailedPayment(method, details);
            statusValue.setText("Failed");
            statusValue.setForeground(Theme.ERROR);
            say("Payment failed. Please try again.", Theme.ERROR);
            UI.warn(this, "Payment Failed! Please try again.");
            return;
        }

        // check the details of the payment method
        String error = Checks.paymentDetails(method, details);
        if (error != null) {
            UI.markField(detailsField, true);
            detailsField.requestFocusInWindow();
            say(error, Theme.ERROR);
            UI.warn(this, error);
            return;
        }

        // payment is successful
        OrderController.savePayment(method, details);      // the controller saves the payment
        showPaidState();

        UI.info(this, "Payment Successful!\n\n"
                + "Order ID: " + OrderData.orderId
                + "\nAmount Paid: " + UI.money(OrderData.finalAmount())
                + "\nPayment Method: " + method
                + "\nReceipt Number: " + OrderData.receiptNo
                + "\nSalesman: " + OrderData.salesman
                + "\n\nYour order is confirmed.");
    }

    /** After payment: show the confirmation and lock the payment form. */
    private void showPaidState() {
        paymentIdValue.setText(OrderData.paymentId);
        statusValue.setText("Successful");
        statusValue.setForeground(Theme.SUCCESS);
        receiptValue.setText(OrderData.receiptNo);
        salesmanValue.setText(OrderData.salesman);
        methodBox.setSelectedItem(OrderData.paymentMethod);
        methodBox.setEnabled(false);
        detailsField.setEnabled(false);
        payButton.setVisible(false);
        cancelButton.setVisible(false);
        deliverButton.setVisible(true);
        say("Payment completed. Your order is confirmed.", Theme.SUCCESS);
    }

    /** CANCEL PAYMENT: the order stays saved but unpaid. Back to the main page. */
    private void cancelPayment() {
        if (UI.confirm(this, "Are you sure you want to cancel the payment?")) {
            UI.info(this, "Payment cancelled.\nYour order " + OrderData.orderId
                    + " is saved but not paid.\nYou can pay later from:  Order > Make Payment");
            Navigator.showHome(this);
        }
    }

    private void inputChanged() {
        UI.markField(detailsField, false);
        if (!OrderData.paid) {
            statusValue.setText("Unpaid");
            statusValue.setForeground(Theme.TEXT);
            say(" ", color);
        }
    }

    private void say(String text, Color textColor) {
        messageLabel.setText("<html><body style='width:420px'>" + text + "</body></html>");
        messageLabel.setForeground(textColor);
    }

    private String note(String text) {
        return "<html><body style='width:330px'>" + text + "</body></html>";
    }
}
