import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * OrderSummaryCard: a card that shows the order list (table) and the amounts.
 * It is used on the Place Order and Book Order screens.
 */
public class OrderSummaryCard extends Card {

    private static final long serialVersionUID = 1L;

    public OrderSummaryCard(Color color) {
        super("ORDER SUMMARY", color, new BorderLayout(0, 8));
        setPreferredSize(new Dimension(440, 100));

        // table with the items of the order
        DefaultTableModel model = UI.tableModel("Item Name", "Price (Rs.)", "Qty", "Subtotal (Rs.)");
        for (int i = 0; i < OrderData.items.size(); i++) {
            OrderItem line = OrderData.items.get(i);
            model.addRow(new Object[]{line.name, line.price, line.quantity, line.total()});
        }
        JTable table = UI.table(model, color);
        int[] widths = {190, 80, 40, 100};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // amounts below the table
        JPanel totals = UI.panel(new GridBagLayout());
        UI.addRow(totals, 0, "Items Total:", UI.valueLabel(UI.money(OrderData.itemsTotal())));
        UI.addRow(totals, 1, "Delivery Area:", UI.valueLabel(OrderData.area));
        UI.addRow(totals, 2, "Delivery Charges:", UI.valueLabel(UI.money(OrderData.deliveryCharges)));
        UI.addRow(totals, 3, "Total Amount:", UI.label(UI.money(OrderData.orderTotal()), Font.BOLD, 17, color));

        add(UI.scroll(table), BorderLayout.CENTER);
        add(totals, BorderLayout.SOUTH);
    }
}
