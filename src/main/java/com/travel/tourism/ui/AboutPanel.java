package com.travel.tourism.ui;

import com.travel.tourism.util.UIHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * AboutPanel.java — UI class displaying application information, features,
 * OOP concepts used, and contact/credits.
 *
 * <p>This is a read-only informational panel rendered inside the
 * {@link DashboardFrame} CardLayout.</p>
 *
 * <p>OOP Concepts demonstrated:
 * <ul>
 *   <li><b>Single Responsibility</b> — only presents static help/about content.</li>
 *   <li><b>Composition</b> — composed into DashboardFrame via CardLayout.</li>
 * </ul>
 *
 * @author Travel & Tourism Team
 * @version 1.0
 */
public class AboutPanel extends JPanel {

    /**
     * Constructs the About / Help panel with all content sections.
     */
    public AboutPanel() {
        setLayout(new BorderLayout());
        setBackground(UIHelper.BACKGROUND_COLOR);
        buildUI();
    }

    /* ================================================================
     *  UI CONSTRUCTION
     * ================================================================ */

    /**
     * Builds the complete panel content inside a scrollable container.
     */
    private void buildUI() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        // ── Card 1 — App Identity ──
        mainPanel.add(createIdentityCard());
        mainPanel.add(Box.createVerticalStrut(20));

        // ── Card 2 — Features ──
        mainPanel.add(createFeaturesCard());
        mainPanel.add(Box.createVerticalStrut(20));

        // ── Card 3 — OOP Concepts ──
        mainPanel.add(createOOPCard());
        mainPanel.add(Box.createVerticalStrut(20));

        // ── Card 4 — Contact & Credits ──
        mainPanel.add(createContactCard());
        mainPanel.add(Box.createVerticalGlue());

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);
        add(scrollPane, BorderLayout.CENTER);
    }

    /* ──────────────────────────────────────────────────────────────
     *  Card 1 — App Identity
     * ────────────────────────────────────────────────────────────── */

    /**
     * Creates the identity card with app name, version, and description.
     *
     * @return identity card JPanel
     */
    private JPanel createIdentityCard() {
        JPanel card = createCard();

        // Centred header
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(UIHelper.CARD_COLOR);
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Logo
        JLabel logoLabel = new JLabel("✈", SwingConstants.CENTER);
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        logoLabel.setForeground(UIHelper.PRIMARY_COLOR);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(logoLabel);
        headerPanel.add(Box.createVerticalStrut(8));

        // Title
        JLabel titleLabel = new JLabel("Travel & Tourism Management System");
        titleLabel.setFont(UIHelper.TITLE_FONT.deriveFont(24f));
        titleLabel.setForeground(UIHelper.PRIMARY_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(titleLabel);

        // Version badge
        JLabel versionLabel = new JLabel("Version 1.0.0");
        versionLabel.setFont(UIHelper.SMALL_FONT.deriveFont(Font.BOLD));
        versionLabel.setForeground(UIHelper.ACCENT_COLOR);
        versionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(versionLabel);
        headerPanel.add(Box.createVerticalStrut(16));

        // Description
        JLabel descLabel = new JLabel("<html><div style='text-align:center;width:500px;'>"
                + "A comprehensive platform for exploring and booking travel packages "
                + "across domestic and international destinations. Manage your trips, "
                + "track bookings, process payments — all in one place."
                + "</div></html>");
        descLabel.setFont(UIHelper.BODY_FONT);
        descLabel.setForeground(UIHelper.TEXT_SECONDARY);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(descLabel);

        card.add(headerPanel);
        return card;
    }

    /* ──────────────────────────────────────────────────────────────
     *  Card 2 — Features
     * ────────────────────────────────────────────────────────────── */

    /**
     * Creates the features card with an icon-bullet list.
     *
     * @return features card JPanel
     */
    private JPanel createFeaturesCard() {
        JPanel card = createCard();

        JLabel title = sectionTitle("Key Features");
        card.add(title);
        card.add(Box.createVerticalStrut(12));

        String[][] features = {
                {"🔐", "Secure Authentication", "SHA-256 password hashing with salt for maximum security."},
                {"📦", "Package Management", "Browse, search, and book domestic & international travel packages."},
                {"📅", "Booking Management", "View, track, and manage all your bookings in one place."},
                {"💳", "Payment Processing", "Process payments with multiple payment mode support."},
                {"👤", "Profile Management", "Update your personal details and change password anytime."},
                {"🔍", "Smart Search", "Filter packages by destination, type, and price range."},
                {"📊", "Booking History", "Complete history of past and upcoming travel bookings."},
                {"🎨", "Modern UI", "Clean, professional Swing interface with responsive design."}
        };

        for (String[] feature : features) {
            card.add(createFeatureRow(feature[0], feature[1], feature[2]));
            card.add(Box.createVerticalStrut(6));
        }

        return card;
    }

    /**
     * Creates a single feature row with icon, title, and description.
     *
     * @param icon  emoji icon
     * @param title feature title
     * @param desc  short description
     * @return the feature row panel
     */
    private JPanel createFeatureRow(String icon, String title, String desc) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(new Color(245, 247, 250));
        row.setBorder(new EmptyBorder(10, 14, 10, 14));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        iconLabel.setPreferredSize(new Dimension(36, 36));
        row.add(iconLabel, BorderLayout.WEST);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(new Color(245, 247, 250));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UIHelper.LABEL_FONT);
        titleLbl.setForeground(UIHelper.TEXT_PRIMARY);
        textPanel.add(titleLbl);

        JLabel descLbl = new JLabel(desc);
        descLbl.setFont(UIHelper.SMALL_FONT);
        descLbl.setForeground(UIHelper.TEXT_SECONDARY);
        textPanel.add(descLbl);

        row.add(textPanel, BorderLayout.CENTER);
        return row;
    }

    /* ──────────────────────────────────────────────────────────────
     *  Card 3 — OOP Concepts
     * ────────────────────────────────────────────────────────────── */

    /**
     * Creates the OOP Concepts card listing design patterns and principles.
     *
     * @return OOP card JPanel
     */
    private JPanel createOOPCard() {
        JPanel card = createCard();

        JLabel title = sectionTitle("OOP Concepts Demonstrated");
        card.add(title);
        card.add(Box.createVerticalStrut(12));

        String[][] concepts = {
                {"🔒", "Encapsulation",
                 "Private fields with getters/setters in all model classes."},
                {"🧬", "Inheritance",
                 "Package hierarchy: DomesticPackage and InternationalPackage extend TravelPackage."},
                {"🎭", "Abstraction",
                 "Abstract TravelPackage class defines contract; concrete subclasses implement details."},
                {"🔄", "Polymorphism",
                 "Method overriding for calculateTotalCost(); runtime dispatch in service layer."},
                {"📋", "Interfaces",
                 "DAO interfaces (GenericDAO) define data-access contracts implemented by MySQL DAOs."},
                {"🏗️", "DAO Pattern",
                 "Separation of persistence logic from business logic via Data Access Objects."},
                {"♻️", "Singleton Pattern",
                 "DBConnection uses Singleton to manage a single database connection pool."},
                {"🧩", "Service Layer",
                 "AuthService, BookingService, PackageService encapsulate business rules."}
        };

        // Grid layout — two columns
        JPanel grid = new JPanel(new GridLayout(0, 2, 12, 8));
        grid.setBackground(UIHelper.CARD_COLOR);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (String[] concept : concepts) {
            grid.add(createConceptTile(concept[0], concept[1], concept[2]));
        }

        card.add(grid);
        return card;
    }

    /**
     * Creates a small tile for a single OOP concept.
     *
     * @param icon  emoji icon
     * @param name  concept name
     * @param desc  one-line description
     * @return tile panel
     */
    private JPanel createConceptTile(String icon, String name, String desc) {
        JPanel tile = new JPanel();
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        tile.setBackground(new Color(240, 245, 255));
        tile.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel header = new JLabel(icon + "  " + name);
        header.setFont(UIHelper.LABEL_FONT);
        header.setForeground(UIHelper.PRIMARY_COLOR);
        tile.add(header);

        JLabel descLabel = new JLabel("<html><div style='width:200px;'>" + desc + "</div></html>");
        descLabel.setFont(UIHelper.SMALL_FONT);
        descLabel.setForeground(UIHelper.TEXT_SECONDARY);
        tile.add(descLabel);

        return tile;
    }

    /* ──────────────────────────────────────────────────────────────
     *  Card 4 — Contact & Credits
     * ────────────────────────────────────────────────────────────── */

    /**
     * Creates the contact information and credits card.
     *
     * @return contact card JPanel
     */
    private JPanel createContactCard() {
        JPanel card = createCard();

        // Contact section
        JLabel contactTitle = sectionTitle("Contact & Support");
        card.add(contactTitle);
        card.add(Box.createVerticalStrut(10));

        JPanel contactPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        contactPanel.setBackground(UIHelper.CARD_COLOR);
        contactPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel emailLabel = new JLabel("📧  Email: travel.tourism@support.com");
        emailLabel.setFont(UIHelper.BODY_FONT);
        emailLabel.setForeground(UIHelper.TEXT_PRIMARY);
        contactPanel.add(emailLabel);

        JLabel phoneLabel = new JLabel("📞  Phone: +91-9876543210");
        phoneLabel.setFont(UIHelper.BODY_FONT);
        phoneLabel.setForeground(UIHelper.TEXT_PRIMARY);
        contactPanel.add(phoneLabel);

        card.add(contactPanel);
        card.add(Box.createVerticalStrut(20));

        // Divider
        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setForeground(new Color(230, 230, 230));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sep);
        card.add(Box.createVerticalStrut(16));

        // Credits
        JLabel creditsTitle = sectionTitle("Credits");
        card.add(creditsTitle);
        card.add(Box.createVerticalStrut(8));

        JLabel creditsLabel = new JLabel(
                "<html><div style='width:500px;'>"
                + "Developed as <b>PBL Project</b> for DBMS &amp; OOP in Java.<br>"
                + "Built with Java Swing + MySQL | Version 1.0.0"
                + "</div></html>");
        creditsLabel.setFont(UIHelper.BODY_FONT);
        creditsLabel.setForeground(UIHelper.TEXT_SECONDARY);
        creditsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(creditsLabel);

        return card;
    }

    /* ================================================================
     *  COMMON HELPERS
     * ================================================================ */

    /**
     * Creates a standard white card panel with rounded border and padding.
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
        card.setMaximumSize(new Dimension(750, Integer.MAX_VALUE));
        return card;
    }

    /**
     * Creates a styled section title label.
     *
     * @param text the section heading
     * @return styled JLabel
     */
    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIHelper.TITLE_FONT.deriveFont(20f));
        label.setForeground(UIHelper.PRIMARY_COLOR);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
}
