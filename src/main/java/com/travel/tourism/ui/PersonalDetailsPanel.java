package com.travel.tourism.ui;

import com.travel.tourism.model.Customer;
import com.travel.tourism.util.UIHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;

/**
 * PersonalDetailsPanel.java — UI class for displaying logged-in customer details.
 *
 * <p>Renders all customer profile information inside a professional card layout
 * with alternating row backgrounds, bold labels, and a clean typographic hierarchy.</p>
 *
 * <p>OOP Concepts demonstrated:
 * <ul>
 *   <li><b>Encapsulation</b> — private rendering helpers; public refresh API.</li>
 *   <li><b>Single Responsibility</b> — only concerned with displaying data.</li>
 * </ul>
 *
 * @author Travel & Tourism Team
 * @version 1.0
 */
public class PersonalDetailsPanel extends JPanel {

    /** Formatter for "Member Since" display — e.g. "October 24, 2026". */
    private static final DateTimeFormatter DISPLAY_DATE_FMT =
            DateTimeFormatter.ofPattern("MMMM dd, yyyy");

    /** The container panel whose contents get rebuilt on refresh. */
    private final JPanel contentPanel;

    /** Currently displayed customer. */
    private Customer customer;

    /**
     * Constructs the panel for the given customer.
     *
     * @param customer the logged-in customer whose details are shown
     */
    public PersonalDetailsPanel(Customer customer) {
        this.customer = customer;
        setLayout(new BorderLayout());
        setBackground(UIHelper.BACKGROUND_COLOR);

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(UIHelper.BACKGROUND_COLOR);

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);
        add(scrollPane, BorderLayout.CENTER);

        buildContent();
    }

    /* ================================================================
     *  PUBLIC API
     * ================================================================ */

    /**
     * Refreshes the panel with updated customer data.
     *
     * @param customer the updated {@link Customer} object
     */
    public void refreshData(Customer customer) {
        this.customer = customer;
        buildContent();
    }

    /* ================================================================
     *  UI CONSTRUCTION
     * ================================================================ */

    /**
     * Rebuilds the entire card content from the current customer object.
     */
    private void buildContent() {
        contentPanel.removeAll();

        // Wrapper to centre the card
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UIHelper.BACKGROUND_COLOR);
        wrapper.setBorder(new EmptyBorder(30, 40, 30, 40));

        // Card
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UIHelper.CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                UIHelper.createCardBorder(),
                new EmptyBorder(30, 40, 30, 40)));
        card.setMaximumSize(new Dimension(650, Integer.MAX_VALUE));

        // --- Header section ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UIHelper.CARD_COLOR);
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Avatar circle with initials
        JPanel avatarPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIHelper.PRIMARY_COLOR);
                g2.fillOval(0, 0, 64, 64);
                g2.setColor(Color.WHITE);
                g2.setFont(UIHelper.TITLE_FONT.deriveFont(24f));
                String initials = getInitials(customer.getName());
                FontMetrics fm = g2.getFontMetrics();
                int x = (64 - fm.stringWidth(initials)) / 2;
                int y = (64 - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(initials, x, y);
                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(64, 64);
            }
        };
        avatarPanel.setOpaque(false);
        headerPanel.add(avatarPanel, BorderLayout.WEST);

        JPanel headerText = new JPanel();
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.setBackground(UIHelper.CARD_COLOR);
        headerText.setBorder(new EmptyBorder(6, 16, 6, 0));

        JLabel titleLabel = new JLabel("Personal Details");
        titleLabel.setFont(UIHelper.TITLE_FONT.deriveFont(24f));
        titleLabel.setForeground(UIHelper.PRIMARY_COLOR);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerText.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Your profile information");
        subtitleLabel.setFont(UIHelper.BODY_FONT);
        subtitleLabel.setForeground(UIHelper.TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerText.add(subtitleLabel);

        headerPanel.add(headerText, BorderLayout.CENTER);
        card.add(headerPanel);
        card.add(Box.createVerticalStrut(20));

        // Divider
        card.add(createDivider());
        card.add(Box.createVerticalStrut(16));

        // --- Detail rows ---
        int rowIndex = 0;
        card.add(createDetailRow("Full Name", customer.getName(), rowIndex++));
        card.add(createDetailRow("Email Address", customer.getEmail(), rowIndex++));
        card.add(createDetailRow("Phone Number",
                customer.getPhone() != null ? customer.getPhone() : "—", rowIndex++));
        card.add(createDetailRow("Address",
                customer.getAddress() != null ? customer.getAddress() : "—", rowIndex++));
        card.add(createDetailRow("City",
                customer.getCity() != null ? customer.getCity() : "—", rowIndex++));
        card.add(createDetailRow("Country",
                customer.getCountry() != null ? customer.getCountry() : "—", rowIndex++));

        // Member Since
        String memberSince = "—";
        if (customer.getCreatedAt() != null) {
            memberSince = customer.getCreatedAt().format(DISPLAY_DATE_FMT);
        }
        card.add(createDetailRow("Member Since", memberSince, rowIndex));

        // Add card centred
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.weighty = 1.0;
        wrapper.add(card, gbc);

        contentPanel.add(wrapper, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    /* ================================================================
     *  HELPER METHODS
     * ================================================================ */

    /**
     * Creates a single detail row with label on the left and value on the right,
     * with alternating background colours for readability.
     *
     * @param label    the field label
     * @param value    the field value
     * @param rowIndex used to alternate background colour
     * @return the row JPanel
     */
    private JPanel createDetailRow(String label, String value, int rowIndex) {
        JPanel row = new JPanel(new BorderLayout());
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setBorder(new EmptyBorder(12, 16, 12, 16));
        // Alternate background
        row.setBackground(rowIndex % 2 == 0
                ? UIHelper.CARD_COLOR
                : new Color(245, 247, 250));

        JLabel keyLabel = new JLabel(label);
        keyLabel.setFont(UIHelper.LABEL_FONT);
        keyLabel.setForeground(UIHelper.TEXT_SECONDARY);
        keyLabel.setPreferredSize(new Dimension(140, 20));
        row.add(keyLabel, BorderLayout.WEST);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(UIHelper.BODY_FONT.deriveFont(Font.PLAIN, 14f));
        valueLabel.setForeground(UIHelper.TEXT_PRIMARY);
        row.add(valueLabel, BorderLayout.CENTER);

        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        return row;
    }

    /**
     * Creates a thin horizontal divider line.
     *
     * @return a styled JSeparator
     */
    private JComponent createDivider() {
        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setForeground(new Color(230, 230, 230));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        return sep;
    }

    /**
     * Extracts up to two initials from a name.
     *
     * @param name the full name
     * @return uppercase initials (e.g. "JD")
     */
    private String getInitials(String name) {
        if (name == null || name.isBlank()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
        }
        return ("" + parts[0].charAt(0)).toUpperCase();
    }
}
