import javax.swing.*;
import java.awt.*;

public class LoginScreen extends BaseScreen {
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
    private final JPanel formCards = new JPanel(cardLayout);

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
        card.setPreferredSize(new Dimension(410, 580));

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
        JLabel storageInfo = UI.label("Storage: " + Database.storageMode(), Font.BOLD, 11,
                Database.isJdbcConnected() ? Theme.SUCCESS : Theme.HINT);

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
        c.gridy = 13;
        c.insets = new Insets(8, 24, 8, 24);
        card.add(storageInfo, c);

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
