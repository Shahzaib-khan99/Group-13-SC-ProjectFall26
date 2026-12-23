import javax.swing.*;
import java.awt.*;
import java.util.function.BiConsumer;

public class SignUpCard extends Card {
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
