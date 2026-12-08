import javax.swing.JPanel;
import java.awt.*;

/**
 * StepBar: the "progress" line under the header.
 * It shows the 6 steps of an order and which step the customer is on now.
 */
public class StepBar extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final String[] STEPS = {
        "Browse Menu", "Select Items", "Delivery Area", "Place Order", "Payment", "Delivery"
    };

    private int current;     // 1 to 6
    private Color color;

    public StepBar(int current, Color color) {
        this.current = current;
        this.color = color;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(100, 46));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int columnWidth = getWidth() / STEPS.length;
        int circle = 24;
        int centerY = getHeight() / 2;
        int previousEnd = -1;

        for (int i = 0; i < STEPS.length; i++) {
            int number = i + 1;
            boolean done = number < current;
            boolean now = number == current;

            Font font = Theme.font(now ? Font.BOLD : Font.PLAIN, 12);
            g2.setFont(font);
            int textWidth = g2.getFontMetrics().stringWidth(STEPS[i]);
            int itemWidth = circle + 8 + textWidth;
            int start = i * columnWidth + (columnWidth - itemWidth) / 2;

            // line to the previous step
            if (previousEnd >= 0) {
                g2.setColor(number <= current ? color : Theme.LINE);
                g2.fillRect(previousEnd + 8, centerY - 1, start - previousEnd - 16, 2);
            }

            // circle with the number
            if (done || now) {
                g2.setColor(color);
                g2.fillOval(start, centerY - circle / 2, circle, circle);
                g2.setColor(Color.WHITE);
            } else {
                g2.setColor(Theme.BORDER);
                g2.drawOval(start, centerY - circle / 2, circle - 1, circle - 1);
                g2.setColor(Theme.HINT);
            }
            g2.setFont(Theme.font(Font.BOLD, 12));
            String text = String.valueOf(number);
            int numberWidth = g2.getFontMetrics().stringWidth(text);
            g2.drawString(text, start + (circle - numberWidth) / 2, centerY + 4);

            // step name
            g2.setFont(font);
            g2.setColor(now ? color : (done ? Theme.TEXT : Theme.HINT));
            g2.drawString(STEPS[i], start + circle + 8, centerY + 4);

            previousEnd = start + itemWidth;
        }

        // thin line at the bottom
        g2.setColor(Theme.LINE);
        g2.fillRect(0, getHeight() - 1, getWidth(), 1);
        g2.dispose();
    }
}
