package com.travel.tourism.ui;

import com.travel.tourism.model.Customer;
import com.travel.tourism.service.AuthService;
import com.travel.tourism.util.UIHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * LoginFrame.java — UI class demonstrating event-driven programming with Swing.
 *
 * <p>This frame presents a split-screen login interface:
 * <ul>
 *   <li>Left half — branded gradient panel with app identity.</li>
 *   <li>Right half — login form with email / password fields.</li>
 * </ul>
 *
 * <p>OOP Concepts demonstrated:
 * <ul>
 *   <li><b>Encapsulation</b> — all fields are private; access via methods.</li>
 *   <li><b>Event-driven programming</b> — ActionListeners, KeyListeners.</li>
 *   <li><b>Composition</b> — delegates authentication to AuthService.</li>
 * </ul>
 *
 * @author Travel & Tourism Team
 * @version 1.0
 */
public class LoginFrame extends JFrame {

    /* ─── UI Components ──────────────────────────────────────────── */
    private JTextField emailField;
    private JPasswordField passwordField;
    private JLabel errorLabel;
    private JButton loginButton;

    /* ─── Service Layer ──────────────────────────────────────────── */
    private final AuthService authService;

    /**
     * Constructs and displays the login window.
     */
    public LoginFrame() {
        authService = new AuthService();
        initializeFrame();
        buildUI();
        setVisible(true);
    }

    /* ================================================================
     *  FRAME INITIALIZATION
     * ================================================================ */

    /**
     * Configures the JFrame properties — title, size, close operation, position.
     */
    private void initializeFrame() {
        setTitle("Travel & Tourism — Login");
        setSize(900, 600);
        setMinimumSize(new Dimension(800, 500));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);           // centre on screen
        setResizable(false);
        setIconImage(UIHelper.getAppIcon());
    }

    /* ================================================================
     *  UI CONSTRUCTION
     * ================================================================ */

    /**
     * Assembles the split-panel layout and adds it to the frame's content pane.
     */
    private void buildUI() {
        // Root panel — horizontal split
        JPanel rootPanel = new JPanel(new GridLayout(1, 2));
        rootPanel.add(createBrandPanel());
        rootPanel.add(createFormPanel());
        setContentPane(rootPanel);
    }

    /* ──────────────────────────────────────────────────────────────
     *  LEFT — Brand / gradient panel
     * ────────────────────────────────────────────────────────────── */

    /**
     * Creates the left branding panel with a gradient background, logo text,
     * tagline, and decorative elements.
     *
     * @return the fully-built branding JPanel
     */
    private JPanel createBrandPanel() {
        // Custom-painted gradient panel
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                        0, 0, UIHelper.PRIMARY_COLOR,
                        0, getHeight(), UIHelper.PRIMARY_DARK);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Decorative translucent circles
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.08f));
                g2.setColor(Color.WHITE);
                g2.fillOval(-60, -60, 300, 300);
                g2.fillOval(getWidth() - 150, getHeight() - 200, 280, 280);
                g2.fillOval(getWidth() / 2 - 50, getHeight() / 2 + 50, 160, 160);
                g2.dispose();
            }
        };

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(0, 30, 0, 30);
        gbc.anchor = GridBagConstraints.CENTER;

        // Airplane emoji / logo
        JLabel logo = new JLabel("✈", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 72));
        logo.setForeground(Color.WHITE);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 30, 10, 30);
        panel.add(logo, gbc);

        // App title
        JLabel title = new JLabel("Travel & Tourism", SwingConstants.CENTER);
        title.setFont(UIHelper.TITLE_FONT.deriveFont(32f));
        title.setForeground(Color.WHITE);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 30, 5, 30);
        panel.add(title, gbc);

        // Tagline
        JLabel tagline = new JLabel("Explore the World with Us", SwingConstants.CENTER);
        tagline.setFont(UIHelper.SUBTITLE_FONT.deriveFont(Font.ITALIC, 16f));
        tagline.setForeground(new Color(200, 220, 255));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 30, 20, 30);
        panel.add(tagline, gbc);

        // Decorative divider
        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setForeground(new Color(255, 255, 255, 80));
        sep.setPreferredSize(new Dimension(200, 2));
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(sep, gbc);

        // Feature bullets
        String[] features = {"🌍 Domestic & International Packages",
                             "💳 Secure Payments",
                             "📅 Easy Booking Management"};
        for (int i = 0; i < features.length; i++) {
            JLabel feat = new JLabel(features[i], SwingConstants.CENTER);
            feat.setFont(UIHelper.BODY_FONT);
            feat.setForeground(new Color(220, 230, 255));
            gbc.gridy = 4 + i;
            gbc.insets = new Insets(6, 30, 0, 30);
            panel.add(feat, gbc);
        }

        return panel;
    }

    /* ──────────────────────────────────────────────────────────────
     *  RIGHT — Login form panel
     * ────────────────────────────────────────────────────────────── */

    /**
     * Creates the right-side login form with email, password, login button,
     * error label, and registration link.
     *
     * @return the fully-built form JPanel
     */
    private JPanel createFormPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UIHelper.BACKGROUND_COLOR);

        // Inner card
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UIHelper.CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                UIHelper.createCardBorder(),
                new EmptyBorder(40, 45, 40, 45)));
        card.setPreferredSize(new Dimension(360, 420));
        card.setMaximumSize(new Dimension(360, 420));

        // Title
        JLabel welcomeLabel = new JLabel("Welcome Back!");
        welcomeLabel.setFont(UIHelper.TITLE_FONT.deriveFont(28f));
        welcomeLabel.setForeground(UIHelper.PRIMARY_COLOR);
        welcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(welcomeLabel);

        card.add(Box.createVerticalStrut(4));

        JLabel subtitle = new JLabel("Sign in to continue");
        subtitle.setFont(UIHelper.BODY_FONT);
        subtitle.setForeground(UIHelper.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(subtitle);

        card.add(Box.createVerticalStrut(28));

        // Email field
        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setFont(UIHelper.LABEL_FONT);
        emailLabel.setForeground(UIHelper.TEXT_PRIMARY);
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(emailLabel);
        card.add(Box.createVerticalStrut(6));

        emailField = UIHelper.createStyledTextField("Enter your email");
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(emailField);

        card.add(Box.createVerticalStrut(18));

        // Password field
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(UIHelper.LABEL_FONT);
        passLabel.setForeground(UIHelper.TEXT_PRIMARY);
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(passLabel);
        card.add(Box.createVerticalStrut(6));

        passwordField = UIHelper.createStyledPasswordField("Enter your password");
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        // Enter key triggers login
        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin();
                }
            }
        });
        card.add(passwordField);

        card.add(Box.createVerticalStrut(10));

        // Error label (initially hidden)
        errorLabel = new JLabel(" ");
        errorLabel.setFont(UIHelper.SMALL_FONT);
        errorLabel.setForeground(UIHelper.DANGER_COLOR);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        errorLabel.setVisible(false);
        card.add(errorLabel);

        card.add(Box.createVerticalStrut(10));

        // Login button
        loginButton = UIHelper.createPrimaryButton("Login");
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.addActionListener(e -> performLogin());
        card.add(loginButton);

        card.add(Box.createVerticalStrut(20));

        // Register link
        JPanel linkPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        linkPanel.setBackground(UIHelper.CARD_COLOR);
        linkPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel preLink = new JLabel("New user? ");
        preLink.setFont(UIHelper.BODY_FONT);
        preLink.setForeground(UIHelper.TEXT_SECONDARY);
        linkPanel.add(preLink);

        JLabel registerLink = new JLabel("Register here");
        registerLink.setFont(UIHelper.BODY_FONT.deriveFont(Font.BOLD));
        registerLink.setForeground(UIHelper.ACCENT_COLOR);
        registerLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        registerLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                registerLink.setText("<html><u>Register here</u></html>");
            }
            @Override
            public void mouseExited(MouseEvent e) {
                registerLink.setText("Register here");
            }
            @Override
            public void mouseClicked(MouseEvent e) {
                openRegisterFrame();
            }
        });
        linkPanel.add(registerLink);
        card.add(linkPanel);

        wrapper.add(card);
        return wrapper;
    }

    /* ================================================================
     *  ACTION METHODS
     * ================================================================ */

    /**
     * Validates inputs and attempts to authenticate via {@link AuthService}.
     * On success, disposes this frame and opens the {@link DashboardFrame}.
     * On failure, shows an error message.
     */
    private void performLogin() {
        // Reset error
        errorLabel.setVisible(false);

        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        // --- Input validation ---
        if (email.isEmpty() || password.isEmpty()) {
            showError("Please enter both email and password.");
            return;
        }
        if (!email.matches("^[\\w.%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            showError("Please enter a valid email address.");
            return;
        }

        // Disable button to prevent double-click
        loginButton.setEnabled(false);
        loginButton.setText("Signing in...");

        // Run authentication on background thread to keep UI responsive
        SwingWorker<Customer, Void> worker = new SwingWorker<>() {
            @Override
            protected Customer doInBackground() throws Exception {
                return authService.login(email, password);
            }

            @Override
            protected void done() {
                try {
                    Customer customer = get();
                    // Success — open dashboard
                    dispose();
                    new DashboardFrame(customer);
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    showError(cause.getMessage() != null
                            ? cause.getMessage()
                            : "Invalid email or password. Please try again.");
                    loginButton.setEnabled(true);
                    loginButton.setText("Login");
                }
            }
        };
        worker.execute();
    }

    /**
     * Displays an error message below the password field.
     *
     * @param message the error text to display
     */
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    /**
     * Disposes the current frame and opens the {@link RegisterFrame}.
     */
    private void openRegisterFrame() {
        dispose();
        new RegisterFrame();
    }
}
