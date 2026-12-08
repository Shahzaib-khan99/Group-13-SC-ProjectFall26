import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * BaseScreen: the common layout of EVERY screen of the website.
 *
 *     +------------------------------------------+
 *     |  Menu bar  (File  Order  Staff  Help)    |
 *     |  Header   (logo + screen title + order)  |
 *     |  Step bar (1 2 3 4 5 6)                  |
 *     |                                          |
 *     |  content  <- each screen fills this      |
 *     |                                          |
 *     |  Footer   (buttons)                      |
 *     +------------------------------------------+
 *
 * Every screen "extends" this class, so it only has to write its own content and buttons.
 */
public class BaseScreen extends JFrame {

    private static final long serialVersionUID = 1L;

    protected Color color;              // the colour of this screen
    protected HeaderPanel header;
    protected JPanel content;           // the middle part: each screen adds its cards here
    private JPanel leftButtons;         // footer buttons on the left (Back, Home, Cancel)
    private JPanel rightButtons;        // footer buttons on the right (Next, Save ...)

    /**
     * @param title  screen name shown in the header
     * @param color  colour of the screen
     * @param step   step number 1 to 6 for the step bar (0 = no step bar)
     */
    public BaseScreen(String title, Color color, int step) {
        this(title, color, step, false);
    }

    /**
     * @param fullPage  true = a page without menu bar, header and footer (only the login page uses it);
     *                  the screen fills the "content" panel completely.
     */
    protected BaseScreen(String title, Color color, int step, boolean fullPage) {
        super("Online Bakery - " + title);
        this.color = color;

        setSize(1080, 700);
        setMinimumSize(new Dimension(980, 650));
        setLocationRelativeTo(null);
        Image icon = UI.logoImage();
        if (icon != null) {
            setIconImage(icon);
        }

        // closing the window (X) asks before the program ends
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                AppMenuBar.exitProgram();
            }
        });

        // middle: content
        content = new JPanel(new BorderLayout(14, 0));
        content.setBackground(Theme.BACKGROUND);

        if (fullPage) {
            getContentPane().setLayout(new BorderLayout());
            getContentPane().add(content, BorderLayout.CENTER);
            return;
        }
        content.setBorder(new EmptyBorder(14, 16, 12, 16));

        // menu bar
        setJMenuBar(new AppMenuBar(this, color));

        // top: header + step bar
        header = new HeaderPanel(title, color);
        JPanel top = new JPanel(new BorderLayout());
        top.add(header, BorderLayout.NORTH);
        if (step > 0) {
            top.add(new StepBar(step, color), BorderLayout.SOUTH);
        }

        // bottom: footer with buttons
        leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftButtons.setOpaque(false);
        rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightButtons.setOpaque(false);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, Theme.LINE));
        JPanel footerInside = new JPanel(new BorderLayout());
        footerInside.setOpaque(false);
        footerInside.setBorder(new EmptyBorder(10, 12, 10, 12));
        footerInside.add(leftButtons, BorderLayout.WEST);
        footerInside.add(rightButtons, BorderLayout.EAST);
        footer.add(footerInside, BorderLayout.CENTER);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(top, BorderLayout.NORTH);
        getContentPane().add(content, BorderLayout.CENTER);
        getContentPane().add(footer, BorderLayout.SOUTH);
    }

    /** Adds a button on the left side of the footer. */
    protected JButton addLeft(String text, Color buttonColor, ActionListener action) {
        JButton button = UI.button(text, buttonColor);
        button.addActionListener(action);
        leftButtons.add(button);
        return button;
    }

    /** Adds a button on the right side of the footer. */
    protected JButton addRight(String text, Color buttonColor, ActionListener action) {
        JButton button = UI.button(text, buttonColor);
        button.addActionListener(action);
        rightButtons.add(button);
        return button;
    }

    /** Updates the small "Your order" box in the header. */
    protected void refreshHeader() {
        if (header != null) {
            header.updateCart();
        }
    }
}
