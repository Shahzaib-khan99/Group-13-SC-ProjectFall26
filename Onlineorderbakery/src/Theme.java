import java.awt.Color;
import java.awt.Font;
import javax.swing.UIManager;

/**
 * Theme: all colours and fonts of the website are kept in this one file,
 * so every screen has the same look. Change a colour here and it changes everywhere.
 */
public class Theme {

    // ---- Vivid (HD) colours. Every screen has its own colour. ----
    public static final Color RASPBERRY = new Color(233, 30, 99);    // Place Order
    public static final Color ORANGE    = new Color(239, 108, 0);    // View Categories and Items
    public static final Color GREEN     = new Color(0, 150, 90);     // Select Items
    public static final Color BLUE      = new Color(25, 118, 210);   // Select Delivery Area
    public static final Color PURPLE    = new Color(142, 36, 170);   // Book Order
    public static final Color TEAL      = new Color(0, 137, 123);    // Make Payment
    public static final Color CHOCOLATE = new Color(93, 64, 55);     // Deliver Order
    public static final Color INDIGO    = new Color(57, 73, 171);    // New Order tile
    public static final Color GOLD      = new Color(255, 179, 0);    // small details

    // ---- Common colours ----
    public static final Color BACKGROUND = new Color(255, 248, 240); // warm cream page colour
    public static final Color STRIPE     = new Color(255, 251, 246); // every second table row
    public static final Color LINE       = new Color(240, 222, 208); // card and table lines
    public static final Color BORDER     = new Color(222, 196, 175); // text field border
    public static final Color TEXT       = new Color(62, 39, 35);    // normal text
    public static final Color HINT       = new Color(135, 110, 100); // small grey notes
    public static final Color ERROR      = new Color(211, 47, 47);   // red messages
    public static final Color SUCCESS    = new Color(46, 152, 80);   // green messages
    public static final Color SECONDARY  = new Color(120, 98, 90);   // Back / Home buttons

    // ---- Font ----
    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    /** Makes message boxes and menus use the same fonts and colours. Called once from Main. */
    public static void install() {
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 12));
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", new Color(255, 232, 210));
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("Menu.font", font(Font.BOLD, 13));
        UIManager.put("MenuItem.font", font(Font.PLAIN, 13));
        UIManager.put("ToolTip.font", font(Font.PLAIN, 12));
    }
}
