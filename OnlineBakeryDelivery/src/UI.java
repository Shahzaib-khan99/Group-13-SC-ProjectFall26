import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class UI {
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
        return ProjectPaths.directory("images/items");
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
        File file = ProjectPaths.file("images/" + fileName);
        if (file.isFile()) {
            try {
                return ImageIO.read(file);
            } catch (Exception e) {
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
            System.out.println("Image not found: " + fileName + " (keep the 'images' folder in the BakeryOrdering project folder)");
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
