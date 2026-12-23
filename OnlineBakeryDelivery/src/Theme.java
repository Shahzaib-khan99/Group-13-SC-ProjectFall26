import java.awt.Color;
import java.awt.Font;
import javax.swing.UIManager;

public class Theme {
    public static final Color RASPBERRY = new Color(233, 30, 99);
    public static final Color ORANGE    = new Color(239, 108, 0);
    public static final Color GREEN     = new Color(0, 150, 90);
    public static final Color BLUE      = new Color(25, 118, 210);
    public static final Color PURPLE    = new Color(142, 36, 170);
    public static final Color TEAL      = new Color(0, 137, 123);
    public static final Color CHOCOLATE = new Color(93, 64, 55);
    public static final Color INDIGO    = new Color(57, 73, 171);
    public static final Color GOLD      = new Color(255, 179, 0);

    public static final Color BACKGROUND = new Color(255, 248, 240);
    public static final Color STRIPE     = new Color(255, 251, 246);
    public static final Color LINE       = new Color(240, 222, 208);
    public static final Color BORDER     = new Color(222, 196, 175);
    public static final Color TEXT       = new Color(62, 39, 35);
    public static final Color HINT       = new Color(135, 110, 100);
    public static final Color ERROR      = new Color(211, 47, 47);
    public static final Color SUCCESS    = new Color(46, 152, 80);
    public static final Color SECONDARY  = new Color(120, 98, 90);

    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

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
