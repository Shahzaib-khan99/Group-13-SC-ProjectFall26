import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.font.TextAttribute;
import java.util.HashMap;
import java.util.Map;

/**
 * HeaderPanel: the coloured bar at the top of every screen.
 * It shows the logo, the name of the website, the screen title and a small "order" box.
 */
public class HeaderPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private Color color;
    private JLabel cartLabel;

    public HeaderPanel(String title, Color color) {
        this.color = color;
        setLayout(new BorderLayout(14, 0));
        setBorder(new EmptyBorder(10, 18, 14, 18));
        setPreferredSize(new Dimension(100, 92));

        // logo on the left
        JLabel logo = new JLabel(UI.logoIcon(66));
        add(logo, BorderLayout.WEST);

        // website name (small) and screen title (big)
        JLabel brand = UI.label("ONLINE BAKERY", Font.BOLD, 12, new Color(255, 236, 200));
        Map<TextAttribute, Object> spacing = new HashMap<TextAttribute, Object>();
        spacing.put(TextAttribute.TRACKING, 0.2);       // space between the letters
        brand.setFont(brand.getFont().deriveFont(spacing));

        JLabel heading = UI.label(title, Font.BOLD, 26, Color.WHITE);

        JPanel texts = new JPanel(new GridLayout(2, 1, 0, 0));
        texts.setOpaque(false);
        texts.add(brand);
        texts.add(heading);
        add(texts, BorderLayout.CENTER);

        // order box on the right
        cartLabel = new JLabel("", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 45));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30);
                g2.setColor(new Color(255, 255, 255, 130));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        cartLabel.setFont(Theme.font(Font.BOLD, 13));
        cartLabel.setForeground(Color.WHITE);
        cartLabel.setBorder(new EmptyBorder(8, 18, 8, 18));
        cartLabel.setOpaque(false);

        JLabel welcome = UI.label("Welcome, " + Session.fullName, Font.BOLD, 12, new Color(255, 236, 200));
        welcome.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel right = new JPanel(new GridBagLayout());   // centres the boxes up and down
        right.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 4, 4);
        c.gridy = 0;
        right.add(welcome, c);
        c.insets = new Insets(0, 0, 0, 0);
        c.gridy = 1;
        right.add(cartLabel, c);
        add(right, BorderLayout.EAST);

        updateCart();
    }

    /** Shows how many items are in the order and the total. */
    public void updateCart() {
        int count = OrderData.itemCount();
        if (count == 0) {
            cartLabel.setText("Your order is empty");
        } else {
            String word = (count == 1) ? " item" : " items";
            cartLabel.setText("Your order: " + count + word + "  |  " + UI.money(OrderData.itemsTotal()));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        // colour gradient (dark on the left, bright on the right)
        g2.setPaint(new GradientPaint(0, 0, UI.mix(color, Color.BLACK, 0.28), w, h, UI.mix(color, Color.WHITE, 0.12)));
        g2.fillRect(0, 0, w, h);

        // soft decoration circles
        g2.setColor(new Color(255, 255, 255, 28));
        g2.fillOval(w - 220, -90, 260, 260);
        g2.setColor(new Color(255, 255, 255, 18));
        g2.fillOval(w - 420, 20, 180, 180);
        g2.fillOval(w / 2 - 60, -70, 120, 120);

        // gold line at the bottom
        g2.setColor(Theme.GOLD);
        g2.fillRect(0, h - 4, w, 4);
        g2.dispose();
    }
}
