import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Card: a white rounded box with a coloured top line, a small shadow and a title.
 * All the "boxes" on the screens are cards.
 */
public class Card extends JPanel {

    private static final long serialVersionUID = 1L;

    private Color color;

    public Card(String title, Color color, LayoutManager layout) {
        super(layout);
        this.color = color;
        setOpaque(false);

        // space for the shadow (3 pixels at the bottom and right)
        if (title == null || title.isEmpty()) {
            setBorder(new CompoundBorder(new EmptyBorder(0, 0, 3, 3), new EmptyBorder(14, 14, 14, 14)));
        } else {
            // 8 pixels at the top keep the title below the coloured line
            EmptyBorder shadowSpace = new EmptyBorder(8, 0, 3, 3);
            TitledBorder titled = new TitledBorder(BorderFactory.createEmptyBorder(), title,
                    TitledBorder.LEFT, TitledBorder.TOP, Theme.font(Font.BOLD, 13), color);
            setBorder(new CompoundBorder(shadowSpace,
                    new CompoundBorder(titled, new EmptyBorder(6, 10, 10, 10))));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 3;
        int h = getHeight() - 3;

        // shadow
        g2.setColor(new Color(90, 50, 30, 28));
        g2.fillRoundRect(1, 2, w, h, 16, 16);

        // white card
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, w, h, 16, 16);

        // coloured line on top
        g2.setClip(new RoundRectangle2D.Float(0, 0, w, h, 16, 16));
        g2.setColor(color);
        g2.fillRect(0, 0, w, 5);
        g2.setClip(null);

        // thin border
        g2.setColor(Theme.LINE);
        g2.drawRoundRect(0, 0, w, h, 16, 16);
        g2.dispose();
    }
}
