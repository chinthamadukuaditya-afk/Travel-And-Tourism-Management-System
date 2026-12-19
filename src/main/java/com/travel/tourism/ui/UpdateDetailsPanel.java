package com.travel.tourism.ui;

import com.travel.tourism.model.Customer;
import com.travel.tourism.service.AuthService;
import com.travel.tourism.util.UIHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * UpdateDetailsPanel.java — UI class for editing customer profile and changing password.
 *
 * <p>Contains two card sections:
 * <ol>
 *   <li><b>Personal Information</b> — editable name, phone, address, city, country.</li>
 *   <li><b>Change Password</b> — current + new + confirm password fields.</li>
 * </ol>
 *
 * <p>OOP Concepts demonstrated:
 * <ul>
 *   <li><b>Encapsulation</b> — private fields; controlled mutation through service layer.</li>
 *   <li><b>Callback pattern</b> — Runnable callback to refresh parent dashboard.</li>
 *   <li><b>Composition</b> — delegates to AuthService.</li>
 * </ul>
 *
 * @author Travel & Tourism Team
 * @version 1.0
 */
public class UpdateDetailsPanel extends JPanel {

    /* ─── Profile Fields ─────────────────────────────────────────── */
    private JTextField nameField;
    private JTextField phoneField;
    private JTextField addressField;
    private JTextField cityField;
    private JComboBox<String> countryCombo;
    private JButton saveButton;

    /* ─── Password Fields ────────────────────────────────────────── */
    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;
    private JButton changePasswordButton;

    /* ─── State ──────────────────────────────────────────────────── */
    private Customer customer;
    private final Runnable refreshCallback;
    private final AuthService authService;

    /** Countries list matching RegisterFrame. */
    private static final String[] COUNTRIES = {
            "Select Country", "India", "United States", "United Kingdom",
            "Canada", "Australia", "Germany", "France", "Japan",
            "Singapore", "UAE", "Brazil", "South Africa", "Italy",
            "Spain", "Thailand", "Malaysia", "Indonesia", "South Korea",
            "Mexico", "Netherlands", "Other"
    };

    /**
     * Constructs the update panel.
     *
     * @param customer        the currently logged-in customer
     * @param refreshCallback a Runnable invoked after a successful profile update
     *                        so the dashboard can refresh the welcome text and
     *                        PersonalDetailsPanel
     */
    public UpdateDetailsPanel(Customer customer, Runnable refreshCallback) {
        this.customer = customer;
        this.refreshCallback = refreshCallback;
        this.authService = new AuthService();

        setLayout(new BorderLayout());
        setBackground(UIHelper.BACKGROUND_COLOR);
        buildUI();
    }

    /* ================================================================
     *  PUBLIC API
     * ================================================================ */

    /**
     * Re-populates all profile fields with updated customer data.
     *
     * @param customer the refreshed customer object
     */
    public void refreshData(Customer customer) {
        this.customer = customer;
        populateProfileFields();
    }

    /* ================================================================
     *  UI CONSTRUCTION
     * ================================================================ */

    /**
     * Builds the main scrollable layout containing two cards.
     */
    private void buildUI() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        mainPanel.add(createProfileCard());
        mainPanel.add(Box.createVerticalStrut(24));
        mainPanel.add(createPasswordCard());
        mainPanel.add(Box.createVerticalGlue());

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);
        add(scrollPane, BorderLayout.CENTER);
    }

    /* ──────────────────────────────────────────────────────────────
     *  Card 1 — Personal Information
     * ────────────────────────────────────────────────────────────── */

    /**
     * Creates the "Personal Information" card with editable profile fields.
     *
     * @return the profile card panel
     */
    private JPanel createProfileCard() {
        JPanel card = createCard();

        // Section title
        JLabel title = new JLabel("Update Profile");
        title.setFont(UIHelper.TITLE_FONT.deriveFont(22f));
        title.setForeground(UIHelper.PRIMARY_COLOR);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(4));

        JLabel subtitle = new JLabel("Personal Information");
        subtitle.setFont(UIHelper.BODY_FONT);
        subtitle.setForeground(UIHelper.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(subtitle);
        card.add(Box.createVerticalStrut(20));

        // Form grid — two columns
        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setBackground(UIHelper.CARD_COLOR);
        formGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(4, 6, 4, 6);
        gc.weightx = 1.0;

        // Name & Phone (row 0)
        nameField = UIHelper.createStyledTextField("");
        addField(formGrid, gc, 0, 0, "Full Name", nameField);

        phoneField = UIHelper.createStyledTextField("");
        addField(formGrid, gc, 0, 1, "Phone Number", phoneField);

        // City (row 1)
        cityField = UIHelper.createStyledTextField("");
        addField(formGrid, gc, 1, 0, "City", cityField);

        // Country (row 1 col 1)
        countryCombo = new JComboBox<>(COUNTRIES);
        countryCombo.setFont(UIHelper.BODY_FONT);
        countryCombo.setPreferredSize(new Dimension(0, 36));
        addField(formGrid, gc, 1, 1, "Country", countryCombo);

        // Address (full width, row 2)
        addressField = UIHelper.createStyledTextField("");
        gc.gridx = 0; gc.gridy = 4; gc.gridwidth = 2;
        JLabel addrLabel = new JLabel("Address");
        addrLabel.setFont(UIHelper.LABEL_FONT);
        addrLabel.setForeground(UIHelper.TEXT_PRIMARY);
        formGrid.add(addrLabel, gc);
        gc.gridy = 5;
        formGrid.add(addressField, gc);
        gc.gridwidth = 1;

        card.add(formGrid);
        card.add(Box.createVerticalStrut(20));

        // Save button
        saveButton = UIHelper.createPrimaryButton("Save Changes");
        saveButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveButton.setMaximumSize(new Dimension(200, 42));
        saveButton.addActionListener(e -> performProfileUpdate());
        card.add(saveButton);

        // Pre-fill fields
        populateProfileFields();

        card.setMaximumSize(new Dimension(700, 400));
        return card;
    }

    /* ──────────────────────────────────────────────────────────────
     *  Card 2 — Change Password
     * ────────────────────────────────────────────────────────────── */

    /**
     * Creates the "Change Password" card.
     *
     * @return the password card panel
     */
    private JPanel createPasswordCard() {
        JPanel card = createCard();

        JLabel title = new JLabel("Change Password");
        title.setFont(UIHelper.TITLE_FONT.deriveFont(22f));
        title.setForeground(UIHelper.PRIMARY_COLOR);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(4));

        JLabel subtitle = new JLabel("Update your login credentials");
        subtitle.setFont(UIHelper.BODY_FONT);
        subtitle.setForeground(UIHelper.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(subtitle);
        card.add(Box.createVerticalStrut(20));

        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setBackground(UIHelper.CARD_COLOR);
        formGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(4, 6, 4, 6);
        gc.weightx = 1.0;
        gc.gridwidth = 1;

        // Current password
        currentPasswordField = UIHelper.createStyledPasswordField("Current password");
        addField(formGrid, gc, 0, 0, "Current Password", currentPasswordField);

        // New password
        newPasswordField = UIHelper.createStyledPasswordField("Min. 6 characters");
        addField(formGrid, gc, 0, 1, "New Password", newPasswordField);

        // Confirm password (full width)
        confirmPasswordField = UIHelper.createStyledPasswordField("Re-enter new password");
        gc.gridx = 0; gc.gridy = 2; gc.gridwidth = 2;
        JLabel cLabel = new JLabel("Confirm New Password");
        cLabel.setFont(UIHelper.LABEL_FONT);
        cLabel.setForeground(UIHelper.TEXT_PRIMARY);
        formGrid.add(cLabel, gc);
        gc.gridy = 3;
        formGrid.add(confirmPasswordField, gc);
        gc.gridwidth = 1;

        card.add(formGrid);
        card.add(Box.createVerticalStrut(20));

        changePasswordButton = UIHelper.createPrimaryButton("Change Password");
        changePasswordButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        changePasswordButton.setMaximumSize(new Dimension(200, 42));
        changePasswordButton.addActionListener(e -> performPasswordChange());
        card.add(changePasswordButton);

        card.setMaximumSize(new Dimension(700, 320));
        return card;
    }

    /* ================================================================
     *  HELPERS
     * ================================================================ */

    /**
     * Creates a styled white card panel with border and padding.
     *
     * @return empty card JPanel
     */
    private JPanel createCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UIHelper.CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                UIHelper.createCardBorder(),
                new EmptyBorder(28, 36, 28, 36)));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        return card;
    }

    /**
     * Adds a label + field pair to a GridBagLayout panel.
     *
     * @param grid  target panel
     * @param gc    shared constraints
     * @param row   logical row (each takes 2 grid rows)
     * @param col   column index
     * @param label display label text
     * @param field the Swing component
     */
    private void addField(JPanel grid, GridBagConstraints gc,
                          int row, int col, String label, JComponent field) {
        int baseRow = row * 2;
        gc.gridx = col;
        gc.gridy = baseRow;

        JLabel lbl = new JLabel(label);
        lbl.setFont(UIHelper.LABEL_FONT);
        lbl.setForeground(UIHelper.TEXT_PRIMARY);
        grid.add(lbl, gc);

        gc.gridy = baseRow + 1;
        field.setPreferredSize(new Dimension(0, 36));
        grid.add(field, gc);
    }

    /**
     * Fills the profile fields with the current customer data.
     */
    private void populateProfileFields() {
        nameField.setText(customer.getName() != null ? customer.getName() : "");
        phoneField.setText(customer.getPhone() != null ? customer.getPhone() : "");
        addressField.setText(customer.getAddress() != null ? customer.getAddress() : "");
        cityField.setText(customer.getCity() != null ? customer.getCity() : "");
        selectCountry(customer.getCountry());
    }

    /**
     * Selects the matching country in the combo box, or defaults to first item.
     *
     * @param country the country string to select
     */
    private void selectCountry(String country) {
        if (country == null) {
            countryCombo.setSelectedIndex(0);
            return;
        }
        for (int i = 0; i < countryCombo.getItemCount(); i++) {
            if (countryCombo.getItemAt(i).equalsIgnoreCase(country)) {
                countryCombo.setSelectedIndex(i);
                return;
            }
        }
        countryCombo.setSelectedIndex(0);
    }

    /* ================================================================
     *  ACTION METHODS
     * ================================================================ */

    /**
     * Validates profile fields and calls {@link AuthService#updateProfile(Customer)}
     * on a background thread. On success, invokes the refresh callback.
     */
    private void performProfileUpdate() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String city = cityField.getText().trim();
        String country = (String) countryCombo.getSelectedItem();

        // Validation
        if (name.isEmpty()) {
            UIHelper.showError(this, "Name cannot be empty.");
            return;
        }
        if (phone.isEmpty()) {
            UIHelper.showError(this, "Phone number cannot be empty.");
            return;
        }
        if (!phone.matches("^[+]?[0-9\\s-]{7,15}$")) {
            UIHelper.showError(this, "Please enter a valid phone number.");
            return;
        }
        if (address.isEmpty()) {
            UIHelper.showError(this, "Address cannot be empty.");
            return;
        }
        if (city.isEmpty()) {
            UIHelper.showError(this, "City cannot be empty.");
            return;
        }
        if (country == null || country.equals("Select Country")) {
            UIHelper.showError(this, "Please select a country.");
            return;
        }

        // Update model
        customer.setName(name);
        customer.setPhone(phone);
        customer.setAddress(address);
        customer.setCity(city);
        customer.setCountry(country);

        saveButton.setEnabled(false);
        saveButton.setText("Saving...");

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                authService.updateProfile(customer);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    UIHelper.showSuccess(UpdateDetailsPanel.this,
                            "Profile updated successfully!");
                    if (refreshCallback != null) {
                        refreshCallback.run();
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    UIHelper.showError(UpdateDetailsPanel.this,
                            cause.getMessage() != null
                                    ? cause.getMessage()
                                    : "Failed to update profile.");
                } finally {
                    saveButton.setEnabled(true);
                    saveButton.setText("Save Changes");
                }
            }
        };
        worker.execute();
    }

    /**
     * Validates password fields and calls {@link AuthService#changePassword}
     * on a background thread. On success, clears all password fields.
     */
    private void performPasswordChange() {
        String current = new String(currentPasswordField.getPassword());
        String newPass = new String(newPasswordField.getPassword());
        String confirm = new String(confirmPasswordField.getPassword());

        if (current.isEmpty()) {
            UIHelper.showError(this, "Please enter your current password.");
            return;
        }
        if (newPass.isEmpty()) {
            UIHelper.showError(this, "Please enter a new password.");
            return;
        }
        if (newPass.length() < 6) {
            UIHelper.showError(this, "New password must be at least 6 characters.");
            return;
        }
        if (!newPass.equals(confirm)) {
            UIHelper.showError(this, "New passwords do not match.");
            return;
        }
        if (newPass.equals(current)) {
            UIHelper.showError(this, "New password must be different from current.");
            return;
        }

        changePasswordButton.setEnabled(false);
        changePasswordButton.setText("Changing...");

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                authService.changePassword(customer.getId(), current, newPass);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    UIHelper.showSuccess(UpdateDetailsPanel.this,
                            "Password changed successfully!");
                    // Clear password fields
                    currentPasswordField.setText("");
                    newPasswordField.setText("");
                    confirmPasswordField.setText("");
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    UIHelper.showError(UpdateDetailsPanel.this,
                            cause.getMessage() != null
                                    ? cause.getMessage()
                                    : "Failed to change password.");
                } finally {
                    changePasswordButton.setEnabled(true);
                    changePasswordButton.setText("Change Password");
                }
            }
        };
        worker.execute();
    }
}
