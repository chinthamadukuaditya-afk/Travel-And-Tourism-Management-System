package com.travel.tourism.ui;

import com.travel.tourism.model.Customer;
import com.travel.tourism.service.AuthService;
import com.travel.tourism.util.UIHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * RegisterFrame.java — UI class for new-user registration.
 *
 * <p>Presents a split-screen layout mirroring {@link LoginFrame}:
 * <ul>
 *   <li>Left half — branded gradient panel.</li>
 *   <li>Right half — scrollable registration form.</li>
 * </ul>
 *
 * <p>OOP Concepts demonstrated:
 * <ul>
 *   <li><b>Encapsulation</b> — private fields, validation logic hidden.</li>
 *   <li><b>Composition</b> — delegates to AuthService for registration.</li>
 *   <li><b>Event-driven programming</b> — listeners on buttons &amp; links.</li>
 * </ul>
 *
 * @author Travel & Tourism Team
 * @version 1.0
 */
public class RegisterFrame extends JFrame {

    /* ─── Form Fields ────────────────────────────────────────────── */
    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField phoneField;
    private JTextField addressField;
    private JTextField cityField;
    private JComboBox<String> countryCombo;
    private JButton registerButton;

    /** Maps field-name → error label for per-field validation messages. */
    private final Map<String, JLabel> errorLabels = new LinkedHashMap<>();

    /* ─── Service Layer ──────────────────────────────────────────── */
    private final AuthService authService;

    /** Common countries list for the combo-box. */
    private static final String[] COUNTRIES = {
            "Select Country", "India", "United States", "United Kingdom",
            "Canada", "Australia", "Germany", "France", "Japan",
            "Singapore", "UAE", "Brazil", "South Africa", "Italy",
            "Spain", "Thailand", "Malaysia", "Indonesia", "South Korea",
            "Mexico", "Netherlands", "Other"
    };

    /**
     * Constructs and displays the registration window.
     */
    public RegisterFrame() {
        authService = new AuthService();
        initializeFrame();
        buildUI();
        setVisible(true);
    }

    /* ================================================================
     *  FRAME INITIALIZATION
     * ================================================================ */

    /**
     * Configures basic JFrame properties.
     */
    private void initializeFrame() {
        setTitle("Travel & Tourism — Register");
        setSize(950, 650);
        setMinimumSize(new Dimension(850, 550));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setIconImage(UIHelper.getAppIcon());
    }

    /* ================================================================
     *  UI CONSTRUCTION
     * ================================================================ */

    /**
     * Builds the split layout — brand panel (left) + form panel (right).
     */
    private void buildUI() {
        JPanel rootPanel = new JPanel(new GridLayout(1, 2));
        rootPanel.add(createBrandPanel());
        rootPanel.add(createFormPanel());
        setContentPane(rootPanel);
    }

    /* ──────────────────────────────────────────────────────────────
     *  LEFT — Brand panel
     * ────────────────────────────────────────────────────────────── */

    /**
     * Creates the left branding panel with gradient, logo, and travel imagery text.
     *
     * @return branded JPanel
     */
    private JPanel createBrandPanel() {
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
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.07f));
                g2.setColor(Color.WHITE);
                g2.fillOval(-80, getHeight() - 250, 320, 320);
                g2.fillOval(getWidth() - 120, -60, 260, 260);
                g2.dispose();
            }
        };

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        // Logo
        JLabel logo = new JLabel("✈", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        logo.setForeground(Color.WHITE);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 30, 8, 30);
        panel.add(logo, gbc);

        // Title
        JLabel title = new JLabel("Travel & Tourism", SwingConstants.CENTER);
        title.setFont(UIHelper.TITLE_FONT.deriveFont(30f));
        title.setForeground(Color.WHITE);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 30, 4, 30);
        panel.add(title, gbc);

        // Tagline
        JLabel tagline = new JLabel("Begin Your Journey Today", SwingConstants.CENTER);
        tagline.setFont(UIHelper.SUBTITLE_FONT.deriveFont(Font.ITALIC, 15f));
        tagline.setForeground(new Color(200, 220, 255));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 30, 20, 30);
        panel.add(tagline, gbc);

        // Divider
        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setForeground(new Color(255, 255, 255, 80));
        sep.setPreferredSize(new Dimension(200, 2));
        gbc.gridy = 3;
        panel.add(sep, gbc);

        // Feature bullets
        String[] features = {"🗺️ Curated travel packages",
                             "🔒 Secure & trusted platform",
                             "🎯 Personalized experiences"};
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
     *  RIGHT — Registration form
     * ────────────────────────────────────────────────────────────── */

    /**
     * Creates the right-side registration form inside a scroll pane.
     *
     * @return scrollable form panel
     */
    private JPanel createFormPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UIHelper.BACKGROUND_COLOR);

        // Card container
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UIHelper.CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                UIHelper.createCardBorder(),
                new EmptyBorder(30, 35, 30, 35)));

        // Title
        JLabel titleLabel = new JLabel("Create Account");
        titleLabel.setFont(UIHelper.TITLE_FONT.deriveFont(26f));
        titleLabel.setForeground(UIHelper.PRIMARY_COLOR);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(4));

        JLabel subtitle = new JLabel("Fill in your details to get started");
        subtitle.setFont(UIHelper.BODY_FONT);
        subtitle.setForeground(UIHelper.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(subtitle);
        card.add(Box.createVerticalStrut(20));

        // --- Form fields (two-column grid for compactness) ---
        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setBackground(UIHelper.CARD_COLOR);
        formGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(3, 4, 3, 4);
        gc.weightx = 1.0;

        // Row 0 — Name
        nameField = UIHelper.createStyledTextField("Full Name");
        addFormRow(formGrid, gc, 0, 0, "Full Name *", nameField, "name");

        // Row 0 col 1 — Email
        emailField = UIHelper.createStyledTextField("Email Address");
        addFormRow(formGrid, gc, 0, 1, "Email Address *", emailField, "email");

        // Row 1 — Password
        passwordField = UIHelper.createStyledPasswordField("Min. 6 characters");
        addFormRow(formGrid, gc, 1, 0, "Password *", passwordField, "password");

        // Row 1 col 1 — Confirm Password
        confirmPasswordField = UIHelper.createStyledPasswordField("Re-enter password");
        addFormRow(formGrid, gc, 1, 1, "Confirm Password *", confirmPasswordField, "confirmPassword");

        // Row 2 — Phone
        phoneField = UIHelper.createStyledTextField("e.g. +91 9876543210");
        addFormRow(formGrid, gc, 2, 0, "Phone Number *", phoneField, "phone");

        // Row 2 col 1 — City
        cityField = UIHelper.createStyledTextField("City");
        addFormRow(formGrid, gc, 2, 1, "City *", cityField, "city");

        // Row 3 — Address (full width)
        addressField = UIHelper.createStyledTextField("Street address");
        gc.gridx = 0; gc.gridy = 9; gc.gridwidth = 2;
        JLabel addrLbl = new JLabel("Address *");
        addrLbl.setFont(UIHelper.LABEL_FONT);
        addrLbl.setForeground(UIHelper.TEXT_PRIMARY);
        formGrid.add(addrLbl, gc);
        gc.gridy = 10;
        formGrid.add(addressField, gc);
        JLabel addrErr = new JLabel(" ");
        addrErr.setFont(UIHelper.SMALL_FONT);
        addrErr.setForeground(UIHelper.DANGER_COLOR);
        addrErr.setVisible(false);
        errorLabels.put("address", addrErr);
        gc.gridy = 11;
        formGrid.add(addrErr, gc);
        gc.gridwidth = 1;

        // Row 4 — Country (full width)
        countryCombo = new JComboBox<>(COUNTRIES);
        countryCombo.setFont(UIHelper.BODY_FONT);
        countryCombo.setPreferredSize(new Dimension(0, 36));
        gc.gridx = 0; gc.gridy = 12; gc.gridwidth = 2;
        JLabel countryLbl = new JLabel("Country *");
        countryLbl.setFont(UIHelper.LABEL_FONT);
        countryLbl.setForeground(UIHelper.TEXT_PRIMARY);
        formGrid.add(countryLbl, gc);
        gc.gridy = 13;
        formGrid.add(countryCombo, gc);
        JLabel countryErr = new JLabel(" ");
        countryErr.setFont(UIHelper.SMALL_FONT);
        countryErr.setForeground(UIHelper.DANGER_COLOR);
        countryErr.setVisible(false);
        errorLabels.put("country", countryErr);
        gc.gridy = 14;
        formGrid.add(countryErr, gc);
        gc.gridwidth = 1;

        card.add(formGrid);
        card.add(Box.createVerticalStrut(16));

        // Register button
        registerButton = UIHelper.createPrimaryButton("Create Account");
        registerButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        registerButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerButton.addActionListener(e -> performRegistration());
        card.add(registerButton);

        card.add(Box.createVerticalStrut(14));

        // Login link
        JPanel linkPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        linkPanel.setBackground(UIHelper.CARD_COLOR);
        linkPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel preLink = new JLabel("Already have an account? ");
        preLink.setFont(UIHelper.BODY_FONT);
        preLink.setForeground(UIHelper.TEXT_SECONDARY);
        linkPanel.add(preLink);

        JLabel loginLink = new JLabel("Login");
        loginLink.setFont(UIHelper.BODY_FONT.deriveFont(Font.BOLD));
        loginLink.setForeground(UIHelper.ACCENT_COLOR);
        loginLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                loginLink.setText("<html><u>Login</u></html>");
            }
            @Override
            public void mouseExited(MouseEvent e) {
                loginLink.setText("Login");
            }
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                new LoginFrame();
            }
        });
        linkPanel.add(loginLink);
        card.add(linkPanel);

        // Wrap card in scroll pane for smaller screens
        JScrollPane scrollPane = new JScrollPane(card);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(12);
        scrollPane.setPreferredSize(new Dimension(420, 560));

        wrapper.add(scrollPane);
        return wrapper;
    }

    /**
     * Adds a labelled form row (label → field → error label) into the grid.
     *
     * @param grid      the target grid panel
     * @param gc        shared GridBagConstraints
     * @param row       logical row index (each row takes 3 grid rows)
     * @param col       column (0 or 1)
     * @param labelText display label
     * @param field     the input component
     * @param errorKey  key for the per-field error map
     */
    private void addFormRow(JPanel grid, GridBagConstraints gc,
                            int row, int col,
                            String labelText, JComponent field, String errorKey) {
        int baseRow = row * 3;

        // Label
        gc.gridx = col;
        gc.gridy = baseRow;
        JLabel label = new JLabel(labelText);
        label.setFont(UIHelper.LABEL_FONT);
        label.setForeground(UIHelper.TEXT_PRIMARY);
        grid.add(label, gc);

        // Field
        gc.gridy = baseRow + 1;
        field.setPreferredSize(new Dimension(0, 36));
        grid.add(field, gc);

        // Error label
        gc.gridy = baseRow + 2;
        JLabel errLabel = new JLabel(" ");
        errLabel.setFont(UIHelper.SMALL_FONT);
        errLabel.setForeground(UIHelper.DANGER_COLOR);
        errLabel.setVisible(false);
        grid.add(errLabel, gc);
        errorLabels.put(errorKey, errLabel);
    }

    /* ================================================================
     *  VALIDATION & REGISTRATION
     * ================================================================ */

    /**
     * Validates every form field, shows per-field error labels, and if valid
     * calls {@link AuthService#register(Customer)} on a background thread.
     */
    private void performRegistration() {
        // Clear previous errors
        errorLabels.values().forEach(l -> l.setVisible(false));
        boolean valid = true;

        // Name
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showFieldError("name", "Name is required.");
            valid = false;
        }

        // Email
        String email = emailField.getText().trim();
        if (email.isEmpty()) {
            showFieldError("email", "Email is required.");
            valid = false;
        } else if (!email.matches("^[\\w.%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            showFieldError("email", "Enter a valid email address.");
            valid = false;
        }

        // Password
        String password = new String(passwordField.getPassword());
        if (password.isEmpty()) {
            showFieldError("password", "Password is required.");
            valid = false;
        } else if (password.length() < 6) {
            showFieldError("password", "Password must be at least 6 characters.");
            valid = false;
        }

        // Confirm password
        String confirmPassword = new String(confirmPasswordField.getPassword());
        if (confirmPassword.isEmpty()) {
            showFieldError("confirmPassword", "Please confirm your password.");
            valid = false;
        } else if (!confirmPassword.equals(password)) {
            showFieldError("confirmPassword", "Passwords do not match.");
            valid = false;
        }

        // Phone
        String phone = phoneField.getText().trim();
        if (phone.isEmpty()) {
            showFieldError("phone", "Phone number is required.");
            valid = false;
        } else if (!phone.matches("^[+]?[0-9\\s-]{7,15}$")) {
            showFieldError("phone", "Enter a valid phone number.");
            valid = false;
        }

        // Address
        String address = addressField.getText().trim();
        if (address.isEmpty()) {
            showFieldError("address", "Address is required.");
            valid = false;
        }

        // City
        String city = cityField.getText().trim();
        if (city.isEmpty()) {
            showFieldError("city", "City is required.");
            valid = false;
        }

        // Country
        String country = (String) countryCombo.getSelectedItem();
        if (country == null || country.equals("Select Country")) {
            showFieldError("country", "Please select a country.");
            valid = false;
        }

        if (!valid) return;

        // Build customer object
        Customer customer = new Customer();
        customer.setName(name);
        customer.setEmail(email);
        customer.setPassword(password);          // AuthService will hash it
        customer.setPhone(phone);
        customer.setAddress(address);
        customer.setCity(city);
        customer.setCountry(country);

        // Disable button
        registerButton.setEnabled(false);
        registerButton.setText("Creating account...");

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                authService.register(customer);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get(); // propagate exceptions
                    UIHelper.showSuccess(RegisterFrame.this,
                            "Account created successfully!\nYou can now login.");
                    dispose();
                    new LoginFrame();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    UIHelper.showError(RegisterFrame.this,
                            cause.getMessage() != null
                                    ? cause.getMessage()
                                    : "Registration failed. Please try again.");
                    registerButton.setEnabled(true);
                    registerButton.setText("Create Account");
                }
            }
        };
        worker.execute();
    }

    /**
     * Displays a validation error for a specific form field.
     *
     * @param key     the error-label map key
     * @param message the error text
     */
    private void showFieldError(String key, String message) {
        JLabel label = errorLabels.get(key);
        if (label != null) {
            label.setText(message);
            label.setVisible(true);
        }
    }
}
