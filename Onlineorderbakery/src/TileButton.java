import javax.swing.JButton;
import java.awt.*;

/**
 * TileButton: a big coloured button with a number, a title and a short text.
 * It is used on the Home screen to open the other screens.
 */
public class TileButton extends JButton {

    private static final long serialVersionUID = 1L;

    private Color color;
    private String number;
    private String title;
    private String description;

    public TileButton(String number, String title, String description, Color color) {
        this.number = number;
        this.title = title;
        this.description = description;
        this.color = color;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(250, 90));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        // background colour (darker when the mouse is on it)
        Color base = color;
        if (getModel().isPressed()) {
            base = UI.mix(color, Color.BLACK, 0.30);
        } else if (getModel().isRollover()) {
            base = UI.mix(color, Color.BLACK, 0.14);
        }
        g2.setPaint(new GradientPaint(0, 0, UI.mix(base, Color.WHITE, 0.14), w, h, UI.mix(base, Color.BLACK, 0.12)));
        g2.fillRoundRect(0, 0, w, h, 20, 20);

        // big number in the background
        g2.setFont(Theme.font(Font.BOLD, 62));
        g2.setColor(new Color(255, 255, 255, 55));
        int numberWidth = g2.getFontMetrics().stringWidth(number);
        g2.drawString(number, w - numberWidth - 16, h - 14);

        // title and description
        g2.setColor(Color.WHITE);
        g2.setFont(Theme.font(Font.BOLD, 17));
        g2.drawString(title, 20, h / 2 - 2);
        g2.setColor(new Color(255, 255, 255, 225));
        g2.setFont(Theme.font(Font.PLAIN, 12));
        g2.drawString(description, 20, h / 2 + 20);
        g2.dispose();
    }
}
