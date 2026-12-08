import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Screen 6 - Deliver Order (for the salesman).
 * The salesman verifies the payment and delivers the order to the customer.
 * If no order has been placed yet, a sample order is shown so the screen can still be tried.
 */
public class DeliverOrderScreen extends BaseScreen {

    private static final long serialVersionUID = 1L;

    // order that is shown (the real order, or a sample order)
    private boolean sample;
    private boolean paymentOk;
    private String orderId, salesman, customer, phone, address, area;

    private JLabel orderIdValue = UI.valueLabel("-");
    private JLabel salesmanValue = UI.valueLabel("-");
    private JLabel orderStatusValue = UI.valueLabel("-");
    private JLabel customerValue = UI.valueLabel("-");
    private JLabel phoneValue = UI.valueLabel("-");
    private JLabel addressValue = UI.valueLabel("-");
    private JLabel areaValue = UI.valueLabel("-");
    private JLabel paymentValue = UI.valueLabel("-");
    private JLabel dateValue = UI.valueLabel("Not Delivered");
    private JLabel timeValue = UI.valueLabel("Not Delivered");
    private JLabel resultValue = UI.valueLabel("Pending Delivery");

    private JButton verifyButton, deliverButton, unavailableButton, cancelButton, newOrderButton;

    private boolean delivered = false;
    private boolean cancelled = false;

    public DeliverOrderScreen() {
        super("Deliver Order", Theme.CHOCOLATE, 6);

        loadOrder();

        JPanel left = UI.panel(new BorderLayout(0, 12));
        left.add(makeOrderCard(), BorderLayout.NORTH);
        left.add(makeItemsCard(), BorderLayout.CENTER);
        JPanel right = UI.panel(new BorderLayout(0, 12));
        right.add(makeCustomerCard(), BorderLayout.NORTH);
        right.add(makeDeliveryCard(), BorderLayout.CENTER);
        content.setLayout(new GridLayout(1, 2, 14, 0));
        content.add(left);
        content.add(right);

        // footer buttons
        addLeft("HOME", Theme.SECONDARY, e -> Navigator.showHome(this));
        verifyButton = addRight("VERIFY PAYMENT", Theme.TEAL, e -> verifyPayment());
        deliverButton = addRight("DELIVER ORDER", Theme.GREEN, e -> deliverOrder());
        unavailableButton = addRight("CUSTOMER UNAVAILABLE", Theme.ORANGE, e -> customerUnavailable());
        cancelButton = addRight("CANCEL ORDER", Theme.ERROR, e -> cancelOrder());
        newOrderButton = addRight("NEW ORDER", Theme.INDIGO, e -> {
            OrderData.clear();
            Navigator.showCategories(this);
        });
        newOrderButton.setVisible(false);

        showValues();
    }

    /** Takes the order from OrderData. When there is no order, a sample order is used. */
    private void loadOrder() {
        sample = !OrderData.hasOrder();
        if (sample) {
            orderId = "ORD-1001 (sample)";
            salesman = "Ahmed Khan";
            customer = "Ali Khan";
            phone = "0312-3456789";
            address = "House 12-B, Street 5";
            area = "F-7";
            paymentOk = true;
        } else {
            orderId = OrderData.orderId;
            salesman = OrderData.paid ? OrderData.salesman : "Not Assigned";
            customer = OrderData.customerName;
            phone = OrderData.phone;
            address = "House " + OrderData.house + ", " + OrderData.street;
            area = OrderData.area;
            paymentOk = OrderData.paid;
        }
    }

    // ---------------------------------------------------------------------
    //  Building the screen
    // ---------------------------------------------------------------------

    private JPanel makeOrderCard() {
        JPanel card = UI.card("ORDER INFORMATION", color, new GridBagLayout());
        UI.addRow(card, 0, "Order ID:", orderIdValue);
        UI.addRow(card, 1, "Assigned Salesman:", salesmanValue);
        UI.addRow(card, 2, "Order Status:", orderStatusValue);
        if (sample) {
            UI.put(card, UI.note("No order has been placed yet, so a sample order is shown.", 360), 0, 3, 2, 1.0);
        }
        return card;
    }

    private JPanel makeItemsCard() {
        JPanel card = UI.card("ORDER DETAILS", color, new BorderLayout(0, 8));
        DefaultTableModel model = UI.tableModel("Item Name", "Qty", "Subtotal (Rs.)");
        double total = 0;
        if (sample) {
            model.addRow(new Object[]{"Chocolate Cake", 1, 1500.0});
            model.addRow(new Object[]{"Vanilla Cupcake", 6, 1320.0});
            model.addRow(new Object[]{"Chocolate Brownie", 4, 1000.0});
            total = 3820 + 100;
        } else {
            for (int i = 0; i < OrderData.items.size(); i++) {
                OrderItem line = OrderData.items.get(i);
                model.addRow(new Object[]{line.name, line.quantity, line.total()});
            }
            total = OrderData.orderTotal();
        }
        JTable table = UI.table(model, color);
        table.getColumnModel().getColumn(0).setPreferredWidth(180);
        table.getColumnModel().getColumn(1).setPreferredWidth(40);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);

        card.add(UI.scroll(table), BorderLayout.CENTER);
        card.add(UI.label("Total Amount (with delivery):  " + UI.money(total), Font.BOLD, 14, color), BorderLayout.SOUTH);
        return card;
    }

    private JPanel makeCustomerCard() {
        JPanel card = UI.card("CUSTOMER DETAILS", color, new GridBagLayout());
        UI.addRow(card, 0, "Customer Name:", customerValue);
        UI.addRow(card, 1, "Phone Number:", phoneValue);
        UI.addRow(card, 2, "Delivery Address:", addressValue);
        UI.addRow(card, 3, "Delivery Area:", areaValue);
        return card;
    }

    private JPanel makeDeliveryCard() {
        JPanel card = UI.card("PAYMENT AND DELIVERY", color, new GridBagLayout());
        UI.addRow(card, 0, "Payment Status:", paymentValue);
        UI.addRow(card, 1, "Delivery Date:", dateValue);
        UI.addRow(card, 2, "Delivery Time:", timeValue);
        UI.addRow(card, 3, "Delivery Result:", resultValue);

        JPanel holder = UI.panel(new BorderLayout());
        holder.add(card, BorderLayout.NORTH);
        return holder;
    }

    /** Puts the order values into the labels. */
    private void showValues() {
        orderIdValue.setText(orderId);
        salesmanValue.setText(salesman);
        orderStatusValue.setText(paymentOk ? "Ready for Delivery" : "Payment Pending");
        customerValue.setText(customer);
        phoneValue.setText(phone);
        addressValue.setText(address);
        areaValue.setText(area);
        showPaymentStatus();
    }

    private void showPaymentStatus() {
        paymentValue.setText(paymentOk ? "Successful" : "Unpaid");
        paymentValue.setForeground(paymentOk ? Theme.SUCCESS : Theme.ERROR);
    }

    /** Shows the new order status (and saves it when it is the real order). */
    private void setStatus(String status) {
        orderStatusValue.setText(status);
        if (!sample) {
            OrderController.saveDeliveryStatus(status);
        }
    }

    // ---------------------------------------------------------------------
    //  Buttons
    // ---------------------------------------------------------------------

    /** True when nothing more can be done with the order (delivered or cancelled). */
    private boolean orderIsFinished() {
        if (cancelled) {
            UI.warn(this, "This order has been cancelled.");
            return true;
        }
        if (delivered) {
            UI.warn(this, "This order has already been delivered.");
            return true;
        }
        return false;
    }

    private void verifyPayment() {
        if (orderIsFinished()) {
            return;
        }
        if (paymentOk) {
            setStatus("Ready for Delivery");
            UI.info(this, "Payment verified successfully!\nThe order is ready for delivery.");
        } else {
            setStatus("Payment Pending");
            UI.warn(this, "Payment not verified!\nThe order cannot be delivered.");
        }
    }

    private void deliverOrder() {
        if (orderIsFinished()) {
            return;
        }
        if (!paymentOk) {
            setStatus("Payment Pending");
            UI.warn(this, "The payment must be verified before delivery.");
            return;
        }
        if (customer.isEmpty() || phone.isEmpty() || address.isEmpty() || area.isEmpty()) {
            UI.warn(this, "Invalid delivery details.");
            return;
        }
        if (!UI.confirm(this, "Confirm that the order has been delivered?")) {
            return;
        }

        Date now = new Date();
        dateValue.setText(new SimpleDateFormat("dd-MM-yyyy").format(now));
        timeValue.setText(new SimpleDateFormat("hh:mm a").format(now));
        setStatus("Delivered");
        resultValue.setText("Successfully Delivered");
        resultValue.setForeground(Theme.SUCCESS);
        delivered = true;
        finish();

        UI.info(this, "Order delivered successfully!\n\n"
                + "Order ID: " + orderId
                + "\nCustomer: " + customer
                + "\nDelivery Date: " + dateValue.getText()
                + "\nDelivery Time: " + timeValue.getText());
    }

    private void customerUnavailable() {
        if (orderIsFinished()) {
            return;
        }
        if (!paymentOk) {
            UI.warn(this, "The payment must be verified first.");
            return;
        }
        setStatus("Pending Delivery");
        resultValue.setText("Customer Unavailable");
        resultValue.setForeground(Theme.ERROR);
        UI.info(this, "The customer is not available.\nOrder status: Pending Delivery.\nAnother delivery attempt can be made.");
    }

    private void cancelOrder() {
        if (orderIsFinished()) {
            return;
        }
        if (!UI.confirm(this, "Are you sure you want to cancel this order?")) {
            return;
        }
        setStatus("Cancelled");
        resultValue.setText("Order Cancelled");
        resultValue.setForeground(Theme.ERROR);
        cancelled = true;
        finish();
        UI.info(this, "Order cancelled successfully!\nThe salesman should not deliver this order.");
    }

    /** When the order is delivered or cancelled: only NEW ORDER is left. */
    private void finish() {
        verifyButton.setVisible(false);
        deliverButton.setVisible(false);
        unavailableButton.setVisible(false);
        cancelButton.setVisible(false);
        newOrderButton.setVisible(true);
    }
}
