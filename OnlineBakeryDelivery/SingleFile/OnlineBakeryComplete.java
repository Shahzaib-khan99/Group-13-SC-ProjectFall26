import java.awt.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter; 
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.font.TextAttribute;
import java.awt.geom.RoundRectangle2D;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.URL;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class OnlineBakeryComplete {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Database.open();
                Theme.install();
                new LoginScreen().setVisible(true);
            }
        });
    }
}

class Theme {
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

class UI {
    public static Image logoImage() {
        return loadImage("logo_icon.png");
    }

    public static Image officialLogoImage() {
        return loadImage("logo_official.png");
    }

    public static ImageIcon logoIcon(int size) {
        return scaledIcon(logoImage(), size);
    }

    public static ImageIcon officialLogoIcon(int size) {
        return scaledIcon(officialLogoImage(), size);
    }

    private static ImageIcon scaledIcon(Image image, int size) {
        if (image == null) {
            return new ImageIcon();
        }
        return new ImageIcon(image.getScaledInstance(size, size, Image.SCALE_SMOOTH));
    }

    private static final Map<String, ImageIcon> ICONS = new HashMap<String, ImageIcon>();

    public static ImageIcon itemIcon(String itemName, int size) {
        return pictureIcon(fileNameOf(itemName), size);
    }

    public static ImageIcon categoryIcon(String category, int size) {
        return pictureIcon("cat_" + fileNameOf(category), size);
    }

    public static boolean saveItemPicture(File source, String itemName) {
        return savePicture(source, fileNameOf(itemName));
    }

    public static boolean saveCategoryPicture(File source, String categoryName) {
        return savePicture(source, "cat_" + fileNameOf(categoryName));
    }

    public static void copyItemPicture(String fromName, String toName) {
        copyPicture(fileNameOf(fromName), fileNameOf(toName));
    }

    public static void copyCategoryPicture(String fromName, String toName) {
        copyPicture("cat_" + fileNameOf(fromName), "cat_" + fileNameOf(toName));
    }

    public static ImageIcon iconOfFile(File file, int size) {
        try {
            Image image = ImageIO.read(file);
            if (image == null) {
                return null;
            }
            return scaledIcon(image, size);
        } catch (Exception e) {
            return null;
        }
    }

    public static File choosePicture(Component parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a picture (PNG or JPG)");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Pictures (png, jpg, jpeg, gif)",
                "png", "jpg", "jpeg", "gif"));
        if (chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) {
            return chooser.getSelectedFile();
        }
        return null;
    }

    private static File picturesFolder() {
        String[] folders = {"images/items", "../images/items", "../../images/items"};
        for (int i = 0; i < folders.length; i++) {
            File dir = new File(folders[i]);
            if (dir.isDirectory()) {
                return dir;
            }
        }
        return null;
    }

    private static File pictureFile(String fileName) {
        File dir = picturesFolder();
        if (dir == null) {
            return null;
        }
        File file = new File(dir, fileName);
        return file.exists() ? file : null;
    }

    private static boolean savePicture(File source, String fileName) {
        File dir = picturesFolder();
        if (dir == null) {
            return false;
        }
        try {
            Image image = ImageIO.read(source);
            if (image == null) {
                return false;
            }
            java.awt.image.BufferedImage out = new java.awt.image.BufferedImage(256, 256, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = out.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.drawImage(image, 0, 0, 256, 256, null);
            g2.dispose();
            ImageIO.write(out, "png", new File(dir, fileName));
            ICONS.clear();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static void copyPicture(String fromFile, String toFile) {
        File from = pictureFile(fromFile);
        File dir = picturesFolder();
        if (from == null || dir == null || fromFile.equals(toFile)) {
            return;
        }
        try {
            java.nio.file.Files.copy(from.toPath(), new File(dir, toFile).toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            ICONS.clear();
        } catch (Exception e) {
            System.out.println("The picture could not be copied: " + e.getMessage());
        }
    }

    private static String fileNameOf(String name) {
        return name.trim().toLowerCase().replace(' ', '_') + ".png";
    }

    private static ImageIcon pictureIcon(String fileName, int size) {
        String key = fileName + "@" + size;
        if (!ICONS.containsKey(key)) {
            Image image = loadImage("items/" + fileName, false);
            ICONS.put(key, image == null ? null : scaledIcon(image, size));
        }
        return ICONS.get(key);
    }

    private static Image loadImage(String fileName) {
        return loadImage(fileName, true);
    }

    private static Image loadImage(String fileName, boolean report) {
        String[] folders = {"images/", "../images/", "../../images/"};
        for (int i = 0; i < folders.length; i++) {
            File file = new File(folders[i] + fileName);
            if (file.exists()) {
                try {
                    return ImageIO.read(file);
                } catch (Exception e) {
                }
            }
        }
        try {
            URL url = UI.class.getResource("/images/" + fileName);
            if (url != null) {
                return ImageIO.read(url);
            }
        } catch (Exception e) {
        }
        if (report) {
            System.out.println("Logo not found: " + fileName + "  (keep the 'images' folder next to the 'src' folder)");
        }
        return null;
    }

    public static Color mix(Color a, Color b, double amount) {
        int r = (int) (a.getRed() + (b.getRed() - a.getRed()) * amount);
        int g = (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * amount);
        int bl = (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * amount);
        return new Color(r, g, bl);
    }

    public static Color tint(Color c) {
        return mix(c, Color.WHITE, 0.82);
    }

    public static String number(double value) {
        if (value == Math.floor(value)) {
            return String.format(Locale.ENGLISH, "%,.0f", value);
        }
        return String.format(Locale.ENGLISH, "%,.2f", value);
    }

    public static String money(double value) {
        return "Rs. " + number(value);
    }

    public static JLabel label(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(style, size));
        label.setForeground(color);
        return label;
    }

    public static JLabel formLabel(String text) {
        return label(text, Font.BOLD, 12, Theme.TEXT);
    }

    public static JLabel valueLabel(String text) {
        return label(text, Font.BOLD, 13, Theme.TEXT);
    }

    public static JLabel note(String text, int width) {
        return label("<html><body style='width:" + width + "px'>" + text + "</body></html>",
                Font.PLAIN, 11, Theme.HINT);
    }

    public static JPanel panel(LayoutManager layout, Color background) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(background);
        return panel;
    }

    public static JPanel panel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    public static Card card(String title, Color color, LayoutManager layout) {
        return new Card(title, color, layout);
    }

    public static JTextField field() {
        JTextField field = new JTextField();
        field.setFont(Theme.font(Font.PLAIN, 13));
        field.setForeground(Theme.TEXT);
        field.setDisabledTextColor(new Color(95, 75, 68));
        field.setPreferredSize(new Dimension(170, 34));
        markField(field, false);
        return field;
    }

    public static JPasswordField passwordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(Theme.font(Font.PLAIN, 13));
        field.setForeground(Theme.TEXT);
        field.setPreferredSize(new Dimension(170, 34));
        markField(field, false);
        return field;
    }

    public static void markField(JTextField field, boolean bad) {
        Color line = bad ? Theme.ERROR : Theme.BORDER;
        int thickness = bad ? 2 : 1;
        field.setBorder(new CompoundBorder(new LineBorder(line, thickness, true), new EmptyBorder(4, 8, 4, 8)));
    }

    public static JComboBox<String> combo(String... options) {
        JComboBox<String> box = new JComboBox<String>(options);
        box.setFont(Theme.font(Font.PLAIN, 13));
        box.setForeground(Theme.TEXT);
        box.setBackground(Color.WHITE);
        box.setPreferredSize(new Dimension(170, 34));
        return box;
    }

    public static JSpinner spinner() {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        spinner.setFont(Theme.font(Font.BOLD, 13));
        spinner.setPreferredSize(new Dimension(80, 34));
        return spinner;
    }

    public static void onChange(JTextField field, final Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { action.run(); }
            public void removeUpdate(DocumentEvent e) { action.run(); }
            public void changedUpdate(DocumentEvent e) { action.run(); }
        });
    }

    public static void put(JPanel panel, JComponent component, int x, int y, int w, double weight) {
        panel.add(component, new GridBagConstraints(x, y, w, 1, weight, 0, GridBagConstraints.WEST,
                GridBagConstraints.HORIZONTAL, new Insets(5, 4, 5, 4), 0, 0));
    }

    public static void addRow(JPanel panel, int row, String text, JComponent component) {
        put(panel, formLabel(text), 0, row, 1, 0.4);
        put(panel, component, 1, row, 1, 0.6);
    }

    public static JButton button(String text, Color color) {
        return makeButton(text, color, 40, 12);
    }

    public static JButton smallButton(String text, Color color) {
        return makeButton(text, color, 32, 11);
    }

    private static JButton makeButton(String text, final Color color, final int height, int fontSize) {
        final JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = color;
                if (!isEnabled()) {
                    base = new Color(205, 195, 190);
                } else if (getModel().isPressed()) {
                    base = mix(color, Color.BLACK, 0.30);
                } else if (getModel().isRollover()) {
                    base = mix(color, Color.BLACK, 0.15);
                }
                g2.setPaint(new GradientPaint(0, 0, mix(base, Color.WHITE, 0.18), 0, getHeight(), base));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            public Dimension getPreferredSize() {
                int textWidth = getFontMetrics(getFont()).stringWidth(getText());
                return new Dimension(textWidth + 36, height);
            }
        };
        button.setFont(Theme.font(Font.BOLD, fontSize));
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static DefaultTableModel tableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable table(DefaultTableModel model, final Color color) {
        JTable table = new JTable(model);
        table.setFont(Theme.font(Font.PLAIN, 12));

        table.setRowHeight(hasItemColumn(model) ? 42 : 30);
        table.setShowVerticalLines(false);
        table.setGridColor(Theme.LINE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(100, 34));

        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                    boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, false, false, row, column);
                setOpaque(true);
                setBackground(color);
                setForeground(Color.WHITE);
                setFont(Theme.font(Font.BOLD, 12));
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });

        DefaultTableCellRenderer cells = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                    boolean focus, int row, int column) {
                String text = (value instanceof Double) ? number((Double) value) : String.valueOf(value);
                super.getTableCellRendererComponent(t, text, selected, false, row, column);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                setToolTipText(text);
                setFont(Theme.font(Font.PLAIN, 12));
                setForeground(Theme.TEXT);
                if (t.getColumnName(column).equals("Item Name")) {
                    setIcon(itemIcon(text, 32));
                    setIconTextGap(10);
                } else if (t.getColumnName(column).equals("Category Name")) {
                    setIcon(categoryIcon(text, 32));
                    setIconTextGap(10);
                } else {
                    setIcon(null);
                }
                if (selected) {
                    setBackground(tint(color));
                } else {
                    setBackground(row % 2 == 0 ? Color.WHITE : Theme.STRIPE);
                }
                if (text.equals("Out of Stock")) {
                    setForeground(Theme.ERROR);
                    setFont(Theme.font(Font.BOLD, 12));
                } else if (text.equals("Available")) {
                    setForeground(Theme.SUCCESS);
                    setFont(Theme.font(Font.BOLD, 12));
                }
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, cells);
        return table;
    }

    private static boolean hasItemColumn(DefaultTableModel model) {
        for (int i = 0; i < model.getColumnCount(); i++) {
            if (model.getColumnName(i).equals("Item Name") || model.getColumnName(i).equals("Category Name")) {
                return true;
            }
        }
        return false;
    }

    public static JScrollPane scroll(JComponent component) {
        JScrollPane scroll = new JScrollPane(component);
        scroll.setBorder(new LineBorder(Theme.LINE, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Online Bakery", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void infoWithPicture(Component parent, String message, Icon picture) {
        JOptionPane.showMessageDialog(parent, message, "Online Bakery", JOptionPane.INFORMATION_MESSAGE, picture);
    }

    public static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Online Bakery", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        int answer = JOptionPane.showConfirmDialog(parent, message, "Online Bakery",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return answer == JOptionPane.YES_OPTION;
    }
}

class Card extends JPanel {
    private static final long serialVersionUID = 1L;

    private Color color;

    public Card(String title, Color color, LayoutManager layout) {
        super(layout);
        this.color = color;
        setOpaque(false);

        if (title == null || title.isEmpty()) {
            setBorder(new CompoundBorder(new EmptyBorder(0, 0, 3, 3), new EmptyBorder(14, 14, 14, 14)));
        } else {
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

        g2.setColor(new Color(90, 50, 30, 28));
        g2.fillRoundRect(1, 2, w, h, 16, 16);

        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, w, h, 16, 16);

        g2.setClip(new RoundRectangle2D.Float(0, 0, w, h, 16, 16));
        g2.setColor(color);
        g2.fillRect(0, 0, w, 5);
        g2.setClip(null);

        g2.setColor(Theme.LINE);
        g2.drawRoundRect(0, 0, w, h, 16, 16);
        g2.dispose();
    }
}

class BaseScreen extends JFrame {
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

class HeaderPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private Color color;
    private JLabel cartLabel;

    public HeaderPanel(String title, Color color) {
        this.color = color;
        setLayout(new BorderLayout(14, 0));
        setBorder(new EmptyBorder(10, 18, 14, 18));
        setPreferredSize(new Dimension(100, 92));

        JLabel logo = new JLabel(UI.logoIcon(66));
        add(logo, BorderLayout.WEST);

        JLabel brand = UI.label("ONLINE BAKERY", Font.BOLD, 12, new Color(255, 236, 200));
        Map<TextAttribute, Object> spacing = new HashMap<TextAttribute, Object>();
        spacing.put(TextAttribute.TRACKING, 0.2);
        brand.setFont(brand.getFont().deriveFont(spacing));

        JLabel heading = UI.label(title, Font.BOLD, 26, Color.WHITE);

        JPanel texts = new JPanel(new GridLayout(2, 1, 0, 0));
        texts.setOpaque(false);
        texts.add(brand);
        texts.add(heading);
        add(texts, BorderLayout.CENTER);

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

        JPanel right = new JPanel(new GridBagLayout());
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

    public void updateCart() {
        if (Session.admin) {
            cartLabel.setText("Administrator panel");
            return;
        }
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

        g2.setPaint(new GradientPaint(0, 0, UI.mix(color, Color.BLACK, 0.28), w, h, UI.mix(color, Color.WHITE, 0.12)));
        g2.fillRect(0, 0, w, h);

        g2.setColor(new Color(255, 255, 255, 28));
        g2.fillOval(w - 220, -90, 260, 260);
        g2.setColor(new Color(255, 255, 255, 18));
        g2.fillOval(w - 420, 20, 180, 180);
        g2.fillOval(w / 2 - 60, -70, 120, 120);

        g2.setColor(Theme.GOLD);
        g2.fillRect(0, h - 4, w, 4);
        g2.dispose();
    }
}

class StepBar extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final String[] STEPS = {
        "Browse Menu", "Select Items", "Delivery Area", "Place Order", "Payment", "Delivery"
    };

    private int current;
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

            if (previousEnd >= 0) {
                g2.setColor(number <= current ? color : Theme.LINE);
                g2.fillRect(previousEnd + 8, centerY - 1, start - previousEnd - 16, 2);
            }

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

            g2.setFont(font);
            g2.setColor(now ? color : (done ? Theme.TEXT : Theme.HINT));
            g2.drawString(STEPS[i], start + circle + 8, centerY + 4);

            previousEnd = start + itemWidth;
        }

        g2.setColor(Theme.LINE);
        g2.fillRect(0, getHeight() - 1, getWidth(), 1);
        g2.dispose();
    }
}

class AppMenuBar extends JMenuBar {
    private static final long serialVersionUID = 1L;
    private JFrame frame;

    public AppMenuBar(JFrame frame, Color color) {
        this.frame = frame;
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE));

        if (Session.admin) {
            JMenu adminFile = menu("File", color);
            item(adminFile, "Admin Home", "ctrl H", e -> Navigator.showAdminHome(frame));
            adminFile.addSeparator();
            item(adminFile, "Log Out", "ctrl L", e -> Navigator.logout(frame));
            item(adminFile, "Exit", "ctrl Q", e -> exitProgram());

            JMenu manage = menu("Manage", color);
            item(manage, "Categories", null, e -> Navigator.showAdminCategories(frame));
            item(manage, "Items", null, e -> Navigator.showAdminItems(frame));

            JMenu adminHelp = menu("Help", color);
            item(adminHelp, "How to Manage", null, e -> showHowToManage(frame));
            item(adminHelp, "About Online Bakery", null, e -> showAbout());
            return;
        }

        JMenu file = menu("File", color);
        item(file, "Home", "ctrl H", e -> Navigator.showHome(frame));
        item(file, "New Order", "ctrl N", e -> Navigator.startNewOrder(frame));
        file.addSeparator();
        item(file, "Log Out", "ctrl L", e -> Navigator.logout(frame));
        item(file, "Exit", "ctrl Q", e -> exitProgram());

        JMenu order = menu("Order", color);
        item(order, "1.  View Categories and Items", null, e -> Navigator.showCategories(frame));
        item(order, "2.  Select Items", null, e -> Navigator.showSelectItems(frame));
        item(order, "3.  Select Delivery Area", null, e -> Navigator.showDeliveryArea(frame));
        item(order, "4.  Place Order", null, e -> Navigator.showPlaceOrder(frame));
        item(order, "4.  Book Order (for later)", null, e -> Navigator.showBookOrder(frame));
        item(order, "5.  Make Payment", null, e -> Navigator.showPayment(frame));

        JMenu staff = menu("Staff", color);
        item(staff, "6.  Deliver Order", null, e -> Navigator.showDeliverOrder(frame));

        JMenu help = menu("Help", color);
        item(help, "How to Order", null, e -> showHowToOrder(frame));
        item(help, "About Online Bakery", null, e -> showAbout());
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(getBackground());
        g.fillRect(0, 0, getWidth(), getHeight());
    }

    private JMenu menu(String text, Color color) {
        JMenu menu = new JMenu(text);
        menu.setFont(Theme.font(Font.BOLD, 13));
        menu.setForeground(color);
        add(menu);
        return menu;
    }

    private void item(JMenu menu, String text, String shortcut, ActionListener action) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(Theme.font(Font.PLAIN, 13));
        if (shortcut != null) {
            item.setAccelerator(KeyStroke.getKeyStroke(shortcut));
        }
        item.addActionListener(action);
        menu.add(item);
    }

    public static void exitProgram() {
        if (UI.confirm(null, "Do you want to exit Online Bakery?")) {
            System.exit(0);
        }
    }

    public static void showHowToOrder(Component parent) {
        UI.info(parent, "How to order:\n\n"
                + "1.  View Categories and Items - look at the bakery items.\n"
                + "2.  Select Items - choose the items and the quantity.\n"
                + "3.  Select Delivery Area - choose your area and enter your address.\n"
                + "4.  Place Order - enter your details and choose the delivery time\n"
                + "     (or Book Order to get the order on a later day).\n"
                + "5.  Make Payment - pay for the order.\n"
                + "6.  Deliver Order - the salesman delivers the order.");
    }

    public static void showHowToManage(Component parent) {
        UI.info(parent, "How to manage the bakery:\n\n"
                + "1.  Categories - add a new category, rename it or delete it.\n"
                + "2.  Items - add a new item, change its details or delete it.\n"
                + "3.  Every change is saved in the database and the customers\n"
                + "     see it at once on their screens.");
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(frame,
                "Online Bakery\nOrdering and delivery system for an Islamabad bakery.\n\n"
                        + "CS 322 Software Construction - Week 11 Lab",
                "About Online Bakery", JOptionPane.INFORMATION_MESSAGE, UI.logoIcon(80));
    }
}

class TileButton extends JButton {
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

        Color base = color;
        if (getModel().isPressed()) {
            base = UI.mix(color, Color.BLACK, 0.30);
        } else if (getModel().isRollover()) {
            base = UI.mix(color, Color.BLACK, 0.14);
        }
        g2.setPaint(new GradientPaint(0, 0, UI.mix(base, Color.WHITE, 0.14), w, h, UI.mix(base, Color.BLACK, 0.12)));
        g2.fillRoundRect(0, 0, w, h, 20, 20);

        g2.setFont(Theme.font(Font.BOLD, 62));
        g2.setColor(new Color(255, 255, 255, 55));
        int numberWidth = g2.getFontMetrics().stringWidth(number);
        g2.drawString(number, w - numberWidth - 16, h - 14);

        g2.setColor(Color.WHITE);
        g2.setFont(Theme.font(Font.BOLD, 17));
        g2.drawString(title, 20, h / 2 - 2);
        g2.setColor(new Color(255, 255, 255, 225));
        g2.setFont(Theme.font(Font.PLAIN, 12));
        g2.drawString(description, 20, h / 2 + 20);
        g2.dispose();
    }
}

class OrderSummaryCard extends Card {
    private static final long serialVersionUID = 1L;

    public OrderSummaryCard(Color color) {
        super("ORDER SUMMARY", color, new BorderLayout(0, 8));
        setPreferredSize(new Dimension(440, 100));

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

        JPanel totals = UI.panel(new GridBagLayout());
        UI.addRow(totals, 0, "Items Total:", UI.valueLabel(UI.money(OrderData.itemsTotal())));
        UI.addRow(totals, 1, "Delivery Area:", UI.valueLabel(OrderData.area));
        UI.addRow(totals, 2, "Delivery Charges:", UI.valueLabel(UI.money(OrderData.deliveryCharges)));
        UI.addRow(totals, 3, "Total Amount:", UI.label(UI.money(OrderData.orderTotal()), Font.BOLD, 17, color));

        add(UI.scroll(table), BorderLayout.CENTER);
        add(totals, BorderLayout.SOUTH);
    }
}

class SignUpCard extends Card {
    private static final long serialVersionUID = 1L;

    private JRadioButton customerRadio = new JRadioButton("Customer", true);
    private JRadioButton adminRadio = new JRadioButton("Admin");
    private JTextField nameField = UI.field();
    private JTextField userField = UI.field();
    private JPasswordField passwordField = UI.passwordField();
    private JPasswordField againField = UI.passwordField();
    private JCheckBox showPassword = new JCheckBox("Show passwords");
    private JLabel messageLabel = UI.label(" ", Font.BOLD, 12, Theme.ERROR);

    private Runnable goBack;
    private BiConsumer<Boolean, String> created;

    public SignUpCard(Color color, Runnable goBack, BiConsumer<Boolean, String> created) {
        super("", color, new GridBagLayout());
        this.goBack = goBack;
        this.created = created;
        setPreferredSize(new Dimension(410, 560));

        ButtonGroup roles = new ButtonGroup();
        roles.add(customerRadio);
        roles.add(adminRadio);
        styleRadio(customerRadio);
        styleRadio(adminRadio);
        JPanel roleRow = UI.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        roleRow.add(customerRadio);
        roleRow.add(Box.createHorizontalStrut(14));
        roleRow.add(adminRadio);

        showPassword.setFont(Theme.font(Font.PLAIN, 12));
        showPassword.setForeground(Theme.TEXT);
        showPassword.setOpaque(false);
        showPassword.setFocusPainted(false);
        showPassword.addActionListener(e -> showOrHide());

        UI.onChange(nameField, () -> inputChanged());
        UI.onChange(userField, () -> inputChanged());
        UI.onChange(passwordField, () -> inputChanged());
        UI.onChange(againField, () -> inputChanged());
        nameField.setToolTipText("Example: Ali Khan");
        userField.setToolTipText("3 to 20 letters, numbers or _");
        passwordField.setToolTipText("6 to 30 characters");

        JButton createButton = UI.button("CREATE ACCOUNT", color);
        createButton.setFont(Theme.font(Font.BOLD, 14));
        createButton.addActionListener(e -> createAccount());
        JButton backButton = UI.smallButton("BACK TO LOGIN", Theme.SECONDARY);
        backButton.addActionListener(e -> {
            clear();
            SignUpCard.this.goBack.run();
        });

        messageLabel.setPreferredSize(new Dimension(330, 34));
        Dimension size = new Dimension(330, 38);
        nameField.setPreferredSize(size);
        userField.setPreferredSize(size);
        passwordField.setPreferredSize(size);
        againField.setPreferredSize(size);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        int row = 0;
        c.gridy = row++;
        c.insets = new Insets(8, 24, 0, 24);
        add(UI.label("Create Account", Font.BOLD, 26, Theme.TEXT), c);
        c.gridy = row++;
        c.insets = new Insets(2, 24, 10, 24);
        add(UI.label("Sign up as a customer or as an admin.", Font.PLAIN, 13, Theme.HINT), c);

        c.gridy = row++;
        c.insets = new Insets(0, 24, 4, 24);
        add(UI.formLabel("Sign up as"), c);
        c.gridy = row++;
        c.insets = new Insets(0, 20, 8, 24);
        add(roleRow, c);

        c.gridy = row++;
        c.insets = new Insets(0, 24, 3, 24);
        add(UI.formLabel("Full Name"), c);
        c.gridy = row++;
        c.insets = new Insets(0, 24, 8, 24);
        add(nameField, c);

        c.gridy = row++;
        c.insets = new Insets(0, 24, 3, 24);
        add(UI.formLabel("Username"), c);
        c.gridy = row++;
        c.insets = new Insets(0, 24, 8, 24);
        add(userField, c);

        c.gridy = row++;
        c.insets = new Insets(0, 24, 3, 24);
        add(UI.formLabel("Password"), c);
        c.gridy = row++;
        c.insets = new Insets(0, 24, 8, 24);
        add(passwordField, c);

        c.gridy = row++;
        c.insets = new Insets(0, 24, 3, 24);
        add(UI.formLabel("Confirm Password"), c);
        c.gridy = row++;
        c.insets = new Insets(0, 24, 2, 24);
        add(againField, c);

        c.gridy = row++;
        c.insets = new Insets(0, 20, 2, 24);
        add(showPassword, c);

        c.gridy = row++;
        c.insets = new Insets(0, 24, 6, 24);
        add(messageLabel, c);

        c.gridy = row++;
        c.insets = new Insets(0, 24, 10, 24);
        c.ipady = 6;
        add(createButton, c);
        c.ipady = 0;

        JPanel backRow = UI.panel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        backRow.add(backButton);
        c.gridy = row++;
        c.insets = new Insets(0, 24, 0, 24);
        add(backRow, c);
    }

    private void styleRadio(JRadioButton radio) {
        radio.setFont(Theme.font(Font.BOLD, 12));
        radio.setForeground(Theme.TEXT);
        radio.setOpaque(false);
        radio.setFocusPainted(false);
    }

    private void showOrHide() {
        char echo = showPassword.isSelected() ? (char) 0 : '\u2022';
        passwordField.setEchoChar(echo);
        againField.setEchoChar(echo);
    }

    private void inputChanged() {
        UI.markField(nameField, false);
        UI.markField(userField, false);
        UI.markField(passwordField, false);
        UI.markField(againField, false);
        say(" ", Theme.ERROR);
    }

    private void createAccount() {
        String name = nameField.getText().trim();
        String user = userField.getText().trim();
        String password = new String(passwordField.getPassword());
        String again = new String(againField.getPassword());

        JTextField badField = nameField;
        String error = Checks.fullName(name);
        if (error == null) {
            badField = userField;
            error = Checks.username(user);
        }
        if (error == null) {
            badField = passwordField;
            error = Checks.password(password);
        }
        if (error == null) {
            badField = againField;
            error = Checks.confirmPassword(password, again);
        }
        if (error != null) {
            UI.markField(badField, true);
            badField.requestFocusInWindow();
            say(error, Theme.ERROR);
            return;
        }

        boolean admin = adminRadio.isSelected();
        error = OrderController.signUp(admin, user, password, name);
        if (error != null) {
            UI.markField(userField, true);
            userField.requestFocusInWindow();
            say(error, Theme.ERROR);
            return;
        }
        String username = user.toLowerCase();
        clear();
        created.accept(admin, username);
    }

    private void clear() {
        nameField.setText("");
        userField.setText("");
        passwordField.setText("");
        againField.setText("");
        showPassword.setSelected(false);
        showOrHide();
        customerRadio.setSelected(true);
        say(" ", Theme.ERROR);
    }

    private void say(String text, Color textColor) {
        messageLabel.setText("<html><body style='width:320px'>" + text + "</body></html>");
        messageLabel.setForeground(textColor);
    }
}

class Navigator {
    public static void showLogin(JFrame from) {
        open(from, new LoginScreen());
    }

    public static void logout(JFrame from) {
        String text = "Do you want to log out?";
        if (OrderData.hasItems() || OrderData.hasOrder()) {
            text = text + "\nYour current order will be cleared.";
        }
        if (!UI.confirm(from, text)) {
            return;
        }
        OrderData.clear();
        Session.logout();
        showLogin(from);
    }

    public static void showHome(JFrame from) {
        open(from, new HomeScreen());
    }

    public static void showAdminHome(JFrame from) {
        open(from, new AdminHomeScreen());
    }

    public static void showAdminCategories(JFrame from) {
        open(from, new AdminCategoriesScreen());
    }

    public static void showAdminItems(JFrame from) {
        open(from, new AdminItemsScreen());
    }

    public static void showCategories(JFrame from) {
        open(from, new ViewCategoriesItemsScreen());
    }

    public static void showSelectItems(JFrame from) {
        if (isLocked(from)) {
            return;
        }
        open(from, new SelectItemsScreen());
    }

    public static void showDeliveryArea(JFrame from) {
        if (isLocked(from)) {
            return;
        }
        if (!OrderData.hasItems()) {
            UI.warn(from, "Your order list is empty.\nPlease select items first.");
            showSelectItems(from);
            return;
        }
        open(from, new SelectDeliveryAreaScreen());
    }

    public static void showPlaceOrder(JFrame from) {
        if (isLocked(from) || !itemsAndAreaAreReady(from)) {
            return;
        }
        open(from, new PlaceOrderScreen());
    }

    public static void showBookOrder(JFrame from) {
        if (isLocked(from) || !itemsAndAreaAreReady(from)) {
            return;
        }
        open(from, new BookOrderScreen());
    }

    public static void showPayment(JFrame from) {
        if (!OrderData.hasOrder()) {
            UI.warn(from, "Please place or book your order first.\nThe payment is made after the order.");
            showPlaceOrder(from);
            return;
        }
        open(from, new PaymentScreen());
    }

    public static void showDeliverOrder(JFrame from) {
        open(from, new DeliverOrderScreen());
    }

    public static void startNewOrder(JFrame from) {
        if ((OrderData.hasItems() || OrderData.hasOrder())
                && !UI.confirm(from, "Do you want to start a new order?\nThe current order will be cleared.")) {
            return;
        }
        OrderData.clear();
        showCategories(from);
    }

    private static boolean isLocked(JFrame from) {
        if (OrderData.hasOrder()) {
            UI.info(from, "Order " + OrderData.orderId + " is already " + OrderData.orderStatus.toLowerCase() + ".\n"
                    + "To make another order use:  File > New Order");
            return true;
        }
        return false;
    }

    private static boolean itemsAndAreaAreReady(JFrame from) {
        if (!OrderData.hasItems()) {
            UI.warn(from, "Your order list is empty.\nPlease select items first.");
            showSelectItems(from);
            return false;
        }
        if (!OrderData.hasArea()) {
            UI.warn(from, "Please select a valid delivery area first.");
            showDeliveryArea(from);
            return false;
        }
        return true;
    }

    private static void open(JFrame from, JFrame next) {
        if (!Session.loggedIn && !(next instanceof LoginScreen)) {
            next.dispose();
            next = new LoginScreen();
        }
        if (Session.loggedIn && !(next instanceof LoginScreen)) {
            boolean adminScreen = next instanceof AdminHomeScreen || next instanceof AdminCategoriesScreen
                    || next instanceof AdminItemsScreen;
            if (Session.admin && !adminScreen) {
                next.dispose();
                next = new AdminHomeScreen();
            } else if (!Session.admin && adminScreen) {
                next.dispose();
                next = new HomeScreen();
            }
        }
        if (from != null && from.getClass() == next.getClass()) {
            next.dispose();
            return;
        }
        if (from != null) {
            next.setBounds(from.getBounds());
            next.setExtendedState(from.getExtendedState());
        }
        next.setVisible(true);
        if (from != null) {
            from.dispose();
        }
    }
}

class Session {
    public static boolean loggedIn = false;
    public static String username = "";
    public static String fullName = "";
    public static boolean admin = false;

    public static boolean login(String user, String password) {
        return login(user, password, false);
    }

    public static boolean login(String user, String password, boolean asAdmin) {
        String name = OrderController.checkLogin(user, password, asAdmin);
        if (name == null) {
            return false;
        }
        loggedIn = true;
        username = user.toLowerCase();
        fullName = name;
        admin = asAdmin;
        return true;
    }

    public static void logout() {
        loggedIn = false;
        username = "";
        fullName = "";
        admin = false;
    }

    public static String demoUsername() {
        return "customer";
    }

    public static String demoPassword() {
        return "bakery123";
    }

    public static String demoAdminUsername() {
        return "admin";
    }

    public static String demoAdminPassword() {
        return "admin123";
    }
}

class Checks {
    public static String search(String value) {
        if (value.length() > 40 || !value.matches("[\\p{L}\\p{N} '\\-]*")) {
            return "Invalid search. Use letters, numbers or spaces only (maximum 40 characters).";
        }
        return null;
    }

    public static String name(String value) {
        if (value.isEmpty()) {
            return "Customer name is missing. Please enter it.";
        }
        if (!value.matches("[\\p{L} .'\\-]{3,40}") || !value.matches(".*\\p{L}.*\\p{L}.*")) {
            return "Customer name is not correct. Use 3 to 40 letters (example: Ali Khan).";
        }
        return null;
    }

    public static String phone(String value) {
        if (value.isEmpty()) {
            return "Phone number is missing. Please enter it.";
        }
        String digits = value.replaceAll("[\\s-]", "");
        if (!digits.matches("03\\d{9}|\\+923\\d{9}|051\\d{7}")) {
            return "Phone number is not correct. Use 03XX-XXXXXXX (example: 0312-3456789).";
        }
        return null;
    }

    public static String house(String value) {
        if (value.isEmpty()) {
            return "House number is missing. Please enter it.";
        }
        if (!value.matches("[A-Za-z0-9/\\-]{1,10}") || !value.matches(".*\\d.*")) {
            return "House number is not correct. Use digits, letters, - or / (example: 12 or 12-B).";
        }
        return null;
    }

    public static String street(String value) {
        if (value.isEmpty()) {
            return "Street is missing. Please enter it.";
        }
        if (!value.matches("[\\p{L}\\p{N} .'/\\-]{3,40}") || !value.matches(".*\\p{L}.*")) {
            return "Street is not correct. Use 3 to 40 letters, numbers or spaces (example: Street 5).";
        }
        return null;
    }

    public static String city(String value) {
        if (value.isEmpty()) {
            return "City is missing. Please enter it.";
        }
        if (!value.equalsIgnoreCase("Islamabad")) {
            return "City is not correct. The bakery delivers only in Islamabad.";
        }
        return null;
    }

    public static String paymentDetails(String method, String value) {
        if (value.isEmpty()) {
            return "Payment details are missing. Please enter them.";
        }
        String clean = value.replaceAll("[\\s-]", "");
        if (method.equals("Credit Card") || method.equals("Debit Card")) {
            if (!clean.matches("\\d{16}")) {
                return "Card number is not correct. Enter 16 digits (example: 4111 1111 1111 1111).";
            }
        } else if (method.equals("JazzCash") || method.equals("EasyPaisa")) {
            if (!clean.matches("03\\d{9}|\\+923\\d{9}")) {
                return "Mobile account number is not correct. Use 03XX-XXXXXXX (example: 0300-1234567).";
            }
        } else if (method.equals("Bank Transfer")) {
            if (!clean.matches("[A-Za-z0-9]{10,24}")) {
                return "Account number is not correct. Use 10 to 24 letters or digits.";
            }
        }
        return null;
    }

    public static String paymentHint(String method) {
        if (method.equals("Credit Card") || method.equals("Debit Card")) {
            return "Enter your 16 digit card number.";
        } else if (method.equals("JazzCash") || method.equals("EasyPaisa")) {
            return "Enter your mobile account number (03XX-XXXXXXX).";
        } else if (method.equals("Bank Transfer")) {
            return "Enter your bank account number (10 to 24 letters or digits).";
        }
        return "First choose a payment method.";
    }

    public static String username(String value) {
        if (value.isEmpty()) {
            return "Username is missing. Please enter it.";
        }
        if (!value.matches("[A-Za-z0-9_]{3,20}")) {
            return "Username is not correct. Use 3 to 20 letters, numbers or _ (example: customer).";
        }
        return null;
    }

    public static String password(String value) {
        if (value.isEmpty()) {
            return "Password is missing. Please enter it.";
        }
        if (value.length() < 6 || value.length() > 30) {
            return "Password is not correct. It has 6 to 30 characters.";
        }
        return null;
    }

    public static String fullName(String value) {
        if (value.isEmpty()) {
            return "Full name is missing. Please enter it.";
        }
        if (!value.matches("[\\p{L} .'\\-]{3,40}") || !value.matches(".*\\p{L}.*\\p{L}.*")) {
            return "Full name is not correct. Use 3 to 40 letters (example: Ali Khan).";
        }
        return null;
    }

    public static String confirmPassword(String password, String again) {
        if (again.isEmpty()) {
            return "Please enter the password again to confirm it.";
        }
        if (!password.equals(again)) {
            return "The two passwords are not the same.";
        }
        return null;
    }

    public static String categoryName(String value) {
        if (value.isEmpty()) {
            return "Category name is missing. Please enter it.";
        }
        if (!value.matches("[\\p{L}][\\p{L} &'\\-]{1,29}")) {
            return "Category name is not correct. Use 2 to 30 letters (example: Cakes).";
        }
        return null;
    }

    public static String itemName(String value) {
        if (value.isEmpty()) {
            return "Item name is missing. Please enter it.";
        }
        if (!value.matches("[\\p{L}\\p{N} '\\-]{3,40}") || !value.matches(".*\\p{L}.*")) {
            return "Item name is not correct. Use 3 to 40 letters, numbers or spaces (example: Chocolate Cake).";
        }
        return null;
    }

    public static String description(String value) {
        if (value.isEmpty()) {
            return "Description is missing. Please enter it.";
        }
        if (value.length() > 120) {
            return "Description is too long. Use at most 120 characters.";
        }
        return null;
    }

    public static String price(String value) {
        if (value.isEmpty()) {
            return "Price is missing. Please enter it.";
        }
        if (!value.matches("\\d{1,7}(\\.\\d{1,2})?")) {
            return "Price is not correct. Use a number like 250 or 1499.50.";
        }
        if (Double.parseDouble(value) <= 0) {
            return "Price must be more than 0.";
        }
        return null;
    }
}

class Table {
    public final String name;
    public final String[] columns;
    private final File file;
    private final ArrayList<String[]> rows = new ArrayList<String[]>();
    private boolean autoSave = true;

    public Table(String name, String[] columns, File folder) {
        this.name = name;
        this.columns = columns;
        this.file = (folder == null) ? null : new File(folder, name + ".txt");
        load();
    }

    public int insert(String... values) {
        if (values.length != columns.length - 1) {
            throw new IllegalArgumentException("Table " + name + " needs " + (columns.length - 1) + " values");
        }
        int id = nextId();
        String[] row = new String[columns.length];
        row[0] = String.valueOf(id);
        for (int i = 0; i < values.length; i++) {
            row[i + 1] = values[i] == null ? "" : values[i];
        }
        rows.add(row);
        if (autoSave) {
            save();
        }
        return id;
    }

    public boolean update(int id, String column, String value) {
        String[] row = findById(id);
        if (row == null) {
            return false;
        }
        row[columnIndex(column)] = value;
        if (autoSave) {
            save();
        }
        return true;
    }

    public boolean delete(int id) {
        String[] row = findById(id);
        if (row == null) {
            return false;
        }
        rows.remove(row);
        if (autoSave) {
            save();
        }
        return true;
    }

    public void setAutoSave(boolean on) {
        autoSave = on;
    }

    public int count() {
        return rows.size();
    }

    public int nextId() {
        int max = 0;
        for (int i = 0; i < rows.size(); i++) {
            max = Math.max(max, Integer.parseInt(rows.get(i)[0]));
        }
        return max + 1;
    }

    public ArrayList<String[]> all() {
        return new ArrayList<String[]>(rows);
    }

    public String[] findById(int id) {
        String key = String.valueOf(id);
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i)[0].equals(key)) {
                return rows.get(i);
            }
        }
        return null;
    }

    public ArrayList<String[]> findAll(String column, String value) {
        int index = columnIndex(column);
        ArrayList<String[]> found = new ArrayList<String[]>();
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i)[index].equals(value)) {
                found.add(rows.get(i));
            }
        }
        return found;
    }

    public String[] findFirst(String column, String value) {
        ArrayList<String[]> found = findAll(column, value);
        return found.isEmpty() ? null : found.get(0);
    }

    public String get(String[] row, String column) {
        return row[columnIndex(column)];
    }

    private int columnIndex(String column) {
        for (int i = 0; i < columns.length; i++) {
            if (columns[i].equals(column)) {
                return i;
            }
        }
        throw new IllegalArgumentException("Table " + name + " has no column " + column);
    }

    private void load() {
        if (file == null || !file.exists()) {
            return;
        }
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
            try {
                String line = in.readLine();
                while ((line = in.readLine()) != null) {
                    if (line.isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split("\\|", -1);
                    if (parts.length == columns.length) {
                        for (int i = 0; i < parts.length; i++) {
                            parts[i] = decode(parts[i]);
                        }
                        rows.add(parts);
                    }
                }
            } finally {
                in.close();
            }
        } catch (IOException e) {
            System.out.println("Table " + name + " could not be read: " + e.getMessage());
        }
    }

    public void save() {
        if (file == null) {
            return;
        }
        try {
            PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), "UTF-8"));
            try {
                out.println(join(columns));
                for (int i = 0; i < rows.size(); i++) {
                    String[] encoded = new String[columns.length];
                    for (int j = 0; j < encoded.length; j++) {
                        encoded[j] = encode(rows.get(i)[j]);
                    }
                    out.println(join(encoded));
                }
            } finally {
                out.close();
            }
        } catch (IOException e) {
            System.out.println("Table " + name + " could not be saved: " + e.getMessage());
        }
    }

    private static String join(String[] parts) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                text.append('|');
            }
            text.append(parts[i]);
        }
        return text.toString();
    }

    private static String encode(String value) {
        return value.replace("\\", "\\\\").replace("|", "\\p").replace("\r", "").replace("\n", "\\n");
    }

    private static String decode(String value) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                char next = value.charAt(++i);
                text.append(next == 'p' ? '|' : next == 'n' ? '\n' : next);
            } else {
                text.append(c);
            }
        }
        return text.toString();
    }
}

class Database {
    public static Table users;
    public static Table admins;
    public static Table categories;
    public static Table items;
    public static Table areas;
    public static Table orders;
    public static Table orderItems;
    public static Table payments;
    public static Table deliveries;

    private static boolean opened = false;
    private static File folder = null;

    private static final String[][] ADMINS = {
        {"admin", "admin123", "Bakery Admin"}
    };

    private static final String[][] USERS = {
        {"customer", "bakery123", "Ali Khan"},
        {"shahzaib", "cs322lab", "Shahzaib Khan"},
        {"staff", "staff123", "Ahmed Khan"}
    };

    public static void open() {
        if (opened) {
            return;
        }
        opened = true;
        folder = findFolder();

        users = new Table("users", new String[]{"user_id", "username", "password_hash", "full_name"}, folder);
        admins = new Table("admins", new String[]{"admin_id", "username", "password_hash", "full_name", "created_at"}, folder);
        categories = new Table("categories", new String[]{"category_id", "category_name"}, folder);
        items = new Table("items", new String[]{"item_id", "category_id", "item_name", "description", "price", "available"}, folder);
        areas = new Table("areas", new String[]{"area_id", "area_name", "zone", "delivery_charge", "served"}, folder);
        orders = new Table("orders", new String[]{"order_id", "order_no", "username", "customer_name", "phone", "house",
            "street", "city", "area", "order_type", "order_status", "delivery_when", "items_total",
            "delivery_charges", "discount", "final_amount", "created_at"}, folder);
        orderItems = new Table("order_items", new String[]{"order_item_id", "order_id", "item_name", "unit_price", "quantity", "subtotal"}, folder);
        payments = new Table("payments", new String[]{"payment_id", "payment_no", "order_id", "method", "details",
            "amount", "status", "receipt_no", "salesman", "paid_at"}, folder);
        deliveries = new Table("deliveries", new String[]{"delivery_id", "order_id", "delivery_status", "changed_at"}, folder);

        fillFirstTime();
        loadMenu();
    }

    public static File folder() {
        return folder;
    }

    private static File findFolder() {
        String[] places = {"database", "../database", "../../database"};
        for (int i = 0; i < places.length; i++) {
            File dir = new File(places[i]);
            if (dir.isDirectory()) {
                return dir;
            }
        }
        File dir = new File("database");
        if (dir.mkdirs() && dir.canWrite()) {
            return dir;
        }
        System.out.println("The folder 'database' cannot be used. The data will not be saved after the program is closed.");
        return null;
    }

    private static void fillFirstTime() {
        if (users.count() == 0) {
            users.setAutoSave(false);
            for (int i = 0; i < USERS.length; i++) {
                users.insert(USERS[i][0], OrderController.hash(USERS[i][1]), USERS[i][2]);
            }
            users.save();
            users.setAutoSave(true);
        }
        if (admins.count() == 0) {
            admins.setAutoSave(false);
            for (int i = 0; i < ADMINS.length; i++) {
                admins.insert(ADMINS[i][0], OrderController.hash(ADMINS[i][1]), ADMINS[i][2], OrderController.now());
            }
            admins.save();
            admins.setAutoSave(true);
        }
        if (categories.count() == 0) {
            categories.setAutoSave(false);
            for (int i = 0; i < BakeryData.DEFAULT_CATEGORIES.length; i++) {
                categories.insert(BakeryData.DEFAULT_CATEGORIES[i]);
            }
            categories.save();
            categories.setAutoSave(true);
        }
        if (items.count() == 0) {
            items.setAutoSave(false);
            for (int i = 0; i < BakeryData.ITEMS.size(); i++) {
                Item item = BakeryData.ITEMS.get(i);
                String[] category = categories.findFirst("category_name", item.category);
                items.insert(category[0], item.name, item.description, String.valueOf(item.price), item.available ? "Y" : "N");
            }
            items.save();
            items.setAutoSave(true);
        }
        if (areas.count() == 0) {
            areas.setAutoSave(false);
            for (int i = 0; i < BakeryData.AREAS.size(); i++) {
                Area area = BakeryData.AREAS.get(i);
                areas.insert(area.name, area.zone, String.valueOf(area.charges), area.delivers ? "Y" : "N");
            }
            areas.save();
            areas.setAutoSave(true);
        }
    }

    public static void loadMenu() {
        BakeryData.CATEGORIES.clear();
        ArrayList<String[]> categoryRows = categories.all();
        for (int i = 0; i < categoryRows.size(); i++) {
            BakeryData.CATEGORIES.add(categoryRows.get(i)[1]);
        }
        BakeryData.ITEMS.clear();
        ArrayList<String[]> itemRows = items.all();
        for (int i = 0; i < itemRows.size(); i++) {
            String[] row = itemRows.get(i);
            String[] category = categories.findById(Integer.parseInt(row[1]));
            if (category == null) {
                continue;
            }
            BakeryData.ITEMS.add(new Item(category[1], row[2], row[3], Double.parseDouble(row[4]), row[5].equals("Y")));
        }
        BakeryData.AREAS.clear();
        ArrayList<String[]> areaRows = areas.all();
        for (int i = 0; i < areaRows.size(); i++) {
            String[] row = areaRows.get(i);
            BakeryData.AREAS.add(new Area(row[1], row[2], Double.parseDouble(row[3]), row[4].equals("Y")));
        }
    }
}

class OrderController {
    public static String checkLogin(String username, String password) {
        return checkLogin(username, password, false);
    }

    public static String checkLogin(String username, String password, boolean admin) {
        Database.open();
        ArrayList<String[]> rows = admin ? Database.admins.all() : Database.users.all();
        for (int i = 0; i < rows.size(); i++) {
            String[] row = rows.get(i);
            if (row[1].equalsIgnoreCase(username) && row[2].equals(hash(password))) {
                return row[3];
            }
        }
        return null;
    }

    public static boolean usernameExists(String username) {
        Database.open();
        return Database.users.findAll("username", username.toLowerCase()).size() > 0
                || Database.admins.findAll("username", username.toLowerCase()).size() > 0;
    }

    public static String signUp(boolean admin, String username, String password, String fullName) {
        Database.open();
        if (usernameExists(username)) {
            return "This username is already taken. Please choose another one.";
        }
        if (admin) {
            Database.admins.insert(username.toLowerCase(), hash(password), fullName, now());
        } else {
            Database.users.insert(username.toLowerCase(), hash(password), fullName);
        }
        return null;
    }

    public static String hash(String text) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(text.getBytes("UTF-8"));
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < bytes.length; i++) {
                hex.append(String.format("%02x", bytes[i]));
            }
            return hex.toString();
        } catch (Exception e) {
            return text;
        }
    }

    public static String saveOrder() {
        Database.open();
        int id = Database.orders.nextId();
        String day = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String orderNo = "OB-" + day + "-" + String.format("%04d", id);

        Database.orders.insert(orderNo, Session.username, OrderData.customerName, OrderData.phone,
                OrderData.house, OrderData.street, "Islamabad", OrderData.area,
                OrderData.orderType, OrderData.orderStatus, OrderData.deliveryWhen,
                String.valueOf(OrderData.itemsTotal()), String.valueOf(OrderData.deliveryCharges),
                String.valueOf(OrderData.discount()), String.valueOf(OrderData.finalAmount()), now());

        Database.orderItems.setAutoSave(false);
        for (int i = 0; i < OrderData.items.size(); i++) {
            OrderItem line = OrderData.items.get(i);
            Database.orderItems.insert(String.valueOf(id), line.name, String.valueOf(line.price),
                    String.valueOf(line.quantity), String.valueOf(line.total()));
        }
        Database.orderItems.save();
        Database.orderItems.setAutoSave(true);

        OrderData.orderId = orderNo;
        return orderNo;
    }

    public static void savePayment(String method, String details) {
        Database.open();
        long stamp = System.currentTimeMillis();
        OrderData.paid = true;
        OrderData.paymentMethod = method;
        OrderData.paymentId = "PAY-" + stamp;
        OrderData.receiptNo = "REC-" + stamp;
        OrderData.salesman = "Ahmed Khan";
        OrderData.orderStatus = "Paid";

        Database.payments.insert(OrderData.paymentId, String.valueOf(orderKey()), method, hideDetails(details),
                String.valueOf(OrderData.finalAmount()), "Successful", OrderData.receiptNo, OrderData.salesman, now());
        changeOrderStatus("Paid");
    }

    public static void saveFailedPayment(String method, String details) {
        Database.open();
        Database.payments.insert("PAY-" + System.currentTimeMillis(), String.valueOf(orderKey()), method,
                hideDetails(details), String.valueOf(OrderData.finalAmount()), "Failed", "", "", now());
    }

    public static void saveDeliveryStatus(String status) {
        Database.open();
        OrderData.orderStatus = status;
        Database.deliveries.insert(String.valueOf(orderKey()), status, now());
        changeOrderStatus(status);
    }

    private static int orderKey() {
        String[] row = Database.orders.findFirst("order_no", OrderData.orderId);
        return row == null ? 0 : Integer.parseInt(row[0]);
    }

    private static void changeOrderStatus(String status) {
        Database.orders.update(orderKey(), "order_status", status);
    }

    private static String hideDetails(String details) {
        if (details.length() <= 4) {
            return "****";
        }
        return "****" + details.substring(details.length() - 4);
    }

    public static String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }
}

class AdminController {
    public static int countItemsOf(String category) {
        Database.open();
        String[] row = Database.categories.findFirst("category_name", category);
        if (row == null) {
            return 0;
        }
        return Database.items.findAll("category_id", row[0]).size();
    }

    public static String addCategory(String name) {
        Database.open();
        if (categoryRow(name) != null) {
            return "This category already exists.";
        }
        Database.categories.insert(name);
        Database.loadMenu();
        return null;
    }

    public static String renameCategory(String oldName, String newName) {
        Database.open();
        String[] row = categoryRow(oldName);
        if (row == null) {
            return "The category was not found.";
        }
        String[] other = categoryRow(newName);
        if (other != null && !other[0].equals(row[0])) {
            return "Another category already has this name.";
        }
        Database.categories.update(Integer.parseInt(row[0]), "category_name", newName);
        Database.loadMenu();
        return null;
    }

    public static String deleteCategory(String name) {
        Database.open();
        String[] row = categoryRow(name);
        if (row == null) {
            return "The category was not found.";
        }
        ArrayList<String[]> itemRows = Database.items.findAll("category_id", row[0]);
        Database.items.setAutoSave(false);
        for (int i = 0; i < itemRows.size(); i++) {
            Database.items.delete(Integer.parseInt(itemRows.get(i)[0]));
        }
        Database.items.save();
        Database.items.setAutoSave(true);
        Database.categories.delete(Integer.parseInt(row[0]));
        Database.loadMenu();
        return null;
    }

    public static String addItem(String category, String name, String description, double price, boolean available) {
        Database.open();
        String[] categoryRow = categoryRow(category);
        if (categoryRow == null) {
            return "Please choose a category.";
        }
        if (itemRow(name) != null) {
            return "An item with this name already exists.";
        }
        Database.items.insert(categoryRow[0], name, description, String.valueOf(price), available ? "Y" : "N");
        Database.loadMenu();
        return null;
    }

    public static String updateItem(String oldName, String category, String name, String description,
            double price, boolean available) {
        Database.open();
        String[] row = itemRow(oldName);
        if (row == null) {
            return "The item was not found.";
        }
        String[] categoryRow = categoryRow(category);
        if (categoryRow == null) {
            return "Please choose a category.";
        }
        String[] other = itemRow(name);
        if (other != null && !other[0].equals(row[0])) {
            return "Another item already has this name.";
        }
        int id = Integer.parseInt(row[0]);
        Database.items.setAutoSave(false);
        Database.items.update(id, "category_id", categoryRow[0]);
        Database.items.update(id, "item_name", name);
        Database.items.update(id, "description", description);
        Database.items.update(id, "price", String.valueOf(price));
        Database.items.update(id, "available", available ? "Y" : "N");
        Database.items.save();
        Database.items.setAutoSave(true);
        Database.loadMenu();
        return null;
    }

    public static String deleteItem(String name) {
        Database.open();
        String[] row = itemRow(name);
        if (row == null) {
            return "The item was not found.";
        }
        Database.items.delete(Integer.parseInt(row[0]));
        Database.loadMenu();
        return null;
    }

    public static int countCustomers() {
        Database.open();
        return Database.users.count();
    }

    public static int countAdmins() {
        Database.open();
        return Database.admins.count();
    }

    public static int countOrders() {
        Database.open();
        return Database.orders.count();
    }

    private static String[] categoryRow(String name) {
        ArrayList<String[]> rows = Database.categories.all();
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i)[1].equalsIgnoreCase(name)) {
                return rows.get(i);
            }
        }
        return null;
    }

    private static String[] itemRow(String name) {
        ArrayList<String[]> rows = Database.items.all();
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i)[2].equalsIgnoreCase(name)) {
                return rows.get(i);
            }
        }
        return null;
    }
}

class OrderData {
    public static ArrayList<OrderItem> items = new ArrayList<OrderItem>();

    public static String area = "";
    public static String house = "";
    public static String street = "";
    public static double deliveryCharges = 0;

    public static String customerName = "";
    public static String phone = "";
    public static String orderId = "";
    public static String orderType = "";
    public static String orderStatus = "";
    public static String deliveryWhen = "";

    public static boolean paid = false;
    public static String paymentId = "";
    public static String receiptNo = "";
    public static String paymentMethod = "";
    public static String salesman = "";

    public static void addItem(String name, double price, int quantity) {
        OrderItem old = findItem(name);
        if (old != null) {
            old.quantity = old.quantity + quantity;
        } else {
            items.add(new OrderItem(name, price, quantity));
        }
    }

    public static OrderItem findItem(String name) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).name.equals(name)) {
                return items.get(i);
            }
        }
        return null;
    }

    public static double itemsTotal() {
        double sum = 0;
        for (int i = 0; i < items.size(); i++) {
            sum = sum + items.get(i).total();
        }
        return sum;
    }

    public static int itemCount() {
        int count = 0;
        for (int i = 0; i < items.size(); i++) {
            count = count + items.get(i).quantity;
        }
        return count;
    }

    public static double orderTotal() {
        return itemsTotal() + deliveryCharges;
    }

    public static double discount() {
        if (orderTotal() > 1000) {
            return orderTotal() * 0.10;
        }
        return 0;
    }

    public static double finalAmount() {
        return orderTotal() - discount();
    }

    public static boolean hasItems() {
        return !items.isEmpty();
    }

    public static boolean hasArea() {
        return !area.isEmpty();
    }

    public static boolean hasOrder() {
        return !orderId.isEmpty();
    }

    public static String address() {
        return "House " + house + ", " + street + ", " + area + ", Islamabad";
    }

    public static void clearArea() {
        area = "";
        house = "";
        street = "";
        deliveryCharges = 0;
    }

    public static void clear() {
        items.clear();
        clearArea();
        customerName = "";
        phone = "";
        orderId = "";
        orderType = "";
        orderStatus = "";
        deliveryWhen = "";
        paid = false;
        paymentId = "";
        receiptNo = "";
        paymentMethod = "";
        salesman = "";
    }
}

class OrderItem {
    public String name;
    public double price;
    public int quantity;

    public OrderItem(String name, double price, int quantity) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public double total() {
        return price * quantity;
    }
}

class Item {
    public String category;
    public String name;
    public String description;
    public double price;
    public boolean available;

    public Item(String category, String name, String description, double price, boolean available) {
        this.category = category;
        this.name = name;
        this.description = description;
        this.price = price;
        this.available = available;
    }

    public String availabilityText() {
        return available ? "Available" : "Out of Stock";
    }
}

class Area {
    public String name;
    public String zone;
    public double charges;
    public boolean delivers;

    public Area(String name, String zone, double charges, boolean delivers) {
        this.name = name;
        this.zone = zone;
        this.charges = charges;
        this.delivers = delivers;
    }
}

class BakeryData {
    public static final String[] DEFAULT_CATEGORIES = {
        "Cakes", "Cupcakes", "Cookies", "Bread", "Pastries", "Donuts", "Biscuits", "Brownies", "Pies"
    };

    public static final ArrayList<String> CATEGORIES = new ArrayList<String>();

    public static final ArrayList<Item> ITEMS = new ArrayList<Item>();
    public static final ArrayList<Area> AREAS = new ArrayList<Area>();

    private static final String[][] ITEM_ROWS = {
        {"Cakes", "Chocolate Cake", "Rich chocolate cream delicious cake", "1500", "Y"},
        {"Cakes", "Vanilla Cake", "Soft vanilla birthday cake", "1200", "Y"},
        {"Cakes", "Black Forest Cake", "Chocolate cake with cherries", "1800", "Y"},
        {"Cakes", "Red Velvet Cake", "Red velvet cream cake", "2000", "N"},

        {"Cupcakes", "Chocolate Cupcake", "Chocolate flavoured cupcake", "250", "Y"},
        {"Cupcakes", "Vanilla Cupcake", "Vanilla cream cupcake", "220", "Y"},
        {"Cupcakes", "Strawberry Cupcake", "Strawberry flavoured cupcake", "280", "Y"},
        {"Cupcakes", "Oreo Cupcake", "Oreo cream cupcake", "300", "N"},

        {"Cookies", "Chocolate Cookies", "Chocolate chip cookies", "500", "Y"},
        {"Cookies", "Butter Cookies", "Fresh butter cookies", "400", "Y"},
        {"Cookies", "Almond Cookies", "Cookies with almonds", "550", "Y"},
        {"Cookies", "Coconut Cookies", "Coconut flavoured cookies", "450", "N"},

        {"Bread", "Fresh Bread", "Freshly baked white bread", "200", "Y"},
        {"Bread", "Brown Bread", "Healthy brown bread", "250", "Y"},
        {"Bread", "Garlic Bread", "Bread with garlic flavour", "350", "Y"},
        {"Bread", "Cheese Bread", "Bread filled with cheese", "400", "N"},

        {"Pastries", "Chocolate Pastry", "Chocolate cream pastry", "300", "Y"},
        {"Pastries", "Pineapple Pastry", "Pineapple cream pastry", "280", "Y"},
        {"Pastries", "Black Forest Pastry", "Chocolate and cherry pastry", "350", "Y"},
        {"Pastries", "Strawberry Pastry", "Strawberry cream pastry", "320", "N"},

        {"Donuts", "Chocolate Donut", "Donut with chocolate topping", "180", "Y"},
        {"Donuts", "Glazed Donut", "Classic glazed donut", "150", "Y"},
        {"Donuts", "Strawberry Donut", "Donut with strawberry topping", "200", "Y"},
        {"Donuts", "Cream Donut", "Donut filled with cream", "220", "N"},

        {"Biscuits", "Butter Biscuits", "Crispy butter biscuits", "350", "Y"},
        {"Biscuits", "Jeera Biscuits", "Cumin flavoured biscuits", "300", "Y"},
        {"Biscuits", "Chocolate Biscuits", "Chocolate flavoured biscuits", "400", "Y"},
        {"Biscuits", "Coconut Biscuits", "Coconut flavoured biscuits", "380", "N"},

        {"Brownies", "Chocolate Brownie", "Classic chocolate brownie", "250", "Y"},
        {"Brownies", "Walnut Brownie", "Chocolate brownie with walnuts", "320", "Y"},
        {"Brownies", "Fudge Brownie", "Rich chocolate fudge brownie", "350", "Y"},
        {"Brownies", "Oreo Brownie", "Chocolate brownie with Oreo", "380", "N"}
    };

    private static final String[] AREA_ROWS = {
        "E Sectors|150|Y|E-7,E-8,E-9,E-10,E-11",
        "E Sectors|250|Y|E-12,E-13,E-14,E-15",
        "E Sectors|0|N|E-16,E-17",
        "F Sectors|100|Y|F-5,F-6,F-7,F-8",
        "F Sectors|150|Y|F-9,F-10,F-11",
        "F Sectors|200|Y|F-12,F-13,F-14,F-15,F-16",
        "F Sectors|0|N|F-17",
        "G Sectors|100|Y|G-5,G-6,G-7,G-8",
        "G Sectors|150|Y|G-9,G-10,G-11",
        "G Sectors|200|Y|G-12,G-13,G-14,G-15,G-16",
        "G Sectors|0|N|G-17",
        "H Sectors|150|Y|H-8,H-9,H-10,H-11",
        "H Sectors|200|Y|H-12,H-13,H-14,H-15,H-16",
        "H Sectors|0|N|H-17",
        "I Sectors|150|Y|I-8,I-9,I-10,I-11",
        "I Sectors|200|Y|I-12,I-13,I-14,I-15,I-16",
        "I Sectors|300|Y|I-17",
        "I Sectors|0|N|I-18",
        "D, C and B Sectors|250|Y|D-12,D-13,D-14,B-17",
        "D, C and B Sectors|300|Y|C-15,C-16",
        "D, C and B Sectors|0|N|D-15,D-16,D-17",
        "Central Islamabad|100|Y|Blue Area,Aabpara,Melody Market,Jinnah Super Market,Super Market,Zero Point,Centaurus Area,Faisal Mosque Area",
        "Central Islamabad|150|Y|Shakarparian",
        "Central Islamabad|0|N|Red Zone,Diplomatic Enclave",
        "Margalla and Northern Areas|200|Y|Saidpur Village,Noorpur Shahan,Daman-e-Koh",
        "Margalla and Northern Areas|250|Y|Shah Allah Ditta",
        "Margalla and Northern Areas|0|N|Pir Sohawa,Margalla Hills National Park",
        "Housing Societies|250|Y|Bani Gala,Park Road,Chak Shahzad,Naval Anchorage,Pakistan Town,Soan Garden,Media Town,PWD Housing Society,Police Foundation,CBR Town,Margalla Town",
        "Housing Societies|300|Y|Bahria Town Phase 1,Bahria Town Phase 2,Bahria Town Phase 3,Bahria Town Phase 4,Bahria Town Phase 5,Bahria Town Phase 6,Bahria Enclave,"
                + "DHA Phase 1,DHA Phase 2,DHA Phase 3,DHA Phase 4,DHA Phase 5,Gulberg Greens,Gulberg Residencia,Kuri Road,Lehtrar Road,Alipur Farms,Top City-1,"
                + "Jinnah Gardens,Park Enclave,Ghauri Town,Shahzad Town,Koral Town,Zaraj Housing Scheme",
        "Housing Societies|350|Y|Mumtaz City",
        "Housing Societies|0|N|Bahria Town Phase 7,Bahria Town Phase 8,DHA Valley",
        "Villages and Outer Areas|250|Y|Tarnol,Golra Sharif",
        "Villages and Outer Areas|300|Y|Tarlai,Humak,Bhara Kahu,Sangjani",
        "Villages and Outer Areas|350|Y|Sihala",
        "Villages and Outer Areas|0|N|Lohi Bher,Taramri,Sohan,Chatta Bakhtawar,Nilore,Thanda Pani"
    };

    static {
        for (int i = 0; i < DEFAULT_CATEGORIES.length; i++) {
            CATEGORIES.add(DEFAULT_CATEGORIES[i]);
        }
        for (int i = 0; i < ITEM_ROWS.length; i++) {
            String[] row = ITEM_ROWS[i];
            ITEMS.add(new Item(row[0], row[1], row[2], Double.parseDouble(row[3]), row[4].equals("Y")));
        }
        for (int i = 0; i < AREA_ROWS.length; i++) {
            String[] parts = AREA_ROWS[i].split("\\|");
            double charges = Double.parseDouble(parts[1]);
            boolean delivers = parts[2].equals("Y");
            String[] names = parts[3].split(",");
            for (int j = 0; j < names.length; j++) {
                AREAS.add(new Area(names[j].trim(), parts[0], charges, delivers));
            }
        }
    }

    public static int countItems(String category) {
        int count = 0;
        for (int i = 0; i < ITEMS.size(); i++) {
            if (category == null || ITEMS.get(i).category.equals(category)) {
                count++;
            }
        }
        return count;
    }

    public static ArrayList<String> zones() {
        ArrayList<String> zones = new ArrayList<String>();
        for (int i = 0; i < AREAS.size(); i++) {
            if (!zones.contains(AREAS.get(i).zone)) {
                zones.add(AREAS.get(i).zone);
            }
        }
        return zones;
    }
}

class Schedule {
    public static final int OPEN_HOUR = 9;
    public static final int CLOSE_HOUR = 21;
    public static final int LEAD_HOURS = 3;
    public static final int PLACE_DAYS = 7;
    public static final int BOOK_FROM = 8;
    public static final int BOOK_TO = 60;

    public static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH);
    public static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    public static ArrayList<LocalTime> slots(LocalDate day, LocalDateTime earliest) {
        ArrayList<LocalTime> list = new ArrayList<LocalTime>();
        LocalTime time = LocalTime.of(OPEN_HOUR, 0);
        while (!time.isAfter(LocalTime.of(CLOSE_HOUR, 0))) {
            if (!LocalDateTime.of(day, time).isBefore(earliest)) {
                list.add(time);
            }
            time = time.plusMinutes(30);
        }
        return list;
    }

    public static String openingText() {
        return LocalTime.of(OPEN_HOUR, 0).format(CLOCK) + " to " + LocalTime.of(CLOSE_HOUR, 0).format(CLOCK);
    }
}

class LoginScreen extends BaseScreen {
    private static final long serialVersionUID = 1L;

    private static final int MAX_WRONG_TRIES = 3;
    private static final int WAIT_SECONDS = 30;

    private JTextField userField = UI.field();
    private JPasswordField passwordField = UI.passwordField();
    private JCheckBox showPassword = new JCheckBox("Show password");
    private JLabel messageLabel = UI.label(" ", Font.BOLD, 12, Theme.ERROR);
    private JButton loginButton;
    private JRadioButton customerRadio = new JRadioButton("Customer", true);
    private JRadioButton adminRadio = new JRadioButton("Admin");
    private JLabel demoLabel = UI.label(" ", Font.PLAIN, 12, Theme.HINT);
    private CardLayout cardLayout = new CardLayout();
    private JPanel formCards = new JPanel(cardLayout);

    private int wrongTries = 0;
    private int secondsLeft = 0;
    private Timer waitTimer;

    public LoginScreen() {
        super("Login", Theme.RASPBERRY, 0, true);

        content.setLayout(new BorderLayout());
        content.add(makeLogoSide(), BorderLayout.WEST);
        content.add(makeFormSide(), BorderLayout.CENTER);

        getRootPane().setDefaultButton(loginButton);
        userField.requestFocusInWindow();
    }

    private JPanel makeLogoSide() {
        final Image logo = UI.officialLogoImage();

        JPanel side = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();

                g2.setPaint(new GradientPaint(0, 0, UI.mix(Theme.RASPBERRY, Color.BLACK, 0.25), w, h, Theme.ORANGE));
                g2.fillRect(0, 0, w, h);

                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillOval(-90, -90, 300, 300);
                g2.fillOval(w - 170, h - 210, 330, 330);
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillOval(w - 120, 40, 150, 150);
                g2.fillOval(20, h - 160, 120, 120);

                int cardW = Math.min(w - 90, 400);
                int logoSize = cardW - 30;
                int cardH = logoSize + 30;
                int left = (w - cardW) / 2;
                int top = Math.max(20, (h - cardH - 80) / 2);
                g2.setColor(new Color(0, 0, 0, 40));
                g2.fillRoundRect(left + 4, top + 10, cardW, cardH, 40, 40);
                g2.setPaint(new GradientPaint(0, top, Color.WHITE, 0, top + cardH, new Color(255, 244, 232)));
                g2.fillRoundRect(left, top, cardW, cardH, 40, 40);
                g2.setColor(Theme.GOLD);
                g2.setStroke(new BasicStroke(3f));
                g2.drawRoundRect(left, top, cardW, cardH, 40, 40);
                if (logo != null) {
                    g2.drawImage(logo, left + 15, top + 15, logoSize, logoSize, null);
                }

                g2.setColor(Color.WHITE);
                g2.setFont(Theme.font(Font.BOLD, 16));
                drawCentered(g2, "Fresh cakes, cupcakes, cookies and more", w, top + cardH + 38);
                g2.setFont(Theme.font(Font.PLAIN, 12));
                g2.setColor(new Color(255, 255, 255, 220));
                drawCentered(g2, "Delivery in Islamabad  |  " + Schedule.openingText(), w, top + cardH + 60);

                g2.setColor(Theme.GOLD);
                g2.fillRect(w - 5, 0, 5, h);
                g2.dispose();
            }

            private void drawCentered(Graphics2D g2, String text, int width, int y) {
                int textWidth = g2.getFontMetrics().stringWidth(text);
                g2.drawString(text, (width - textWidth) / 2, y);
            }
        };
        side.setPreferredSize(new Dimension(470, 100));
        return side;
    }

    private JPanel makeFormSide() {
        formCards.setBackground(Theme.BACKGROUND);
        formCards.add(makeLoginSide(), "login");
        formCards.add(makeSignUpSide(), "signup");
        return formCards;
    }

    private JPanel makeSignUpSide() {
        JPanel side = UI.panel(new GridBagLayout(), Theme.BACKGROUND);
        side.add(new SignUpCard(color, () -> cardLayout.show(formCards, "login"), (admin, username) -> accountCreated(admin, username)));
        return side;
    }

    private JPanel makeLoginSide() {
        JPanel side = UI.panel(new GridBagLayout(), Theme.BACKGROUND);

        JPanel card = UI.card("", color, new GridBagLayout());
        card.setPreferredSize(new Dimension(410, 560));

        userField.setToolTipText("For example: customer");
        passwordField.setToolTipText("At least 6 characters");
        UI.onChange(userField, () -> inputChanged());
        UI.onChange(passwordField, () -> inputChanged());
        showPassword.setFont(Theme.font(Font.PLAIN, 12));
        showPassword.setForeground(Theme.TEXT);
        showPassword.setOpaque(false);
        showPassword.setFocusPainted(false);
        showPassword.addActionListener(e -> showOrHidePassword());

        ButtonGroup roles = new ButtonGroup();
        roles.add(customerRadio);
        roles.add(adminRadio);
        styleRadio(customerRadio);
        styleRadio(adminRadio);
        customerRadio.addActionListener(e -> roleChanged());
        adminRadio.addActionListener(e -> roleChanged());
        JPanel roleRow = UI.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        roleRow.add(customerRadio);
        roleRow.add(Box.createHorizontalStrut(14));
        roleRow.add(adminRadio);

        loginButton = UI.button("LOGIN", color);
        loginButton.setFont(Theme.font(Font.BOLD, 14));
        loginButton.addActionListener(e -> login());

        JButton demoButton = UI.smallButton("DEMO ACCOUNT", Theme.BLUE);
        demoButton.addActionListener(e -> useDemoAccount());
        JButton signUpButton = UI.smallButton("SIGN UP", Theme.GREEN);
        signUpButton.addActionListener(e -> showSignUp());
        JButton exitButton = UI.smallButton("EXIT", Theme.SECONDARY);
        exitButton.addActionListener(e -> AppMenuBar.exitProgram());

        JLabel welcome = UI.label("Welcome Back!", Font.BOLD, 28, Theme.TEXT);
        JLabel intro = UI.label("Please log in to open the Online Bakery.", Font.PLAIN, 13, Theme.HINT);

        messageLabel.setPreferredSize(new Dimension(330, 34));
        userField.setPreferredSize(new Dimension(330, 40));
        passwordField.setPreferredSize(new Dimension(330, 40));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        c.gridy = 0;
        c.insets = new Insets(8, 24, 0, 24);
        card.add(welcome, c);
        c.gridy = 1;
        c.insets = new Insets(2, 24, 14, 24);
        card.add(intro, c);

        c.gridy = 2;
        c.insets = new Insets(0, 24, 4, 24);
        card.add(UI.formLabel("Login as"), c);
        c.gridy = 3;
        c.insets = new Insets(0, 20, 10, 24);
        card.add(roleRow, c);

        c.gridy = 4;
        c.insets = new Insets(0, 24, 4, 24);
        card.add(UI.formLabel("Username"), c);
        c.gridy = 5;
        c.insets = new Insets(0, 24, 12, 24);
        card.add(userField, c);

        c.gridy = 6;
        c.insets = new Insets(0, 24, 4, 24);
        card.add(UI.formLabel("Password"), c);
        c.gridy = 7;
        c.insets = new Insets(0, 24, 2, 24);
        card.add(passwordField, c);
        c.gridy = 8;
        c.insets = new Insets(0, 20, 4, 24);
        card.add(showPassword, c);

        c.gridy = 9;
        c.insets = new Insets(0, 24, 6, 24);
        card.add(messageLabel, c);

        c.gridy = 10;
        c.insets = new Insets(0, 24, 12, 24);
        c.ipady = 8;
        card.add(loginButton, c);
        c.ipady = 0;

        c.gridy = 11;
        c.insets = new Insets(0, 24, 8, 24);
        card.add(demoLabel, c);

        JPanel buttonRow = UI.panel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        buttonRow.add(demoButton);
        buttonRow.add(signUpButton);
        buttonRow.add(exitButton);
        c.gridy = 12;
        c.insets = new Insets(0, 24, 0, 24);
        card.add(buttonRow, c);

        side.add(card);
        roleChanged();
        return side;
    }

    private void styleRadio(JRadioButton radio) {
        radio.setFont(Theme.font(Font.BOLD, 12));
        radio.setForeground(Theme.TEXT);
        radio.setOpaque(false);
        radio.setFocusPainted(false);
    }

    private void roleChanged() {
        if (adminRadio.isSelected()) {
            demoLabel.setText("Demo admin:   " + Session.demoAdminUsername() + "  /  " + Session.demoAdminPassword());
            userField.setToolTipText("For example: admin");
        } else {
            demoLabel.setText("Demo account:   " + Session.demoUsername() + "  /  " + Session.demoPassword());
            userField.setToolTipText("For example: customer");
        }
        if (secondsLeft == 0) {
            say(" ", Theme.ERROR);
        }
    }

    private void showSignUp() {
        if (secondsLeft > 0) {
            return;
        }
        cardLayout.show(formCards, "signup");
    }

    private void accountCreated(boolean admin, String username) {
        cardLayout.show(formCards, "login");
        adminRadio.setSelected(admin);
        customerRadio.setSelected(!admin);
        roleChanged();
        userField.setText(username);
        passwordField.setText("");
        say("Account created. Please enter your password and log in.", Theme.SUCCESS);
        passwordField.requestFocusInWindow();
    }

    private void login() {
        if (secondsLeft > 0) {
            return;
        }
        String user = userField.getText().trim();
        String password = new String(passwordField.getPassword());

        JTextField badField = userField;
        String error = Checks.username(user);
        if (error == null) {
            badField = passwordField;
            error = Checks.password(password);
        }
        if (error != null) {
            UI.markField(badField, true);
            badField.requestFocusInWindow();
            say(error, Theme.ERROR);
            return;
        }

        if (!Session.login(user, password, adminRadio.isSelected())) {
            wrongTries++;
            passwordField.setText("");
            if (wrongTries >= MAX_WRONG_TRIES) {
                startWaiting();
            } else {
                say("Wrong username or password. Tries left: " + (MAX_WRONG_TRIES - wrongTries) + ".", Theme.ERROR);
                passwordField.requestFocusInWindow();
            }
            return;
        }

        if (Session.admin) {
            Navigator.showAdminHome(this);
        } else {
            Navigator.showHome(this);
        }
    }

    private void useDemoAccount() {
        if (secondsLeft > 0) {
            return;
        }
        if (adminRadio.isSelected()) {
            userField.setText(Session.demoAdminUsername());
            passwordField.setText(Session.demoAdminPassword());
        } else {
            userField.setText(Session.demoUsername());
            passwordField.setText(Session.demoPassword());
        }
        say("Demo account is filled in. Click LOGIN.", Theme.SUCCESS);
        loginButton.requestFocusInWindow();
    }

    private void showOrHidePassword() {
        if (showPassword.isSelected()) {
            passwordField.setEchoChar((char) 0);
        } else {
            passwordField.setEchoChar('\u2022');
        }
    }

    private void startWaiting() {
        secondsLeft = WAIT_SECONDS;
        setInputsEnabled(false);
        showWaitingText();
        waitTimer = new Timer(1000, e -> {
            secondsLeft--;
            if (secondsLeft <= 0) {
                waitTimer.stop();
                wrongTries = 0;
                setInputsEnabled(true);
                say("You can try again now.", Theme.SUCCESS);
                userField.requestFocusInWindow();
            } else {
                showWaitingText();
            }
        });
        waitTimer.start();
    }

    private void showWaitingText() {
        say("Too many wrong tries. Please wait " + secondsLeft + " seconds.", Theme.ERROR);
    }

    private void setInputsEnabled(boolean enabled) {
        userField.setEnabled(enabled);
        passwordField.setEnabled(enabled);
        showPassword.setEnabled(enabled);
        customerRadio.setEnabled(enabled);
        adminRadio.setEnabled(enabled);
        loginButton.setEnabled(enabled);
    }

    private void inputChanged() {
        UI.markField(userField, false);
        UI.markField(passwordField, false);
        if (secondsLeft == 0) {
            say(" ", Theme.ERROR);
        }
    }

    private void say(String text, Color textColor) {
        messageLabel.setText("<html><body style='width:320px'>" + text + "</body></html>");
        messageLabel.setForeground(textColor);
    }

    @Override
    public void dispose() {
        if (waitTimer != null) {
            waitTimer.stop();
        }
        super.dispose();
    }
}

class HomeScreen extends BaseScreen {
    private static final long serialVersionUID = 1L;

    public HomeScreen() {
        super("Main Page", Theme.RASPBERRY, 0);

        content.add(makeWelcomeCard(), BorderLayout.WEST);
        content.add(makeTiles(), BorderLayout.CENTER);

        addLeft("HOW TO ORDER", Theme.SECONDARY, e -> AppMenuBar.showHowToOrder(this));
        addLeft("LOG OUT", Theme.PURPLE, e -> Navigator.logout(this));
        addRight("EXIT", Theme.ERROR, e -> AppMenuBar.exitProgram());
    }

    private JPanel makeWelcomeCard() {
        JPanel card = UI.card("", Theme.RASPBERRY, new BorderLayout());
        card.setPreferredSize(new Dimension(340, 100));

        JPanel column = UI.panel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;

        c.gridy = 0;
        c.insets = new Insets(0, 0, 6, 0);
        column.add(new JLabel(UI.officialLogoIcon(250)), c);

        c.gridy = 1;
        c.insets = new Insets(0, 0, 2, 0);
        column.add(centered("Welcome, " + Session.fullName + "!", Font.BOLD, 17, Theme.TEXT), c);

        c.gridy = 2;
        c.insets = new Insets(0, 0, 0, 0);
        column.add(centered("Delivery in Islamabad", Font.PLAIN, 12, Theme.HINT), c);
        c.gridy = 3;
        c.insets = new Insets(0, 0, 14, 0);
        column.add(centered(Schedule.openingText(), Font.PLAIN, 12, Theme.HINT), c);

        JButton start = UI.button("START ORDERING", Theme.RASPBERRY);
        start.setPreferredSize(new Dimension(230, 46));
        start.setFont(Theme.font(Font.BOLD, 14));
        start.addActionListener(e -> Navigator.startNewOrder(this));
        c.gridy = 4;
        c.insets = new Insets(0, 0, 0, 0);
        column.add(start, c);

        card.add(column, BorderLayout.CENTER);
        return card;
    }

    private JLabel centered(String text, int style, int size, Color textColor) {
        JLabel label = UI.label(text, style, size, textColor);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    private JPanel makeTiles() {
        JPanel grid = UI.panel(new GridLayout(4, 2, 12, 12));

        grid.add(tile("1", "View Categories", "Look at all bakery items", Theme.ORANGE,
                e -> Navigator.showCategories(this)));
        grid.add(tile("2", "Select Items", "Choose items and quantity", Theme.GREEN,
                e -> Navigator.showSelectItems(this)));
        grid.add(tile("3", "Delivery Area", "Choose area and address", Theme.BLUE,
                e -> Navigator.showDeliveryArea(this)));
        grid.add(tile("4", "Place Order", "Confirm order, choose time", Theme.RASPBERRY,
                e -> Navigator.showPlaceOrder(this)));
        grid.add(tile("4B", "Book Order", "Order for a later day", Theme.PURPLE,
                e -> Navigator.showBookOrder(this)));
        grid.add(tile("5", "Make Payment", "Pay for your order", Theme.TEAL,
                e -> Navigator.showPayment(this)));
        grid.add(tile("6", "Deliver Order", "Staff: deliver the order", Theme.CHOCOLATE,
                e -> Navigator.showDeliverOrder(this)));
        grid.add(tile("+", "New Order", "Start a fresh order", Theme.INDIGO,
                e -> Navigator.startNewOrder(this)));
        return grid;
    }

    private JButton tile(String number, String title, String text, Color tileColor, java.awt.event.ActionListener action) {
        TileButton tile = new TileButton(number, title, text, tileColor);
        tile.addActionListener(action);
        return tile;
    }
}

class AdminHomeScreen extends BaseScreen {
    private static final long serialVersionUID = 1L;

    public AdminHomeScreen() {
        super("Admin Panel", Theme.INDIGO, 0);

        content.add(makeWelcomeCard(), BorderLayout.WEST);
        content.add(makeRightSide(), BorderLayout.CENTER);

        addLeft("HOW TO MANAGE", Theme.SECONDARY, e -> AppMenuBar.showHowToManage(this));
        addLeft("LOG OUT", Theme.PURPLE, e -> Navigator.logout(this));
        addRight("EXIT", Theme.ERROR, e -> AppMenuBar.exitProgram());
    }

    private JPanel makeWelcomeCard() {
        JPanel card = UI.card("", Theme.INDIGO, new BorderLayout());
        card.setPreferredSize(new Dimension(340, 100));

        JPanel column = UI.panel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;

        c.gridy = 0;
        c.insets = new Insets(0, 0, 6, 0);
        column.add(new JLabel(UI.officialLogoIcon(250)), c);

        c.gridy = 1;
        c.insets = new Insets(0, 0, 2, 0);
        column.add(centered("Welcome, " + Session.fullName + "!", Font.BOLD, 17, Theme.TEXT), c);

        c.gridy = 2;
        c.insets = new Insets(0, 0, 14, 0);
        column.add(centered("Administrator", Font.PLAIN, 12, Theme.HINT), c);

        JButton items = UI.button("MANAGE ITEMS", Theme.INDIGO);
        items.setPreferredSize(new Dimension(230, 46));
        items.setFont(Theme.font(Font.BOLD, 14));
        items.addActionListener(e -> Navigator.showAdminItems(this));
        c.gridy = 3;
        c.insets = new Insets(0, 0, 0, 0);
        column.add(items, c);

        card.add(column, BorderLayout.CENTER);
        return card;
    }

    private JLabel centered(String text, int style, int size, Color textColor) {
        JLabel label = UI.label(text, style, size, textColor);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    private JPanel makeRightSide() {
        JPanel right = UI.panel(new GridLayout(2, 1, 12, 12));

        JPanel tiles = UI.panel(new GridLayout(1, 2, 12, 12));
        tiles.add(tile("1", "Manage Categories", "Add, rename or delete categories", Theme.ORANGE,
                e -> Navigator.showAdminCategories(this)));
        tiles.add(tile("2", "Manage Items", "Add, change or delete items", Theme.GREEN,
                e -> Navigator.showAdminItems(this)));
        right.add(tiles);

        right.add(makeStatsCard());
        return right;
    }

    private JPanel makeStatsCard() {
        int available = 0;
        for (int i = 0; i < BakeryData.ITEMS.size(); i++) {
            if (BakeryData.ITEMS.get(i).available) {
                available++;
            }
        }
        int total = BakeryData.ITEMS.size();

        JPanel card = UI.card("BAKERY AT A GLANCE", Theme.INDIGO, new BorderLayout());
        JPanel grid = UI.panel(new GridLayout(2, 3, 12, 12));
        grid.add(stat(String.valueOf(BakeryData.CATEGORIES.size()), "Categories", Theme.ORANGE));
        grid.add(stat(String.valueOf(total), "Items", Theme.GREEN));
        grid.add(stat(String.valueOf(available), "Available items", Theme.SUCCESS));
        grid.add(stat(String.valueOf(total - available), "Out of stock", Theme.ERROR));
        grid.add(stat(String.valueOf(AdminController.countCustomers()), "Customers", Theme.BLUE));
        grid.add(stat(String.valueOf(AdminController.countOrders()), "Orders", Theme.CHOCOLATE));
        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JPanel stat(String number, String text, Color statColor) {
        JPanel box = UI.panel(new GridLayout(2, 1, 0, 0), UI.tint(statColor));
        box.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        JLabel value = UI.label(number, Font.BOLD, 26, statColor);
        JLabel caption = UI.label(text, Font.BOLD, 12, Theme.TEXT);
        box.add(value);
        box.add(caption);
        return box;
    }

    private JButton tile(String number, String title, String text, Color tileColor, java.awt.event.ActionListener action) {
        TileButton tile = new TileButton(number, title, text, tileColor);
        tile.addActionListener(action);
        return tile;
    }
}

class AdminCategoriesScreen extends BaseScreen {
    private static final long serialVersionUID = 1L;

    private JTextField nameField = UI.field();
    private JLabel pictureLabel = new JLabel("No picture", SwingConstants.CENTER);
    private DefaultTableModel tableModel = UI.tableModel("Category Name", "Items");
    private JTable table = UI.table(tableModel, color);
    private JLabel statusLabel = UI.label(" ", Font.BOLD, 12, color);

    private File chosenPicture = null;
    private String selectedName = null;
    private boolean loading = false;

    public AdminCategoriesScreen() {
        super("Manage Categories", Theme.ORANGE, 0);

        content.add(makeFormCard(), BorderLayout.WEST);
        content.add(makeTableCard(), BorderLayout.CENTER);

        addLeft("ADMIN HOME", Theme.SECONDARY, e -> Navigator.showAdminHome(this));
        addLeft("CLEAR FORM", Theme.SECONDARY, e -> clearForm());
        addRight("DELETE CATEGORY", Theme.ERROR, e -> deleteCategory());
        addRight("UPDATE CATEGORY", Theme.BLUE, e -> updateCategory());
        addRight("ADD CATEGORY", color, e -> addCategory());

        showCategories();
        showPicture();
    }

    private JPanel makeFormCard() {
        JPanel card = UI.card("CATEGORY DETAILS", color, new BorderLayout(0, 10));
        card.setPreferredSize(new Dimension(330, 100));

        UI.onChange(nameField, () -> UI.markField(nameField, false));
        nameField.setToolTipText("For example: Cakes");

        pictureLabel.setFont(Theme.font(Font.PLAIN, 12));
        pictureLabel.setForeground(Theme.HINT);
        pictureLabel.setPreferredSize(new Dimension(110, 110));
        pictureLabel.setBorder(new LineBorder(Theme.LINE, 1, true));

        JButton choose = UI.smallButton("CHOOSE PICTURE", Theme.BLUE);
        choose.addActionListener(e -> choosePicture());
        JButton remove = UI.smallButton("NO PICTURE", Theme.SECONDARY);
        remove.addActionListener(e -> {
            chosenPicture = null;
            showPicture();
        });

        JPanel pictureButtons = UI.panel(new GridLayout(2, 1, 0, 8));
        pictureButtons.add(choose);
        pictureButtons.add(remove);
        JPanel pictureBox = UI.panel(new BorderLayout(12, 0));
        pictureBox.add(pictureLabel, BorderLayout.WEST);
        JPanel buttonHolder = UI.panel(new GridBagLayout());
        buttonHolder.add(pictureButtons);
        pictureBox.add(buttonHolder, BorderLayout.CENTER);

        JPanel form = UI.panel(new GridBagLayout());
        UI.put(form, UI.formLabel("Category Name:"), 0, 0, 1, 1);
        UI.put(form, nameField, 0, 1, 1, 1);
        UI.put(form, UI.formLabel("Category Picture (optional):"), 0, 2, 1, 1);
        UI.put(form, pictureBox, 0, 3, 1, 1);

        card.add(form, BorderLayout.NORTH);
        card.add(UI.note("Select a category in the table to rename or delete it. "
                + "When a category is deleted, all its items are deleted too.", 250), BorderLayout.SOUTH);
        return card;
    }

    private JPanel makeTableCard() {
        JPanel card = UI.card("ALL CATEGORIES", color, new BorderLayout(0, 6));
        table.getColumnModel().getColumn(0).setPreferredWidth(260);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !loading) {
                rowSelected();
            }
        });
        card.add(UI.scroll(table), BorderLayout.CENTER);
        card.add(statusLabel, BorderLayout.SOUTH);
        return card;
    }

    private void showCategories() {
        loading = true;
        tableModel.setRowCount(0);
        for (int i = 0; i < BakeryData.CATEGORIES.size(); i++) {
            String name = BakeryData.CATEGORIES.get(i);
            tableModel.addRow(new Object[]{name, BakeryData.countItems(name)});
        }
        loading = false;
    }

    private void rowSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        selectedName = tableModel.getValueAt(row, 0).toString();
        nameField.setText(selectedName);
        chosenPicture = null;
        showPicture();
    }

    private void choosePicture() {
        File file = UI.choosePicture(this);
        if (file != null) {
            chosenPicture = file;
            showPicture();
        }
    }

    private void showPicture() {
        ImageIcon icon = null;
        if (chosenPicture != null) {
            icon = UI.iconOfFile(chosenPicture, 104);
        } else if (selectedName != null) {
            icon = UI.categoryIcon(selectedName, 104);
        }
        pictureLabel.setIcon(icon);
        pictureLabel.setText(icon == null ? "No picture" : "");
    }

    private void clearForm() {
        loading = true;
        table.clearSelection();
        loading = false;
        selectedName = null;
        chosenPicture = null;
        nameField.setText("");
        UI.markField(nameField, false);
        showPicture();
    }

    private void say(String text, Color textColor) {
        statusLabel.setText(text);
        statusLabel.setForeground(textColor);
    }

    private void fail(String error) {
        UI.markField(nameField, true);
        nameField.requestFocusInWindow();
        say(error, Theme.ERROR);
    }

    private void addCategory() {
        String name = nameField.getText().trim();
        String error = Checks.categoryName(name);
        if (error == null) {
            error = AdminController.addCategory(name);
        }
        if (error != null) {
            fail(error);
            return;
        }
        if (chosenPicture != null && !UI.saveCategoryPicture(chosenPicture, name)) {
            UI.warn(this, "The category was saved, but its picture could not be saved.");
        }
        clearForm();
        showCategories();
        say("Category \"" + name + "\" was added.", Theme.SUCCESS);
    }

    private void updateCategory() {
        if (selectedName == null) {
            UI.warn(this, "Please select a category from the table first.");
            return;
        }
        String name = nameField.getText().trim();
        String error = Checks.categoryName(name);
        if (error == null) {
            error = AdminController.renameCategory(selectedName, name);
        }
        if (error != null) {
            fail(error);
            return;
        }
        if (!name.equals(selectedName)) {
            UI.copyCategoryPicture(selectedName, name);
        }
        if (chosenPicture != null && !UI.saveCategoryPicture(chosenPicture, name)) {
            UI.warn(this, "The category was saved, but its picture could not be saved.");
        }
        clearForm();
        showCategories();
        say("Category \"" + name + "\" was updated.", Theme.SUCCESS);
    }

    private void deleteCategory() {
        if (selectedName == null) {
            UI.warn(this, "Please select a category from the table first.");
            return;
        }
        int count = AdminController.countItemsOf(selectedName);
        String text = "Do you want to delete the category \"" + selectedName + "\"?";
        if (count > 0) {
            text = text + "\nIts " + count + (count == 1 ? " item" : " items") + " will be deleted too.";
        }
        if (!UI.confirm(this, text)) {
            return;
        }
        String name = selectedName;
        String error = AdminController.deleteCategory(name);
        if (error != null) {
            say(error, Theme.ERROR);
            return;
        }
        clearForm();
        showCategories();
        say("Category \"" + name + "\" was deleted.", Theme.SUCCESS);
    }
}

class AdminItemsScreen extends BaseScreen {
    private static final long serialVersionUID = 1L;

    private JComboBox<String> categoryBox = UI.combo(categoryNames(false));
    private JTextField nameField = UI.field();
    private JTextField descriptionField = UI.field();
    private JTextField priceField = UI.field();
    private JComboBox<String> availableBox = UI.combo("Available", "Out of Stock");
    private JLabel pictureLabel = new JLabel("No picture", SwingConstants.CENTER);

    private JTextField searchField = UI.field();
    private JComboBox<String> filterBox = UI.combo(categoryNames(true));
    private DefaultTableModel tableModel = UI.tableModel("Item Name", "Category", "Price (Rs.)", "Availability");
    private JTable table = UI.table(tableModel, color);
    private JLabel statusLabel = UI.label(" ", Font.BOLD, 12, color);

    private ArrayList<Item> shownItems = new ArrayList<Item>();
    private File chosenPicture = null;
    private String selectedName = null;
    private JTextField badField = null;
    private boolean loading = false;

    public AdminItemsScreen() {
        super("Manage Items", Theme.GREEN, 0);

        content.add(makeFormCard(), BorderLayout.WEST);
        content.add(makeRightSide(), BorderLayout.CENTER);

        addLeft("ADMIN HOME", Theme.SECONDARY, e -> Navigator.showAdminHome(this));
        addLeft("CLEAR FORM", Theme.SECONDARY, e -> clearForm());
        addRight("DELETE ITEM", Theme.ERROR, e -> deleteItem());
        addRight("UPDATE ITEM", Theme.BLUE, e -> updateItem());
        addRight("ADD ITEM", color, e -> addItem());

        showItems();
        showPicture();
    }

    private static String[] categoryNames(boolean withAll) {
        ArrayList<String> names = new ArrayList<String>();
        if (withAll) {
            names.add("All Categories");
        }
        names.addAll(BakeryData.CATEGORIES);
        return names.toArray(new String[0]);
    }

    private JPanel makeFormCard() {
        JPanel card = UI.card("ITEM DETAILS", color, new BorderLayout(0, 8));
        card.setPreferredSize(new Dimension(360, 100));

        UI.onChange(nameField, () -> UI.markField(nameField, false));
        UI.onChange(descriptionField, () -> UI.markField(descriptionField, false));
        UI.onChange(priceField, () -> UI.markField(priceField, false));
        nameField.setToolTipText("For example: Chocolate Cake");
        descriptionField.setToolTipText("A short description (maximum 120 characters)");
        priceField.setToolTipText("For example: 1500 or 249.50");

        pictureLabel.setFont(Theme.font(Font.PLAIN, 12));
        pictureLabel.setForeground(Theme.HINT);
        pictureLabel.setPreferredSize(new Dimension(84, 84));
        pictureLabel.setBorder(new LineBorder(Theme.LINE, 1, true));

        JButton choose = UI.smallButton("CHOOSE PICTURE", Theme.BLUE);
        choose.addActionListener(e -> choosePicture());
        JButton remove = UI.smallButton("NO PICTURE", Theme.SECONDARY);
        remove.addActionListener(e -> {
            chosenPicture = null;
            showPicture();
        });
        JPanel pictureButtons = UI.panel(new GridLayout(2, 1, 0, 6));
        pictureButtons.add(choose);
        pictureButtons.add(remove);
        JPanel buttonHolder = UI.panel(new GridBagLayout());
        buttonHolder.add(pictureButtons);
        JPanel pictureBox = UI.panel(new BorderLayout(12, 0));
        pictureBox.add(pictureLabel, BorderLayout.WEST);
        pictureBox.add(buttonHolder, BorderLayout.CENTER);

        JPanel form = UI.panel(new GridBagLayout());
        UI.addRow(form, 0, "Category:", categoryBox);
        UI.addRow(form, 1, "Item Name:", nameField);
        UI.addRow(form, 2, "Description:", descriptionField);
        UI.addRow(form, 3, "Price (Rs.):", priceField);
        UI.addRow(form, 4, "Availability:", availableBox);
        UI.addRow(form, 5, "Picture:", pictureBox);

        card.add(form, BorderLayout.NORTH);
        card.add(UI.note("Select an item in the table to change or delete it. "
                + "Customers see every change at once.", 290), BorderLayout.SOUTH);
        return card;
    }

    private JPanel makeRightSide() {
        JPanel right = UI.panel(new BorderLayout(0, 12));
        right.add(makeFilterCard(), BorderLayout.NORTH);
        right.add(makeTableCard(), BorderLayout.CENTER);
        return right;
    }

    private JPanel makeFilterCard() {
        JPanel card = UI.card("SEARCH AND FILTER", color, new BorderLayout());
        JPanel form = UI.panel(new GridBagLayout());

        searchField.setToolTipText("Type a part of an item name");
        UI.onChange(searchField, () -> {
            if (!loading) {
                showItems();
            }
        });
        filterBox.addActionListener(e -> {
            if (!loading) {
                showItems();
            }
        });

        UI.put(form, UI.formLabel("Search Item:"), 0, 0, 1, 0.12);
        UI.put(form, searchField, 1, 0, 1, 0.45);
        UI.put(form, UI.formLabel("Category:"), 2, 0, 1, 0.12);
        UI.put(form, filterBox, 3, 0, 1, 0.31);
        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private JPanel makeTableCard() {
        JPanel card = UI.card("BAKERY ITEMS", color, new BorderLayout(0, 6));
        int[] widths = {170, 110, 90, 100};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !loading) {
                rowSelected();
            }
        });
        card.add(UI.scroll(table), BorderLayout.CENTER);
        card.add(statusLabel, BorderLayout.SOUTH);
        return card;
    }

    private void showItems() {
        loading = true;
        tableModel.setRowCount(0);
        shownItems.clear();

        String search = searchField.getText().trim();
        String error = Checks.search(search);
        if (error != null) {
            loading = false;
            say(error, Theme.ERROR);
            return;
        }
        int filter = filterBox.getSelectedIndex();
        String category = filter > 0 ? BakeryData.CATEGORIES.get(filter - 1) : "";

        for (int i = 0; i < BakeryData.ITEMS.size(); i++) {
            Item item = BakeryData.ITEMS.get(i);
            if (!category.isEmpty() && !item.category.equals(category)) {
                continue;
            }
            if (!item.name.toLowerCase().contains(search.toLowerCase())) {
                continue;
            }
            shownItems.add(item);
            tableModel.addRow(new Object[]{item.name, item.category, item.price, item.availabilityText()});
        }
        loading = false;
        if (shownItems.isEmpty()) {
            say("No item found.", Theme.ERROR);
        } else {
            say("Showing " + shownItems.size() + (shownItems.size() == 1 ? " item" : " items"), color);
        }
    }

    private void rowSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shownItems.size()) {
            return;
        }
        Item item = shownItems.get(row);
        selectedName = item.name;
        categoryBox.setSelectedItem(item.category);
        nameField.setText(item.name);
        descriptionField.setText(item.description);
        priceField.setText(priceText(item.price));
        availableBox.setSelectedIndex(item.available ? 0 : 1);
        chosenPicture = null;
        showPicture();
    }

    private String priceText(double price) {
        if (price == Math.floor(price)) {
            return String.valueOf((long) price);
        }
        return String.valueOf(price);
    }

    private void choosePicture() {
        File file = UI.choosePicture(this);
        if (file != null) {
            chosenPicture = file;
            showPicture();
        }
    }

    private void showPicture() {
        ImageIcon icon = null;
        if (chosenPicture != null) {
            icon = UI.iconOfFile(chosenPicture, 78);
        } else if (selectedName != null) {
            icon = UI.itemIcon(selectedName, 78);
        }
        pictureLabel.setIcon(icon);
        pictureLabel.setText(icon == null ? "No picture" : "");
    }

    private void clearForm() {
        loading = true;
        table.clearSelection();
        loading = false;
        selectedName = null;
        chosenPicture = null;
        nameField.setText("");
        descriptionField.setText("");
        priceField.setText("");
        availableBox.setSelectedIndex(0);
        if (categoryBox.getItemCount() > 0) {
            categoryBox.setSelectedIndex(0);
        }
        UI.markField(nameField, false);
        UI.markField(descriptionField, false);
        UI.markField(priceField, false);
        showPicture();
    }

    private void say(String text, Color textColor) {
        statusLabel.setText(text);
        statusLabel.setForeground(textColor);
    }

    private String checkForm() {
        if (categoryBox.getItemCount() == 0) {
            badField = null;
            return "There is no category yet. Please add a category first.";
        }
        badField = nameField;
        String error = Checks.itemName(nameField.getText().trim());
        if (error == null) {
            badField = descriptionField;
            error = Checks.description(descriptionField.getText().trim());
        }
        if (error == null) {
            badField = priceField;
            error = Checks.price(priceField.getText().trim());
        }
        return error;
    }

    private void fail(String error) {
        if (badField != null) {
            UI.markField(badField, true);
            badField.requestFocusInWindow();
        }
        say(error, Theme.ERROR);
    }

    private void addItem() {
        String error = checkForm();
        String name = nameField.getText().trim();
        if (error == null) {
            error = AdminController.addItem((String) categoryBox.getSelectedItem(), name,
                    descriptionField.getText().trim(), Double.parseDouble(priceField.getText().trim()),
                    availableBox.getSelectedIndex() == 0);
            badField = nameField;
        }
        if (error != null) {
            fail(error);
            return;
        }
        if (chosenPicture != null && !UI.saveItemPicture(chosenPicture, name)) {
            UI.warn(this, "The item was saved, but its picture could not be saved.");
        }
        clearForm();
        showItems();
        say("Item \"" + name + "\" was added.", Theme.SUCCESS);
    }

    private void updateItem() {
        if (selectedName == null) {
            UI.warn(this, "Please select an item from the table first.");
            return;
        }
        String error = checkForm();
        String name = nameField.getText().trim();
        if (error == null) {
            error = AdminController.updateItem(selectedName, (String) categoryBox.getSelectedItem(), name,
                    descriptionField.getText().trim(), Double.parseDouble(priceField.getText().trim()),
                    availableBox.getSelectedIndex() == 0);
            badField = nameField;
        }
        if (error != null) {
            fail(error);
            return;
        }
        if (!name.equals(selectedName)) {
            UI.copyItemPicture(selectedName, name);
        }
        if (chosenPicture != null && !UI.saveItemPicture(chosenPicture, name)) {
            UI.warn(this, "The item was saved, but its picture could not be saved.");
        }
        clearForm();
        showItems();
        say("Item \"" + name + "\" was updated.", Theme.SUCCESS);
    }

    private void deleteItem() {
        if (selectedName == null) {
            UI.warn(this, "Please select an item from the table first.");
            return;
        }
        if (!UI.confirm(this, "Do you want to delete the item \"" + selectedName + "\"?")) {
            return;
        }
        String name = selectedName;
        String error = AdminController.deleteItem(name);
        if (error != null) {
            say(error, Theme.ERROR);
            return;
        }
        clearForm();
        showItems();
        say("Item \"" + name + "\" was deleted.", Theme.SUCCESS);
    }
}

class ViewCategoriesItemsScreen extends BaseScreen {
    private static final long serialVersionUID = 1L;

    private DefaultListModel<String> categoryModel = new DefaultListModel<String>();
    private JList<String> categoryList = new JList<String>(categoryModel);
    private JTextField searchField = UI.field();
    private JComboBox<String> availabilityBox = UI.combo("All Items", "Available Only", "Out of Stock Only");
    private JComboBox<String> priceBox = UI.combo("All Prices", "Under Rs. 300", "Rs. 300 - 500", "Above Rs. 500");
    private DefaultTableModel tableModel = UI.tableModel("Item Name", "Description", "Price (Rs.)", "Availability");
    private JTable table = UI.table(tableModel, color);
    private JLabel statusLabel = UI.label(" ", Font.BOLD, 12, color);

    private JLabel previewPicture = new JLabel();
    private JLabel previewName = UI.label(" ", Font.BOLD, 13, Theme.TEXT);
    private JLabel previewPrice = UI.label(" ", Font.BOLD, 13, color);
    private JLabel previewState = UI.label(" ", Font.BOLD, 12, Theme.HINT);

    private ArrayList<Item> shownItems = new ArrayList<Item>();
    private boolean loading = false;

    public ViewCategoriesItemsScreen() {
        super("View Categories and Items", Theme.ORANGE, 1);

        content.add(makeCategoryCard(), BorderLayout.WEST);
        content.add(makeRightSide(), BorderLayout.CENTER);

        addLeft("HOME", Theme.SECONDARY, e -> Navigator.showHome(this));
        addLeft("RESET FILTERS", Theme.SECONDARY, e -> resetFilters());
        addRight("VIEW DETAILS", Theme.BLUE, e -> showDetails());
        addRight("SELECT ITEMS", color, e -> selectItems());

        fillCategories();
        showItems();
    }

    private JPanel makeCategoryCard() {
        JPanel card = UI.card("BAKERY CATEGORIES", color, new BorderLayout(0, 8));
        card.setPreferredSize(new Dimension(230, 100));

        categoryList.setFixedCellHeight(36);
        categoryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        categoryList.setCellRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, false);
                setFont(Theme.font(Font.PLAIN, 13));
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setIconTextGap(10);
                if (index == 0) {
                    setIcon(UI.logoIcon(30));
                } else {
                    setIcon(UI.categoryIcon(BakeryData.CATEGORIES.get(index - 1), 30));
                }
                setBackground(selected ? color : Color.WHITE);
                if (selected) {
                    setForeground(Color.WHITE);
                } else if (value.toString().endsWith("(0)")) {
                    setForeground(Theme.HINT);
                } else {
                    setForeground(Theme.TEXT);
                }
                return this;
            }
        });
        categoryList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !loading) {
                showItems();
            }
        });

        card.add(UI.scroll(categoryList), BorderLayout.CENTER);
        card.add(UI.note("Select a category to see its items.", 190), BorderLayout.SOUTH);
        return card;
    }

    private JPanel makeRightSide() {
        JPanel right = UI.panel(new BorderLayout(0, 12));
        right.add(makeFilterCard(), BorderLayout.NORTH);
        right.add(makeItemsCard(), BorderLayout.CENTER);
        return right;
    }

    private JPanel makeFilterCard() {
        JPanel card = UI.card("SEARCH AND FILTER", color, new BorderLayout(14, 0));
        JPanel form = UI.panel(new GridBagLayout());

        searchField.setToolTipText("Type a part of an item name, for example: cake");
        UI.onChange(searchField, () -> {
            if (!loading) {
                showItems();
            }
        });
        availabilityBox.addActionListener(e -> {
            if (!loading) {
                showItems();
            }
        });
        priceBox.addActionListener(e -> {
            if (!loading) {
                showItems();
            }
        });

        UI.put(form, UI.formLabel("Search Item:"), 0, 0, 1, 0.12);
        UI.put(form, searchField, 1, 0, 3, 0.88);
        UI.put(form, UI.formLabel("Availability:"), 0, 1, 1, 0.12);
        UI.put(form, availabilityBox, 1, 1, 1, 0.38);
        UI.put(form, UI.formLabel("Price Range:"), 2, 1, 1, 0.12);
        UI.put(form, priceBox, 3, 1, 1, 0.38);

        card.add(form, BorderLayout.CENTER);
        card.add(makePreview(), BorderLayout.EAST);
        return card;
    }

    private JPanel makePreview() {
        JPanel box = UI.panel(new BorderLayout(10, 0), Color.WHITE);
        box.setPreferredSize(new Dimension(285, 96));
        box.setBorder(BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder(Theme.LINE, 1, true), new EmptyBorder(4, 8, 4, 8)));

        previewPicture.setPreferredSize(new Dimension(84, 84));
        box.add(previewPicture, BorderLayout.WEST);

        JPanel texts = UI.panel(new GridLayout(3, 1, 0, 0));
        texts.add(previewName);
        texts.add(previewPrice);
        texts.add(previewState);
        box.add(texts, BorderLayout.CENTER);

        updatePreview();
        return box;
    }

    private void updatePreview() {
        Item item = selectedItem();
        if (item == null) {
            previewPicture.setIcon(UI.logoIcon(76));
            previewName.setText("Select an item");
            previewPrice.setText("to see its picture");
            previewPrice.setForeground(Theme.HINT);
            previewState.setText(" ");
            return;
        }
        previewPicture.setIcon(UI.itemIcon(item.name, 84));
        previewName.setText(item.name);
        previewPrice.setText(UI.money(item.price));
        previewPrice.setForeground(color);
        previewState.setText(item.availabilityText());
        previewState.setForeground(item.available ? Theme.SUCCESS : Theme.ERROR);
    }

    private JPanel makeItemsCard() {
        JPanel card = UI.card("BAKERY ITEMS", color, new BorderLayout(0, 6));

        int[] widths = {150, 250, 90, 100};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updatePreview();
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showDetails();
                }
            }
        });

        card.add(UI.scroll(table), BorderLayout.CENTER);
        card.add(statusLabel, BorderLayout.SOUTH);
        return card;
    }

    private void fillCategories() {
        loading = true;
        categoryModel.clear();
        categoryModel.addElement("All Categories (" + BakeryData.countItems(null) + ")");
        for (int i = 0; i < BakeryData.CATEGORIES.size(); i++) {
            String name = BakeryData.CATEGORIES.get(i);
            categoryModel.addElement(name + " (" + BakeryData.countItems(name) + ")");
        }
        categoryList.setSelectedIndex(0);
        loading = false;
    }

    private void showItems() {
        tableModel.setRowCount(0);
        shownItems.clear();

        String search = searchField.getText().trim();
        String error = Checks.search(search);
        if (error != null) {
            say(error, Theme.ERROR);
            return;
        }

        int categoryIndex = categoryList.getSelectedIndex();
        String category = "";
        String categoryName = "all categories";
        if (categoryIndex > 0) {
            category = BakeryData.CATEGORIES.get(categoryIndex - 1);
            categoryName = category;
        }

        int available = 0;
        for (int i = 0; i < BakeryData.ITEMS.size(); i++) {
            Item item = BakeryData.ITEMS.get(i);
            if (!category.isEmpty() && !item.category.equals(category)) {
                continue;
            }
            if (!item.name.toLowerCase().contains(search.toLowerCase())) {
                continue;
            }
            if (availabilityBox.getSelectedIndex() == 1 && !item.available) {
                continue;
            }
            if (availabilityBox.getSelectedIndex() == 2 && item.available) {
                continue;
            }
            if (!priceIsInRange(item.price)) {
                continue;
            }
            shownItems.add(item);
            tableModel.addRow(new Object[]{item.name, item.description, item.price, item.availabilityText()});
            if (item.available) {
                available++;
            }
        }

        if (shownItems.isEmpty()) {
            say("No item available.", Theme.ERROR);
        } else {
            int shown = shownItems.size();
            say("Showing " + shown + (shown == 1 ? " item" : " items") + " in " + categoryName
                    + "   |   " + available + " available, " + (shown - available) + " out of stock", color);
        }
    }

    private boolean priceIsInRange(double price) {
        int choice = priceBox.getSelectedIndex();
        if (choice == 1) {
            return price < 300;
        } else if (choice == 2) {
            return price >= 300 && price <= 500;
        } else if (choice == 3) {
            return price > 500;
        }
        return true;
    }

    private void say(String text, Color textColor) {
        statusLabel.setText(text);
        statusLabel.setForeground(textColor);
    }

    private void resetFilters() {
        loading = true;
        searchField.setText("");
        availabilityBox.setSelectedIndex(0);
        priceBox.setSelectedIndex(0);
        categoryList.setSelectedIndex(0);
        loading = false;
        showItems();
    }

    private Item selectedItem() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shownItems.size()) {
            return null;
        }
        return shownItems.get(row);
    }

    private void showDetails() {
        Item item = selectedItem();
        if (item == null) {
            UI.warn(this, "Please select an item from the table first.");
            return;
        }
        String text = "Item Name: " + item.name
                + "\nCategory: " + item.category
                + "\nDescription: " + item.description
                + "\nPrice: " + UI.money(item.price)
                + "\nAvailability: " + item.availabilityText();
        if (!item.available) {
            text = text + "\n\nThis item is currently out of stock.";
        }
        UI.infoWithPicture(this, text, UI.itemIcon(item.name, 96));
    }

    private void selectItems() {
        Item item = selectedItem();
        if (item != null) {
            if (!item.available) {
                UI.warn(this, item.name + " is out of stock.\nPlease choose an available item.");
                return;
            }
            OrderData.addItem(item.name, item.price, 1);
        }
        Navigator.showSelectItems(this);
    }
}

class SelectItemsScreen extends BaseScreen {
    private static final long serialVersionUID = 1L;
    private static final int MAX_QUANTITY = 20;

    private JComboBox<String> categoryBox = UI.combo(categoryNames());
    private DefaultTableModel menuModel = UI.tableModel("Item Name", "Price (Rs.)");
    private JTable menuTable = UI.table(menuModel, color);
    private JSpinner quantitySpinner = UI.spinner();
    private DefaultTableModel orderModel = UI.tableModel("Item Name", "Price (Rs.)", "Qty", "Subtotal (Rs.)");
    private JTable orderTable = UI.table(orderModel, color);
    private JLabel totalLabel = UI.label(" ", Font.BOLD, 15, Theme.TEXT);
    private JLabel statusLabel = UI.label(" ", Font.BOLD, 12, color);

    private ArrayList<Item> menuItems = new ArrayList<Item>();

    public SelectItemsScreen() {
        super("Select Items", Theme.GREEN, 2);

        content.add(makeMenuCard(), BorderLayout.WEST);
        content.add(makeOrderCard(), BorderLayout.CENTER);

        addLeft("BACK TO MENU", Theme.SECONDARY, e -> Navigator.showCategories(this));
        addRight("CONTINUE TO DELIVERY AREA", color, e -> continueToDeliveryArea());

        showMenu();
        showOrder();
    }

    private static String[] categoryNames() {
        String[] names = new String[BakeryData.CATEGORIES.size() + 1];
        names[0] = "All Categories";
        for (int i = 0; i < BakeryData.CATEGORIES.size(); i++) {
            names[i + 1] = BakeryData.CATEGORIES.get(i);
        }
        return names;
    }

    private JPanel makeMenuCard() {
        JPanel card = UI.card("AVAILABLE ITEMS", color, new BorderLayout(0, 8));
        card.setPreferredSize(new Dimension(380, 100));

        categoryBox.addActionListener(e -> showMenu());
        JPanel top = UI.panel(new BorderLayout(8, 0));
        top.add(UI.formLabel("Category:"), BorderLayout.WEST);
        top.add(categoryBox, BorderLayout.CENTER);

        menuTable.getColumnModel().getColumn(0).setPreferredWidth(220);
        menuTable.getColumnModel().getColumn(1).setPreferredWidth(90);

        JButton addButton = UI.button("ADD TO ORDER", color);
        addButton.addActionListener(e -> addToOrder());
        JPanel bottom = UI.panel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bottom.add(UI.formLabel("Quantity:"));
        bottom.add(quantitySpinner);
        bottom.add(addButton);

        card.add(top, BorderLayout.NORTH);
        card.add(UI.scroll(menuTable), BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private JPanel makeOrderCard() {
        JPanel card = UI.card("YOUR ORDER LIST", color, new BorderLayout(0, 8));

        int[] widths = {180, 80, 50, 100};
        for (int i = 0; i < widths.length; i++) {
            orderTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JButton plus = UI.smallButton("+ 1", color);
        plus.addActionListener(e -> changeQuantity(1));
        JButton minus = UI.smallButton("- 1", color);
        minus.addActionListener(e -> changeQuantity(-1));
        JButton remove = UI.smallButton("REMOVE", Theme.ERROR);
        remove.addActionListener(e -> removeSelected());
        JButton clear = UI.smallButton("CLEAR ALL", Theme.SECONDARY);
        clear.addActionListener(e -> clearAll());

        JPanel buttons = UI.panel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.add(plus);
        buttons.add(minus);
        buttons.add(remove);
        buttons.add(clear);

        JPanel south = UI.panel(new BorderLayout(0, 6));
        south.add(buttons, BorderLayout.NORTH);
        south.add(totalLabel, BorderLayout.CENTER);
        south.add(statusLabel, BorderLayout.SOUTH);

        card.add(UI.scroll(orderTable), BorderLayout.CENTER);
        card.add(south, BorderLayout.SOUTH);
        return card;
    }

    private void showMenu() {
        menuModel.setRowCount(0);
        menuItems.clear();
        int index = categoryBox.getSelectedIndex();
        for (int i = 0; i < BakeryData.ITEMS.size(); i++) {
            Item item = BakeryData.ITEMS.get(i);
            boolean sameCategory = index <= 0 || item.category.equals(BakeryData.CATEGORIES.get(index - 1));
            if (sameCategory && item.available) {
                menuItems.add(item);
                menuModel.addRow(new Object[]{item.name, item.price});
            }
        }
        if (menuItems.isEmpty()) {
            say("No item available in this category.", Theme.ERROR);
        } else {
            say(" ", color);
        }
    }

    private void showOrder() {
        int selected = orderTable.getSelectedRow();
        orderModel.setRowCount(0);
        for (int i = 0; i < OrderData.items.size(); i++) {
            OrderItem line = OrderData.items.get(i);
            orderModel.addRow(new Object[]{line.name, line.price, line.quantity, line.total()});
        }
        if (selected >= 0 && selected < orderModel.getRowCount()) {
            orderTable.setRowSelectionInterval(selected, selected);
        }
        totalLabel.setText("Items Total:  " + UI.money(OrderData.itemsTotal()));
        refreshHeader();
    }

    private void say(String text, Color textColor) {
        statusLabel.setText(text);
        statusLabel.setForeground(textColor);
    }

    private void addToOrder() {
        int row = menuTable.getSelectedRow();
        if (row < 0) {
            UI.warn(this, "Please select an item from the list first.");
            return;
        }
        Item item = menuItems.get(row);
        int quantity = (Integer) quantitySpinner.getValue();

        OrderItem old = OrderData.findItem(item.name);
        int newTotal = quantity + (old == null ? 0 : old.quantity);
        if (newTotal > MAX_QUANTITY) {
            UI.warn(this, "You can order at most " + MAX_QUANTITY + " pieces of one item.");
            return;
        }

        OrderData.addItem(item.name, item.price, quantity);
        showOrder();
        say(quantity + " x " + item.name + " added to your order.", Theme.SUCCESS);
    }

    private void changeQuantity(int change) {
        int row = orderTable.getSelectedRow();
        if (row < 0) {
            UI.warn(this, "Please select an item in your order list first.");
            return;
        }
        OrderItem line = OrderData.items.get(row);
        int newQuantity = line.quantity + change;
        if (newQuantity > MAX_QUANTITY) {
            UI.warn(this, "You can order at most " + MAX_QUANTITY + " pieces of one item.");
            return;
        }
        if (newQuantity < 1) {
            UI.warn(this, "The quantity cannot be less than 1.\nUse REMOVE to delete the item.");
            return;
        }
        line.quantity = newQuantity;
        showOrder();
    }

    private void removeSelected() {
        int row = orderTable.getSelectedRow();
        if (row < 0) {
            UI.warn(this, "Please select an item in your order list first.");
            return;
        }
        String name = OrderData.items.get(row).name;
        OrderData.items.remove(row);
        showOrder();
        say(name + " removed from your order.", color);
    }

    private void clearAll() {
        if (!OrderData.hasItems()) {
            UI.warn(this, "Your order list is already empty.");
            return;
        }
        if (UI.confirm(this, "Do you want to remove all items from your order?")) {
            OrderData.items.clear();
            showOrder();
            say("Your order list is empty.", color);
        }
    }

    private void continueToDeliveryArea() {
        if (!OrderData.hasItems()) {
            UI.warn(this, "Your order list is empty.\nPlease add at least one item.");
            return;
        }
        Navigator.showDeliveryArea(this);
    }
}

class SelectDeliveryAreaScreen extends BaseScreen {
    private static final long serialVersionUID = 1L;

    private JComboBox<String> zoneBox;
    private JTextField searchField = UI.field();
    private JTextField houseField = UI.field();
    private JTextField streetField = UI.field();
    private DefaultTableModel areaModel = UI.tableModel("Area Name", "Zone");
    private JTable areaTable = UI.table(areaModel, color);
    private JLabel listStatus = UI.label(" ", Font.BOLD, 12, color);
    private JLabel selectedLabel = UI.label("None selected", Font.BOLD, 13, Theme.HINT);
    private JLabel messageLabel = UI.label(" ", Font.BOLD, 12, color);

    private JLabel orderValue = UI.valueLabel("-");
    private JLabel areaValue = UI.valueLabel("-");
    private JLabel statusValue = UI.valueLabel("-");
    private JLabel chargesValue = UI.valueLabel("-");
    private JLabel totalValue = UI.valueLabel("-");

    private ArrayList<Area> shownAreas = new ArrayList<Area>();
    private boolean loading = false;
    private boolean saved = false;

    public SelectDeliveryAreaScreen() {
        super("Select Delivery Area", Theme.BLUE, 3);

        content.add(makeAreasCard(), BorderLayout.WEST);
        JPanel right = UI.panel(new BorderLayout(0, 12));
        right.add(makeAddressCard(), BorderLayout.NORTH);
        right.add(makeResultCard(), BorderLayout.CENTER);
        content.add(right, BorderLayout.CENTER);

        addLeft("BACK TO ITEMS", Theme.SECONDARY, e -> Navigator.showSelectItems(this));
        addLeft("CANCEL", Theme.ERROR, e -> cancel());
        addRight("CONTINUE TO PLACE ORDER", color, e -> continueOrder());

        showAreas();
        restoreSavedArea();
    }

    private JPanel makeAreasCard() {
        JPanel card = UI.card("DELIVERY AREAS", color, new BorderLayout(0, 8));
        card.setPreferredSize(new Dimension(360, 100));

        ArrayList<String> zones = BakeryData.zones();
        String[] zoneNames = new String[zones.size() + 1];
        zoneNames[0] = "All Zones";
        for (int i = 0; i < zones.size(); i++) {
            zoneNames[i + 1] = zones.get(i);
        }
        zoneBox = UI.combo(zoneNames);
        zoneBox.addActionListener(e -> {
            if (!loading) {
                showAreas();
            }
        });

        searchField.setToolTipText("Type a part of an area name, for example: F-7 or bahria");
        UI.onChange(searchField, () -> {
            if (!loading) {
                showAreas();
            }
        });

        JPanel filters = UI.panel(new GridBagLayout());
        UI.addRow(filters, 0, "Zone:", zoneBox);
        UI.addRow(filters, 1, "Search Area:", searchField);

        areaTable.getColumnModel().getColumn(0).setPreferredWidth(140);
        areaTable.getColumnModel().getColumn(1).setPreferredWidth(170);
        areaTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !loading) {
                selectionChanged();
            }
        });

        card.add(filters, BorderLayout.NORTH);
        card.add(UI.scroll(areaTable), BorderLayout.CENTER);
        card.add(listStatus, BorderLayout.SOUTH);
        return card;
    }

    private JPanel makeAddressCard() {
        JPanel card = UI.card("ADDRESS DETAILS", color, new GridBagLayout());

        houseField.setToolTipText("For example: 12 or 12-B");
        streetField.setToolTipText("For example: Street 5");
        UI.onChange(houseField, () -> inputChanged());
        UI.onChange(streetField, () -> inputChanged());

        JButton submit = UI.button("SUBMIT DETAILS", color);
        submit.addActionListener(e -> submit());
        JButton clear = UI.button("CLEAR", Theme.SECONDARY);
        clear.addActionListener(e -> clearAll());
        JPanel buttons = UI.panel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(submit);
        buttons.add(clear);

        UI.addRow(card, 0, "Selected Area:", selectedLabel);
        UI.addRow(card, 1, "House Number:", houseField);
        UI.addRow(card, 2, "Street:", streetField);
        UI.put(card, messageLabel, 0, 3, 2, 1.0);
        UI.put(card, buttons, 0, 4, 2, 1.0);
        return card;
    }

    private JPanel makeResultCard() {
        JPanel card = UI.card("DELIVERY INFORMATION", color, new BorderLayout(0, 8));
        JPanel grid = UI.panel(new GridBagLayout());

        orderValue.setText(UI.money(OrderData.itemsTotal()));
        UI.addRow(grid, 0, "Items Total:", orderValue);
        UI.addRow(grid, 1, "Area Name:", areaValue);
        UI.addRow(grid, 2, "Area Status:", statusValue);
        UI.addRow(grid, 3, "Delivery Charges:", chargesValue);
        UI.addRow(grid, 4, "Total With Delivery:", totalValue);

        card.add(grid, BorderLayout.NORTH);
        card.add(UI.note("The area status and the delivery charges are shown after you click SUBMIT DETAILS.", 380),
                BorderLayout.SOUTH);
        return card;
    }

    private void showAreas() {
        String search = searchField.getText().trim();
        String zone = (String) zoneBox.getSelectedItem();
        String error = Checks.search(search);

        loading = true;
        areaModel.setRowCount(0);
        shownAreas.clear();
        if (error == null) {
            for (int i = 0; i < BakeryData.AREAS.size(); i++) {
                Area area = BakeryData.AREAS.get(i);
                boolean sameZone = zone.equals("All Zones") || area.zone.equals(zone);
                boolean sameText = area.name.toLowerCase().contains(search.toLowerCase());
                if (sameZone && sameText) {
                    shownAreas.add(area);
                    areaModel.addRow(new Object[]{area.name, area.zone});
                }
            }
        }
        loading = false;

        if (error != null) {
            listStatus.setText("Invalid search. Use letters, numbers or spaces only.");
            listStatus.setForeground(Theme.ERROR);
        } else if (shownAreas.isEmpty()) {
            listStatus.setText("No area found.");
            listStatus.setForeground(Theme.ERROR);
        } else {
            listStatus.setText("Showing " + shownAreas.size() + " of " + BakeryData.AREAS.size() + " areas");
            listStatus.setForeground(color);
        }
        selectionChanged();
    }

    private void restoreSavedArea() {
        if (!OrderData.hasArea()) {
            return;
        }
        loading = true;
        houseField.setText(OrderData.house);
        streetField.setText(OrderData.street);
        for (int i = 0; i < shownAreas.size(); i++) {
            if (shownAreas.get(i).name.equals(OrderData.area)) {
                areaTable.setRowSelectionInterval(i, i);
                areaTable.scrollRectToVisible(areaTable.getCellRect(i, 0, true));
                selectedLabel.setText(OrderData.area);
                selectedLabel.setForeground(color);
                showResult(shownAreas.get(i), true);
            }
        }
        loading = false;
        saved = true;
        say("Delivery area is saved with your order.", Theme.SUCCESS);
    }

    private Area selectedArea() {
        int row = areaTable.getSelectedRow();
        if (row < 0 || row >= shownAreas.size()) {
            return null;
        }
        return shownAreas.get(row);
    }

    private void selectionChanged() {
        Area area = selectedArea();
        if (area == null) {
            selectedLabel.setText("None selected");
            selectedLabel.setForeground(Theme.HINT);
        } else {
            selectedLabel.setText(area.name);
            selectedLabel.setForeground(color);
        }
        inputChanged();
    }

    private void inputChanged() {
        if (loading) {
            return;
        }
        UI.markField(houseField, false);
        UI.markField(streetField, false);
        clearResult();
        saved = false;
        say(" ", color);
    }

    private void showResult(Area area, boolean valid) {
        areaValue.setText(area.name);
        statusValue.setText(valid ? "Valid" : "Not Valid");
        statusValue.setForeground(valid ? Theme.SUCCESS : Theme.ERROR);
        chargesValue.setText(valid ? UI.money(area.charges) : "-");
        totalValue.setText(valid ? UI.money(OrderData.itemsTotal() + area.charges) : "-");
    }

    private void clearResult() {
        JLabel[] labels = {areaValue, statusValue, chargesValue, totalValue};
        for (int i = 0; i < labels.length; i++) {
            labels[i].setText("-");
            labels[i].setForeground(Theme.TEXT);
        }
    }

    private void say(String text, Color textColor) {
        messageLabel.setText("<html><body style='width:330px'>" + text + "</body></html>");
        messageLabel.setForeground(textColor);
    }

    private void submit() {
        Area area = selectedArea();
        if (area == null) {
            UI.warn(this, "Please select a delivery area from the list first.");
            return;
        }

        if (!area.delivers) {
            saved = false;
            showResult(area, false);
            say("Delivery is not available in " + area.name + ". Please select another area.", Theme.ERROR);
            UI.warn(this, "Delivery is not available in " + area.name + ".\nPlease select another area.");
            return;
        }

        String house = houseField.getText().trim();
        String street = streetField.getText().trim();
        String error = Checks.house(house);
        JTextField badField = houseField;
        if (error == null) {
            error = Checks.street(street);
            badField = streetField;
        }
        if (error != null) {
            saved = false;
            clearResult();
            UI.markField(badField, true);
            badField.requestFocusInWindow();
            say(error, Theme.ERROR);
            UI.warn(this, error);
            return;
        }

        OrderData.area = area.name;
        OrderData.house = house;
        OrderData.street = street;
        OrderData.deliveryCharges = area.charges;
        saved = true;
        showResult(area, true);
        say("Delivery area saved with your order.", Theme.SUCCESS);
    }

    private void clearAll() {
        loading = true;
        houseField.setText("");
        streetField.setText("");
        searchField.setText("");
        zoneBox.setSelectedIndex(0);
        loading = false;
        showAreas();
    }

    private void cancel() {
        if (UI.confirm(this, "Do you want to cancel selecting the delivery area?")) {
            OrderData.clearArea();
            Navigator.showSelectItems(this);
        }
    }

    private void continueOrder() {
        if (!saved) {
            UI.warn(this, "Please select an area, enter the address details and click SUBMIT DETAILS first.");
            return;
        }
        Navigator.showPlaceOrder(this);
    }
}

class PlaceOrderScreen extends BaseScreen {
    private static final long serialVersionUID = 1L;

    private JTextField nameField = UI.field();
    private JTextField phoneField = UI.field();
    private JTextField houseField = UI.field();
    private JTextField streetField = UI.field();
    private JTextField cityField = UI.field();
    private JComboBox<String> dateBox = UI.combo();
    private JComboBox<String> timeBox = UI.combo();
    private JLabel messageLabel = UI.label(" ", Font.BOLD, 12, color);

    private JButton backButton, changeButton, cancelButton, homeButton;
    private JButton bookButton, placeButton, paymentButton;

    private ArrayList<LocalDate> dates = new ArrayList<LocalDate>();
    private ArrayList<LocalTime> times = new ArrayList<LocalTime>();
    private boolean loading = false;
    private boolean placed = false;

    public PlaceOrderScreen() {
        super("Place Order", Theme.RASPBERRY, 4);

        content.add(new OrderSummaryCard(color), BorderLayout.WEST);
        JPanel right = UI.panel(new BorderLayout(0, 12));
        right.add(makeDetailsCard(), BorderLayout.NORTH);
        right.add(makeScheduleCard(), BorderLayout.CENTER);
        content.add(right, BorderLayout.CENTER);

        backButton = addLeft("BACK TO AREA", Theme.SECONDARY, e -> {
            rememberNameAndPhone();
            Navigator.showDeliveryArea(this);
        });
        changeButton = addLeft("CHANGE ORDER", Theme.SECONDARY, e -> {
            rememberNameAndPhone();
            Navigator.showSelectItems(this);
        });
        cancelButton = addLeft("CANCEL ORDER", Theme.ERROR, e -> cancelOrder());
        homeButton = addLeft("HOME", Theme.SECONDARY, e -> Navigator.showHome(this));
        homeButton.setVisible(false);
        bookButton = addRight("BOOK ORDER FOR LATER", Theme.PURPLE, e -> bookForLater());
        placeButton = addRight("PLACE ORDER", color, e -> placeOrder());
        paymentButton = addRight("GO TO PAYMENT", Theme.TEAL, e -> Navigator.showPayment(this));
        paymentButton.setVisible(false);

        nameField.setText(OrderData.customerName);
        phoneField.setText(OrderData.phone);
        houseField.setText(OrderData.house);
        streetField.setText(OrderData.street);
        cityField.setText("Islamabad");

        fillDates();
    }

    private JPanel makeDetailsCard() {
        JPanel card = UI.card("DELIVERY DETAILS", color, new GridBagLayout());

        nameField.setToolTipText("For example: Ali Khan");
        phoneField.setToolTipText("For example: 0312-3456789");
        houseField.setToolTipText("For example: 12 or 12-B");
        streetField.setToolTipText("For example: Street 5");
        cityField.setToolTipText("The bakery delivers only in Islamabad");
        JTextField[] fields = {nameField, phoneField, houseField, streetField, cityField};
        for (int i = 0; i < fields.length; i++) {
            UI.onChange(fields[i], () -> inputChanged());
        }

        JLabel areaValue = UI.label(OrderData.area, Font.BOLD, 13, color);

        UI.put(card, UI.formLabel("Customer Name:"), 0, 0, 1, 0.15);
        UI.put(card, nameField, 1, 0, 1, 0.35);
        UI.put(card, UI.formLabel("Phone Number:"), 2, 0, 1, 0.15);
        UI.put(card, phoneField, 3, 0, 1, 0.35);
        UI.put(card, UI.formLabel("House Number:"), 0, 1, 1, 0.15);
        UI.put(card, houseField, 1, 1, 1, 0.35);
        UI.put(card, UI.formLabel("Street:"), 2, 1, 1, 0.15);
        UI.put(card, streetField, 3, 1, 1, 0.35);
        UI.put(card, UI.formLabel("City:"), 0, 2, 1, 0.15);
        UI.put(card, cityField, 1, 2, 1, 0.35);
        UI.put(card, UI.formLabel("Delivery Area:"), 2, 2, 1, 0.15);
        UI.put(card, areaValue, 3, 2, 1, 0.35);
        UI.put(card, messageLabel, 0, 3, 4, 1.0);
        return card;
    }

    private JPanel makeScheduleCard() {
        JPanel card = UI.card("DELIVERY DATE AND TIME", color, new GridBagLayout());

        dateBox.addActionListener(e -> {
            if (!loading) {
                fillTimes();
            }
        });

        UI.put(card, UI.formLabel("Delivery Date:"), 0, 0, 1, 0.15);
        UI.put(card, dateBox, 1, 0, 1, 0.35);
        UI.put(card, UI.formLabel("Delivery Time:"), 2, 0, 1, 0.15);
        UI.put(card, timeBox, 3, 0, 1, 0.35);
        UI.put(card, UI.note("The bakery delivers from " + Schedule.openingText() + ".<br>"
                + "Please choose a time at least " + Schedule.LEAD_HOURS + " hours from now.<br>"
                + "This screen is for delivery within the next " + Schedule.PLACE_DAYS + " days. "
                + "For a later day use BOOK ORDER FOR LATER.", 520), 0, 1, 4, 1.0);

        JPanel holder = UI.panel(new BorderLayout());
        holder.add(card, BorderLayout.NORTH);
        return holder;
    }

    private void fillDates() {
        LocalDateTime earliest = LocalDateTime.now().plusHours(Schedule.LEAD_HOURS);
        dates.clear();
        ArrayList<String> labels = new ArrayList<String>();
        for (int i = 0; i <= Schedule.PLACE_DAYS; i++) {
            LocalDate day = LocalDate.now().plusDays(i);
            if (!Schedule.slots(day, earliest).isEmpty()) {
                dates.add(day);
                labels.add(day.format(Schedule.DAY));
            }
        }
        loading = true;
        dateBox.setModel(new DefaultComboBoxModel<String>(labels.toArray(new String[0])));
        loading = false;
        fillTimes();
    }

    private void fillTimes() {
        times.clear();
        ArrayList<String> labels = new ArrayList<String>();
        int index = dateBox.getSelectedIndex();
        if (index >= 0 && index < dates.size()) {
            LocalDateTime earliest = LocalDateTime.now().plusHours(Schedule.LEAD_HOURS);
            times.addAll(Schedule.slots(dates.get(index), earliest));
        }
        for (int i = 0; i < times.size(); i++) {
            labels.add(times.get(i).format(Schedule.CLOCK));
        }
        timeBox.setModel(new DefaultComboBoxModel<String>(labels.toArray(new String[0])));
    }

    private LocalDateTime selectedWhen() {
        int d = dateBox.getSelectedIndex();
        int t = timeBox.getSelectedIndex();
        if (d < 0 || d >= dates.size() || t < 0 || t >= times.size()) {
            return null;
        }
        return LocalDateTime.of(dates.get(d), times.get(t));
    }

    private void placeOrder() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String house = houseField.getText().trim();
        String street = streetField.getText().trim();
        String city = cityField.getText().trim();

        JTextField badField = nameField;
        String error = Checks.name(name);
        if (error == null) {
            badField = phoneField;
            error = Checks.phone(phone);
        }
        if (error == null) {
            badField = houseField;
            error = Checks.house(house);
        }
        if (error == null) {
            badField = streetField;
            error = Checks.street(street);
        }
        if (error == null) {
            badField = cityField;
            error = Checks.city(city);
        }
        if (error != null) {
            UI.markField(badField, true);
            badField.requestFocusInWindow();
            say(error, Theme.ERROR);
            UI.warn(this, error);
            return;
        }

        LocalDateTime when = selectedWhen();
        if (when == null) {
            UI.warn(this, "Please select a delivery date and time.");
            return;
        }
        if (when.isBefore(LocalDateTime.now().plusHours(Schedule.LEAD_HOURS))) {
            fillDates();
            error = "The selected time is too close. Please choose a time at least " + Schedule.LEAD_HOURS + " hours from now.";
            say(error, Theme.ERROR);
            UI.warn(this, error);
            return;
        }

        OrderData.customerName = name;
        OrderData.phone = phone;
        OrderData.house = house;
        OrderData.street = street;
        OrderData.orderType = "Placed now";
        OrderData.orderStatus = "Placed";
        OrderData.deliveryWhen = when.format(Schedule.DAY) + " at " + when.format(Schedule.CLOCK);
        OrderController.saveOrder();
        placed = true;
        showPlacedState();

        UI.info(this, "Your order is placed!\n\n"
                + "Order ID: " + OrderData.orderId
                + "\nOrder Status: " + OrderData.orderStatus
                + "\nCustomer: " + name
                + "\nDelivery Address: " + OrderData.address()
                + "\nDelivery: " + OrderData.deliveryWhen
                + "\nTotal Amount: " + UI.money(OrderData.orderTotal())
                + "\n\nPlease go to payment.");
    }

    private void showPlacedState() {
        JComponent[] inputs = {nameField, phoneField, houseField, streetField, cityField, dateBox, timeBox};
        for (int i = 0; i < inputs.length; i++) {
            inputs[i].setEnabled(false);
        }
        JButton[] hide = {backButton, changeButton, cancelButton, bookButton, placeButton};
        for (int i = 0; i < hide.length; i++) {
            hide[i].setVisible(false);
        }
        homeButton.setVisible(true);
        paymentButton.setVisible(true);
        say("Order " + OrderData.orderId + " is placed. Click GO TO PAYMENT to pay.", Theme.SUCCESS);
    }

    private void bookForLater() {
        OrderData.customerName = nameField.getText().trim();
        OrderData.phone = phoneField.getText().trim();
        OrderData.house = houseField.getText().trim();
        OrderData.street = streetField.getText().trim();
        Navigator.showBookOrder(this);
    }

    private void rememberNameAndPhone() {
        OrderData.customerName = nameField.getText().trim();
        OrderData.phone = phoneField.getText().trim();
    }

    private void cancelOrder() {
        if (UI.confirm(this, "Do you want to cancel this order?\nThe order will not be created.")) {
            OrderData.clear();
            Navigator.showHome(this);
        }
    }

    private void inputChanged() {
        JTextField[] fields = {nameField, phoneField, houseField, streetField, cityField};
        for (int i = 0; i < fields.length; i++) {
            UI.markField(fields[i], false);
        }
        if (!placed) {
            say(" ", color);
        }
    }

    private void say(String text, Color textColor) {
        messageLabel.setText("<html><body style='width:520px'>" + text + "</body></html>");
        messageLabel.setForeground(textColor);
    }
}

class BookOrderScreen extends BaseScreen {
    private static final long serialVersionUID = 1L;

    private JTextField nameField = UI.field();
    private JTextField phoneField = UI.field();
    private JTextField houseField = UI.field();
    private JTextField streetField = UI.field();
    private JTextField cityField = UI.field();
    private JComboBox<String> dateBox = UI.combo();
    private JComboBox<String> timeBox = UI.combo();
    private JLabel messageLabel = UI.label(" ", Font.BOLD, 12, color);
    private JLabel orderIdValue = UI.valueLabel("Generated after booking");
    private JLabel statusValue = UI.valueLabel("Not Booked");

    private JButton backButton, changeButton, cancelButton, homeButton;
    private JButton bookButton, paymentButton;

    private ArrayList<LocalDate> dates = new ArrayList<LocalDate>();
    private ArrayList<LocalTime> times = new ArrayList<LocalTime>();
    private boolean loading = false;
    private boolean booked = false;

    public BookOrderScreen() {
        super("Book Order", Theme.PURPLE, 4);

        content.add(new OrderSummaryCard(color), BorderLayout.WEST);

        JPanel lower = UI.panel(new BorderLayout(0, 12));
        lower.add(makeDeadlineCard(), BorderLayout.NORTH);
        lower.add(makeConfirmationCard(), BorderLayout.CENTER);
        JPanel right = UI.panel(new BorderLayout(0, 12));
        right.add(makeDetailsCard(), BorderLayout.NORTH);
        right.add(lower, BorderLayout.CENTER);
        content.add(right, BorderLayout.CENTER);

        backButton = addLeft("BACK TO AREA", Theme.SECONDARY, e -> {
            rememberNameAndPhone();
            Navigator.showDeliveryArea(this);
        });
        changeButton = addLeft("CHANGE ORDER", Theme.SECONDARY, e -> {
            rememberNameAndPhone();
            Navigator.showSelectItems(this);
        });
        cancelButton = addLeft("CANCEL ORDER", Theme.ERROR, e -> cancelOrder());
        homeButton = addLeft("HOME", Theme.SECONDARY, e -> Navigator.showHome(this));
        homeButton.setVisible(false);
        bookButton = addRight("BOOK ORDER", color, e -> bookOrder());
        paymentButton = addRight("GO TO PAYMENT", Theme.TEAL, e -> Navigator.showPayment(this));
        paymentButton.setVisible(false);

        nameField.setText(OrderData.customerName);
        phoneField.setText(OrderData.phone);
        houseField.setText(OrderData.house);
        streetField.setText(OrderData.street);
        cityField.setText("Islamabad");

        fillDates();
    }

    private JPanel makeDetailsCard() {
        JPanel card = UI.card("CUSTOMER DELIVERY DETAILS", color, new GridBagLayout());

        nameField.setToolTipText("For example: Ali Khan");
        phoneField.setToolTipText("For example: 0312-3456789");
        houseField.setToolTipText("For example: 12 or 12-B");
        streetField.setToolTipText("For example: Street 5");
        cityField.setToolTipText("The bakery delivers only in Islamabad");
        JTextField[] fields = {nameField, phoneField, houseField, streetField, cityField};
        for (int i = 0; i < fields.length; i++) {
            UI.onChange(fields[i], () -> inputChanged());
        }

        UI.put(card, UI.formLabel("Customer Name:"), 0, 0, 1, 0.15);
        UI.put(card, nameField, 1, 0, 1, 0.35);
        UI.put(card, UI.formLabel("Phone Number:"), 2, 0, 1, 0.15);
        UI.put(card, phoneField, 3, 0, 1, 0.35);
        UI.put(card, UI.formLabel("House Number:"), 0, 1, 1, 0.15);
        UI.put(card, houseField, 1, 1, 1, 0.35);
        UI.put(card, UI.formLabel("Street:"), 2, 1, 1, 0.15);
        UI.put(card, streetField, 3, 1, 1, 0.35);
        UI.put(card, UI.formLabel("City:"), 0, 2, 1, 0.15);
        UI.put(card, cityField, 1, 2, 1, 0.35);
        UI.put(card, UI.formLabel("Delivery Area:"), 2, 2, 1, 0.15);
        UI.put(card, UI.label(OrderData.area, Font.BOLD, 13, color), 3, 2, 1, 0.35);
        return card;
    }

    private JPanel makeDeadlineCard() {
        JPanel card = UI.card("ORDER DEADLINE", color, new GridBagLayout());

        dateBox.addActionListener(e -> {
            if (!loading) {
                fillTimes();
            }
        });

        UI.put(card, UI.formLabel("Delivery Date:"), 0, 0, 1, 0.15);
        UI.put(card, dateBox, 1, 0, 1, 0.35);
        UI.put(card, UI.formLabel("Delivery Time:"), 2, 0, 1, 0.15);
        UI.put(card, timeBox, 3, 0, 1, 0.35);
        UI.put(card, UI.note("Booking is for delivery " + Schedule.BOOK_FROM + " to " + Schedule.BOOK_TO
                + " days from today, between " + Schedule.openingText() + ".", 520), 0, 1, 4, 1.0);
        return card;
    }

    private JPanel makeConfirmationCard() {
        JPanel card = UI.card("BOOKING CONFIRMATION", color, new GridBagLayout());
        UI.put(card, UI.formLabel("Order ID:"), 0, 0, 1, 0.15);
        UI.put(card, orderIdValue, 1, 0, 1, 0.35);
        UI.put(card, UI.formLabel("Order Status:"), 2, 0, 1, 0.15);
        UI.put(card, statusValue, 3, 0, 1, 0.35);
        UI.put(card, messageLabel, 0, 1, 4, 1.0);

        JPanel holder = UI.panel(new BorderLayout());
        holder.add(card, BorderLayout.NORTH);
        return holder;
    }

    private void fillDates() {
        dates.clear();
        ArrayList<String> labels = new ArrayList<String>();
        for (int i = Schedule.BOOK_FROM; i <= Schedule.BOOK_TO; i++) {
            LocalDate day = LocalDate.now().plusDays(i);
            dates.add(day);
            labels.add(day.format(Schedule.DAY));
        }
        loading = true;
        dateBox.setModel(new DefaultComboBoxModel<String>(labels.toArray(new String[0])));
        loading = false;
        fillTimes();
    }

    private void fillTimes() {
        times.clear();
        ArrayList<String> labels = new ArrayList<String>();
        int index = dateBox.getSelectedIndex();
        if (index >= 0 && index < dates.size()) {
            times.addAll(Schedule.slots(dates.get(index), LocalDateTime.MIN));
        }
        for (int i = 0; i < times.size(); i++) {
            labels.add(times.get(i).format(Schedule.CLOCK));
        }
        timeBox.setModel(new DefaultComboBoxModel<String>(labels.toArray(new String[0])));
    }

    private LocalDateTime selectedWhen() {
        int d = dateBox.getSelectedIndex();
        int t = timeBox.getSelectedIndex();
        if (d < 0 || d >= dates.size() || t < 0 || t >= times.size()) {
            return null;
        }
        return LocalDateTime.of(dates.get(d), times.get(t));
    }

    private void bookOrder() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String house = houseField.getText().trim();
        String street = streetField.getText().trim();
        String city = cityField.getText().trim();

        JTextField badField = nameField;
        String error = Checks.name(name);
        if (error == null) {
            badField = phoneField;
            error = Checks.phone(phone);
        }
        if (error == null) {
            badField = houseField;
            error = Checks.house(house);
        }
        if (error == null) {
            badField = streetField;
            error = Checks.street(street);
        }
        if (error == null) {
            badField = cityField;
            error = Checks.city(city);
        }
        if (error != null) {
            UI.markField(badField, true);
            badField.requestFocusInWindow();
            say(error, Theme.ERROR);
            UI.warn(this, error);
            return;
        }

        LocalDateTime when = selectedWhen();
        if (when == null) {
            UI.warn(this, "Please select the delivery date and time.");
            return;
        }
        long days = ChronoUnit.DAYS.between(LocalDate.now(), when.toLocalDate());
        if (days < Schedule.BOOK_FROM || days > Schedule.BOOK_TO) {
            error = "The deadline must be " + Schedule.BOOK_FROM + " to " + Schedule.BOOK_TO + " days from today.";
            say(error, Theme.ERROR);
            UI.warn(this, error);
            return;
        }

        OrderData.customerName = name;
        OrderData.phone = phone;
        OrderData.house = house;
        OrderData.street = street;
        OrderData.orderType = "Booked for later";
        OrderData.orderStatus = "Booked";
        OrderData.deliveryWhen = when.format(Schedule.DAY) + " at " + when.format(Schedule.CLOCK);
        OrderController.saveOrder();
        booked = true;
        showBookedState();

        UI.info(this, "Booking successful!\n\n"
                + "Order ID: " + OrderData.orderId
                + "\nOrder Status: " + OrderData.orderStatus
                + "\nDeadline: " + OrderData.deliveryWhen
                + "\nTotal Amount: " + UI.money(OrderData.orderTotal())
                + "\n\nYou can now go to payment.");
    }

    private void showBookedState() {
        JComponent[] inputs = {nameField, phoneField, houseField, streetField, cityField, dateBox, timeBox};
        for (int i = 0; i < inputs.length; i++) {
            inputs[i].setEnabled(false);
        }
        JButton[] hide = {backButton, changeButton, cancelButton, bookButton};
        for (int i = 0; i < hide.length; i++) {
            hide[i].setVisible(false);
        }
        homeButton.setVisible(true);
        paymentButton.setVisible(true);
        orderIdValue.setText(OrderData.orderId);
        statusValue.setText("Booked");
        statusValue.setForeground(Theme.SUCCESS);
        say("Order booked for " + OrderData.deliveryWhen + ". Click GO TO PAYMENT to pay.", Theme.SUCCESS);
    }

    private void rememberNameAndPhone() {
        OrderData.customerName = nameField.getText().trim();
        OrderData.phone = phoneField.getText().trim();
    }

    private void cancelOrder() {
        if (UI.confirm(this, "Do you want to cancel this booking?\nThe order will not be created.")) {
            OrderData.clear();
            Navigator.showHome(this);
        }
    }

    private void inputChanged() {
        JTextField[] fields = {nameField, phoneField, houseField, streetField, cityField};
        for (int i = 0; i < fields.length; i++) {
            UI.markField(fields[i], false);
        }
        if (!booked) {
            say(" ", color);
        }
    }

    private void say(String text, Color textColor) {
        messageLabel.setText("<html><body style='width:520px'>" + text + "</body></html>");
        messageLabel.setForeground(textColor);
    }
}

class PaymentScreen extends BaseScreen {
    private static final long serialVersionUID = 1L;

    private JComboBox<String> methodBox = UI.combo("Select Payment Method", "Credit Card", "Debit Card",
            "JazzCash", "EasyPaisa", "Bank Transfer");
    private JTextField detailsField = UI.field();
    private JLabel hintLabel = UI.note(Checks.paymentHint(""), 330);
    private JLabel messageLabel = UI.label(" ", Font.BOLD, 12, color);

    private JLabel paymentIdValue = UI.valueLabel("Not Generated");
    private JLabel statusValue = UI.valueLabel("Unpaid");
    private JLabel receiptValue = UI.valueLabel("Not Generated");
    private JLabel salesmanValue = UI.valueLabel("Not Assigned");

    private JButton payButton, cancelButton, homeButton, deliverButton;

    public PaymentScreen() {
        super("Make Payment", Theme.TEAL, 5);

        JPanel left = UI.panel(new BorderLayout(0, 12));
        left.add(makeSummaryCard(), BorderLayout.NORTH);
        left.add(makePaymentCard(), BorderLayout.CENTER);
        left.setPreferredSize(new Dimension(470, 100));

        JPanel right = UI.panel(new BorderLayout(0, 12));
        right.add(makeItemsCard(), BorderLayout.CENTER);
        right.add(makeConfirmationCard(), BorderLayout.SOUTH);

        content.add(left, BorderLayout.WEST);
        content.add(right, BorderLayout.CENTER);

        homeButton = addLeft("HOME", Theme.SECONDARY, e -> Navigator.showHome(this));
        cancelButton = addLeft("CANCEL PAYMENT", Theme.ERROR, e -> cancelPayment());
        payButton = addRight("PAY NOW", color, e -> payNow());
        deliverButton = addRight("GO TO DELIVER ORDER (STAFF)", Theme.CHOCOLATE, e -> Navigator.showDeliverOrder(this));
        deliverButton.setVisible(false);

        if (OrderData.paid) {
            showPaidState();
        }
    }

    private JPanel makeSummaryCard() {
        JPanel card = UI.card("ORDER SUMMARY", color, new GridBagLayout());
        UI.addRow(card, 0, "Order ID:", UI.valueLabel(OrderData.orderId));
        UI.addRow(card, 1, "Order Type:", UI.valueLabel(OrderData.orderType));
        UI.addRow(card, 2, "Delivery:", UI.valueLabel(OrderData.deliveryWhen));
        UI.addRow(card, 3, "Order Subtotal:", UI.valueLabel(UI.money(OrderData.orderTotal())));
        UI.addRow(card, 4, "Discount Amount:", UI.label(UI.money(OrderData.discount()), Font.BOLD, 13, Theme.SUCCESS));
        UI.addRow(card, 5, "Final Amount:", UI.label(UI.money(OrderData.finalAmount()), Font.BOLD, 18, color));
        UI.put(card, UI.note("A 10% discount is given when the order total is more than Rs. 1,000.", 420), 0, 6, 2, 1.0);
        return card;
    }

    private JPanel makePaymentCard() {
        JPanel card = UI.card("PAYMENT INFORMATION", color, new GridBagLayout());

        methodBox.addActionListener(e -> {
            hintLabel.setText(note(Checks.paymentHint(selectedMethod())));
            inputChanged();
        });
        UI.onChange(detailsField, () -> inputChanged());

        UI.addRow(card, 0, "Payment Method:", methodBox);
        UI.addRow(card, 1, "Payment Details:", detailsField);
        UI.put(card, hintLabel, 0, 2, 2, 1.0);
        UI.put(card, messageLabel, 0, 3, 2, 1.0);

        JPanel holder = UI.panel(new BorderLayout());
        holder.add(card, BorderLayout.NORTH);
        return holder;
    }

    private JPanel makeItemsCard() {
        JPanel card = UI.card("ORDER ITEMS", color, new BorderLayout());
        DefaultTableModel model = UI.tableModel("Item Name", "Qty", "Subtotal (Rs.)");
        for (int i = 0; i < OrderData.items.size(); i++) {
            OrderItem line = OrderData.items.get(i);
            model.addRow(new Object[]{line.name, line.quantity, line.total()});
        }
        JTable table = UI.table(model, color);
        table.getColumnModel().getColumn(0).setPreferredWidth(200);
        table.getColumnModel().getColumn(1).setPreferredWidth(50);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        card.add(UI.scroll(table), BorderLayout.CENTER);
        return card;
    }

    private JPanel makeConfirmationCard() {
        JPanel card = UI.card("PAYMENT CONFIRMATION", color, new GridBagLayout());
        UI.addRow(card, 0, "Payment ID:", paymentIdValue);
        UI.addRow(card, 1, "Payment Status:", statusValue);
        UI.addRow(card, 2, "Receipt Number:", receiptValue);
        UI.addRow(card, 3, "Salesman Name:", salesmanValue);
        return card;
    }

    private String selectedMethod() {
        if (methodBox.getSelectedIndex() == 0) {
            return "";
        }
        return (String) methodBox.getSelectedItem();
    }

    private void payNow() {
        if (OrderData.paid) {
            UI.warn(this, "This order is already paid.");
            return;
        }

        String method = selectedMethod();
        if (method.isEmpty()) {
            UI.warn(this, "Please select a payment method.");
            return;
        }

        String details = detailsField.getText().trim();

        if (details.equalsIgnoreCase("FAIL")) {
            OrderController.saveFailedPayment(method, details);
            statusValue.setText("Failed");
            statusValue.setForeground(Theme.ERROR);
            say("Payment failed. Please try again.", Theme.ERROR);
            UI.warn(this, "Payment Failed! Please try again.");
            return;
        }

        String error = Checks.paymentDetails(method, details);
        if (error != null) {
            UI.markField(detailsField, true);
            detailsField.requestFocusInWindow();
            say(error, Theme.ERROR);
            UI.warn(this, error);
            return;
        }

        OrderController.savePayment(method, details);
        showPaidState();

        UI.info(this, "Payment Successful!\n\n"
                + "Order ID: " + OrderData.orderId
                + "\nAmount Paid: " + UI.money(OrderData.finalAmount())
                + "\nPayment Method: " + method
                + "\nReceipt Number: " + OrderData.receiptNo
                + "\nSalesman: " + OrderData.salesman
                + "\n\nYour order is confirmed.");
    }

    private void showPaidState() {
        paymentIdValue.setText(OrderData.paymentId);
        statusValue.setText("Successful");
        statusValue.setForeground(Theme.SUCCESS);
        receiptValue.setText(OrderData.receiptNo);
        salesmanValue.setText(OrderData.salesman);
        methodBox.setSelectedItem(OrderData.paymentMethod);
        methodBox.setEnabled(false);
        detailsField.setEnabled(false);
        payButton.setVisible(false);
        cancelButton.setVisible(false);
        deliverButton.setVisible(true);
        say("Payment completed. Your order is confirmed.", Theme.SUCCESS);
    }

    private void cancelPayment() {
        if (UI.confirm(this, "Are you sure you want to cancel the payment?")) {
            UI.info(this, "Payment cancelled.\nYour order " + OrderData.orderId
                    + " is saved but not paid.\nYou can pay later from:  Order > Make Payment");
            Navigator.showHome(this);
        }
    }

    private void inputChanged() {
        UI.markField(detailsField, false);
        if (!OrderData.paid) {
            statusValue.setText("Unpaid");
            statusValue.setForeground(Theme.TEXT);
            say(" ", color);
        }
    }

    private void say(String text, Color textColor) {
        messageLabel.setText("<html><body style='width:420px'>" + text + "</body></html>");
        messageLabel.setForeground(textColor);
    }

    private String note(String text) {
        return "<html><body style='width:330px'>" + text + "</body></html>";
    }
}

class DeliverOrderScreen extends BaseScreen {
    private static final long serialVersionUID = 1L;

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

    private void setStatus(String status) {
        orderStatusValue.setText(status);
        if (!sample) {
            OrderController.saveDeliveryStatus(status);
        }
    }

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

    private void finish() {
        verifyButton.setVisible(false);
        deliverButton.setVisible(false);
        unavailableButton.setVisible(false);
        cancelButton.setVisible(false);
        newOrderButton.setVisible(true);
    }
}
