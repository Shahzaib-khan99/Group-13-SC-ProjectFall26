import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class BaseScreen extends JFrame {
    private static final long serialVersionUID = 1L;

    protected Color color;
    protected HeaderPanel header;
    protected JPanel content;
    private JPanel leftButtons;
    private JPanel rightButtons;

    public BaseScreen(String title, Color color, int step) {
        this(title, color, step, false);
    }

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

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                AppMenuBar.exitProgram();
            }
        });

        content = new JPanel(new BorderLayout(14, 0));
        content.setBackground(Theme.BACKGROUND);

        if (fullPage) {
            getContentPane().setLayout(new BorderLayout());
            getContentPane().add(content, BorderLayout.CENTER);
            return;
        }
        content.setBorder(new EmptyBorder(14, 16, 12, 16));

        setJMenuBar(new AppMenuBar(this, color));

        header = new HeaderPanel(title, color);
        JPanel top = new JPanel(new BorderLayout());
        top.add(header, BorderLayout.NORTH);
        if (step > 0) {
            top.add(new StepBar(step, color), BorderLayout.SOUTH);
        }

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

    protected JButton addLeft(String text, Color buttonColor, ActionListener action) {
        JButton button = UI.button(text, buttonColor);
        button.addActionListener(action);
        leftButtons.add(button);
        return button;
    }

    protected JButton addRight(String text, Color buttonColor, ActionListener action) {
        JButton button = UI.button(text, buttonColor);
        button.addActionListener(action);
        rightButtons.add(button);
        return button;
    }

    protected void refreshHeader() {
        if (header != null) {
            header.updateCart();
        }
    }
}
