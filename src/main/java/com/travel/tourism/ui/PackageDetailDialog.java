package com.travel.tourism.ui;

import com.travel.tourism.model.TravelPackage;
import com.travel.tourism.service.PricingCalculator;
import com.travel.tourism.util.UIHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;

/**
 * UI class – displays comprehensive details of a single travel package.
 *
 * OOP Concept: Encapsulation – the dialog encapsulates all the rendering logic
 * for a single package detail view, exposing only the constructor and
 * setVisible() to external callers.
 *
 * @author Travel & Tourism Management System
 */
public class PackageDetailDialog extends JDialog {

    // ──────────────────────── Fields ────────────────────────

    /** The travel package being displayed. */
    private final TravelPackage travelPackage;

    /** The number of travelers for price calculation. */
    private final int travelers;

    // ──────────────────────── Constructor ────────────────────────

    /**
     * Creates a modal dialog showing full details of a travel package including
     * pricing breakdown, itinerary, inclusions, exclusions, and cancellation policy.
     *
     * @param parent    the parent frame (used for centering)
     * @param pkg       the travel package to display
     * @param travelers number of travelers for pricing
     */
    public PackageDetailDialog(Frame parent, TravelPackage pkg, int travelers) {
        super(parent, pkg.getPackageName(), true);
        this.travelPackage = pkg;
        this.travelers = travelers;

        setSize(700, 600);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(UIHelper.BG_COLOR);

        /* Build scrollable content */
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(UIHelper.BG_COLOR);
        mainPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        mainPanel.add(createImageHeader());
        mainPanel.add(createTitleSection());
        mainPanel.add(createDetailsGrid());
        mainPanel.add(createPlacesCoveredSection());
        mainPanel.add(createItinerarySection());
        mainPanel.add(createInclusionsSection());
        mainPanel.add(createExclusionsSection());
        mainPanel.add(createCancellationSection());
        mainPanel.add(createPriceBreakdown());
        mainPanel.add(createButtonBar());

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        setContentPane(scrollPane);
    }

    // ──────────────────────── Section Builders ────────────────────────

    /**
     * Creates the large header image placeholder panel.
     *
     * @return JPanel with destination image placeholder
     */
    private JPanel createImageHeader() {
        JPanel imagePanel = UIHelper.createImagePlaceholder(
                travelPackage.getDestinationCountry(), 700, 200);
        imagePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        imagePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return imagePanel;
    }

    /**
     * Creates the title section with package name and category badges.
     *
     * @return JPanel with title and badges
     */
    private JPanel createTitleSection() {
        JPanel panel = createSectionPanel();

        /* Package name */
        JLabel nameLabel = new JLabel(travelPackage.getPackageName());
        nameLabel.setFont(UIHelper.TITLE_FONT);
        nameLabel.setForeground(UIHelper.PRIMARY_COLOR);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(nameLabel);
        panel.add(Box.createVerticalStrut(6));

        /* Destination and category badges */
        JPanel badgePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        badgePanel.setBackground(UIHelper.CARD_COLOR);
        badgePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        badgePanel.add(createBadge("📍 " + travelPackage.getDestinationCity() + ", "
                + travelPackage.getDestinationCountry(), new Color(0xE3F2FD), new Color(0x1565C0)));

        String pkgType = travelPackage.getPackageType();
        Color badgeBg = "International".equalsIgnoreCase(pkgType)
                ? new Color(0xFFF3E0) : new Color(0xE8F5E9);
        Color badgeFg = "International".equalsIgnoreCase(pkgType)
                ? new Color(0xE65100) : new Color(0x2E7D32);
        badgePanel.add(createBadge(pkgType, badgeBg, badgeFg));

        panel.add(badgePanel);
        return panel;
    }

    /**
     * Creates a colored badge label.
     *
     * @param text text for the badge
     * @param bg   background color
     * @param fg   foreground (text) color
     * @return JLabel styled as a badge
     */
    private JLabel createBadge(String text, Color bg, Color fg) {
        JLabel badge = new JLabel(text);
        badge.setFont(UIHelper.SMALL_FONT);
        badge.setForeground(fg);
        badge.setOpaque(true);
        badge.setBackground(bg);
        badge.setBorder(new EmptyBorder(4, 10, 4, 10));
        return badge;
    }

    /**
     * Creates the details grid showing hotel, duration, meal plan, transport,
     * and package type.
     *
     * @return JPanel with a 2-column grid of details
     */
    private JPanel createDetailsGrid() {
        JPanel panel = createSectionPanel();

        JLabel header = sectionHeader("Package Details");
        panel.add(header);
        panel.add(Box.createVerticalStrut(8));

        JPanel grid = new JPanel(new GridLayout(0, 2, 15, 8));
        grid.setBackground(UIHelper.CARD_COLOR);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        /* Hotel & Rating */
        String stars = getStarRating(travelPackage.getHotelRating());
        addDetailRow(grid, "🏨 Hotel & Rating",
                travelPackage.getHotelName() + " " + stars);

        /* Duration */
        addDetailRow(grid, "📅 Duration",
                travelPackage.getDays() + " Days / " + travelPackage.getNights() + " Nights");

        /* Meal Plan */
        addDetailRow(grid, "🍽 Meal Plan", travelPackage.getMealPlan());

        /* Transport */
        String transport = travelPackage.getTransportType();
        if (travelPackage.getTransportDetails() != null
                && !travelPackage.getTransportDetails().isEmpty()) {
            transport += " – " + travelPackage.getTransportDetails();
        }
        addDetailRow(grid, "🚌 Transport", transport);

        /* Package Type */
        addDetailRow(grid, "🌐 Package Type", travelPackage.getPackageType());

        panel.add(grid);
        return panel;
    }

    /**
     * Adds a label pair (key + value) to the grid panel.
     *
     * @param grid  the grid panel
     * @param key   label text for the key
     * @param value label text for the value
     */
    private void addDetailRow(JPanel grid, String key, String value) {
        JLabel keyLabel = new JLabel(key);
        keyLabel.setFont(new Font(UIHelper.BODY_FONT.getFamily(), Font.BOLD, 13));
        keyLabel.setForeground(UIHelper.TEXT_SECONDARY);
        grid.add(keyLabel);

        JLabel valLabel = new JLabel(value != null ? value : "N/A");
        valLabel.setFont(UIHelper.BODY_FONT);
        grid.add(valLabel);
    }

    /**
     * Creates the "Places Covered" section with bullet points.
     *
     * @return JPanel listing places covered
     */
    private JPanel createPlacesCoveredSection() {
        JPanel panel = createSectionPanel();
        panel.add(sectionHeader("Places Covered"));
        panel.add(Box.createVerticalStrut(6));

        String places = travelPackage.getPlacesCovered();
        if (places != null && !places.isEmpty()) {
            String[] placeArray = places.split(",");
            for (String place : placeArray) {
                JLabel placeLabel = new JLabel("  • " + place.trim());
                placeLabel.setFont(UIHelper.BODY_FONT);
                placeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                panel.add(placeLabel);
                panel.add(Box.createVerticalStrut(2));
            }
        } else {
            panel.add(createEmptyText("No places information available."));
        }

        return panel;
    }

    /**
     * Creates the "Day-wise Itinerary" section parsed from the itinerary string.
     *
     * @return JPanel listing the itinerary
     */
    private JPanel createItinerarySection() {
        JPanel panel = createSectionPanel();
        panel.add(sectionHeader("Day-wise Itinerary"));
        panel.add(Box.createVerticalStrut(6));

        String itinerary = travelPackage.getItinerary();
        if (itinerary != null && !itinerary.isEmpty()) {
            /* Parse itinerary: expected format "Day 1: ...|Day 2: ..." or newline-separated */
            String[] days = itinerary.split("\\||\n");
            int dayNum = 1;
            for (String day : days) {
                String trimmed = day.trim();
                if (trimmed.isEmpty()) continue;

                /* If the entry doesn't start with "Day", prepend a day number */
                String display = trimmed.toLowerCase().startsWith("day")
                        ? trimmed : "Day " + dayNum + ": " + trimmed;

                JLabel dayLabel = new JLabel("  " + dayNum + ". " + display);
                dayLabel.setFont(UIHelper.BODY_FONT);
                dayLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                panel.add(dayLabel);
                panel.add(Box.createVerticalStrut(3));
                dayNum++;
            }
        } else {
            panel.add(createEmptyText("Itinerary details not available."));
        }

        return panel;
    }

    /**
     * Creates the "Inclusions" section with ✅ bullet points.
     *
     * @return JPanel listing inclusions
     */
    private JPanel createInclusionsSection() {
        JPanel panel = createSectionPanel();
        panel.add(sectionHeader("Inclusions"));
        panel.add(Box.createVerticalStrut(6));

        String inclusions = travelPackage.getInclusions();
        if (inclusions != null && !inclusions.isEmpty()) {
            String[] items = inclusions.split(",|\\||\n");
            for (String item : items) {
                String trimmed = item.trim();
                if (trimmed.isEmpty()) continue;
                JLabel label = new JLabel("  ✅ " + trimmed);
                label.setFont(UIHelper.BODY_FONT);
                label.setForeground(new Color(0x2E7D32));
                label.setAlignmentX(Component.LEFT_ALIGNMENT);
                panel.add(label);
                panel.add(Box.createVerticalStrut(2));
            }
        } else {
            panel.add(createEmptyText("No inclusion details available."));
        }

        return panel;
    }

    /**
     * Creates the "Exclusions" section with ❌ bullet points.
     *
     * @return JPanel listing exclusions
     */
    private JPanel createExclusionsSection() {
        JPanel panel = createSectionPanel();
        panel.add(sectionHeader("Exclusions"));
        panel.add(Box.createVerticalStrut(6));

        String exclusions = travelPackage.getExclusions();
        if (exclusions != null && !exclusions.isEmpty()) {
            String[] items = exclusions.split(",|\\||\n");
            for (String item : items) {
                String trimmed = item.trim();
                if (trimmed.isEmpty()) continue;
                JLabel label = new JLabel("  ❌ " + trimmed);
                label.setFont(UIHelper.BODY_FONT);
                label.setForeground(new Color(0xC62828));
                label.setAlignmentX(Component.LEFT_ALIGNMENT);
                panel.add(label);
                panel.add(Box.createVerticalStrut(2));
            }
        } else {
            panel.add(createEmptyText("No exclusion details available."));
        }

        return panel;
    }

    /**
     * Creates the "Cancellation Policy" section.
     *
     * @return JPanel displaying the cancellation policy
     */
    private JPanel createCancellationSection() {
        JPanel panel = createSectionPanel();
        panel.add(sectionHeader("Cancellation Policy"));
        panel.add(Box.createVerticalStrut(6));

        String policy = travelPackage.getCancellationPolicy();
        if (policy != null && !policy.isEmpty()) {
            JTextArea policyArea = new JTextArea(policy);
            policyArea.setFont(UIHelper.BODY_FONT);
            policyArea.setLineWrap(true);
            policyArea.setWrapStyleWord(true);
            policyArea.setEditable(false);
            policyArea.setBackground(UIHelper.CARD_COLOR);
            policyArea.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(policyArea);
        } else {
            panel.add(createEmptyText("Standard cancellation policy applies."));
        }

        return panel;
    }

    /**
     * Creates the price breakdown section using PricingCalculator.
     *
     * @return JPanel showing the full price breakdown
     */
    private JPanel createPriceBreakdown() {
        JPanel panel = createSectionPanel();
        panel.setBackground(new Color(0xE8F5E9));

        panel.add(sectionHeader("Price Breakdown"));
        panel.add(Box.createVerticalStrut(8));

        Map<String, Object> breakdown = PricingCalculator.getPriceBreakdownMap(
                travelPackage, travelers);

        JPanel grid = new JPanel(new GridLayout(0, 2, 10, 6));
        grid.setBackground(new Color(0xE8F5E9));
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        /* Base price per person */
        addPriceRow(grid, "Base Price / Person",
                PricingCalculator.formatCurrency(travelPackage.getPricePerPerson()));

        /* Travelers */
        addPriceRow(grid, "Number of Travelers", String.valueOf(travelers));

        /* Subtotal */
        Object subtotal = breakdown.get("subtotal");
        if (subtotal != null) {
            addPriceRow(grid, "Subtotal",
                    PricingCalculator.formatCurrency(((Number) subtotal).doubleValue()));
        }

        /* Rooms needed */
        Object rooms = breakdown.get("roomsNeeded");
        if (rooms != null) {
            addPriceRow(grid, "Rooms Needed", rooms.toString());
        }

        /* Group type */
        Object groupType = breakdown.get("groupType");
        if (groupType != null) {
            addPriceRow(grid, "Group Type", groupType.toString());
        }

        /* Discount */
        Object discountAmt = breakdown.get("discountAmount");
        Object discountPct = breakdown.get("discountPercentage");
        if (discountAmt != null && ((Number) discountAmt).doubleValue() > 0) {
            addPriceRow(grid, "Discount (" + discountPct + "%)",
                    "- " + PricingCalculator.formatCurrency(
                            ((Number) discountAmt).doubleValue()));
        }

        /* Tax */
        Object tax = breakdown.get("tax");
        if (tax != null) {
            addPriceRow(grid, "GST (5%)",
                    PricingCalculator.formatCurrency(((Number) tax).doubleValue()));
        }

        panel.add(grid);
        panel.add(Box.createVerticalStrut(10));

        /* Grand total */
        Object grandTotal = breakdown.get("grandTotal");
        if (grandTotal != null) {
            JLabel totalLabel = new JLabel("Grand Total: "
                    + PricingCalculator.formatCurrency(((Number) grandTotal).doubleValue()));
            totalLabel.setFont(new Font(UIHelper.BODY_FONT.getFamily(), Font.BOLD, 22));
            totalLabel.setForeground(UIHelper.ACCENT_COLOR);
            totalLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(totalLabel);
        }

        return panel;
    }

    /**
     * Adds a price row to the grid with key and formatted value.
     *
     * @param grid  target panel
     * @param key   description label
     * @param value formatted value string
     */
    private void addPriceRow(JPanel grid, String key, String value) {
        JLabel keyLabel = new JLabel(key);
        keyLabel.setFont(UIHelper.BODY_FONT);
        keyLabel.setForeground(UIHelper.TEXT_SECONDARY);
        grid.add(keyLabel);

        JLabel valLabel = new JLabel(value);
        valLabel.setFont(new Font(UIHelper.BODY_FONT.getFamily(), Font.BOLD, 13));
        grid.add(valLabel);
    }

    /**
     * Creates the bottom button bar with "Book Now" and "Close" buttons.
     *
     * @return JPanel with action buttons
     */
    private JPanel createButtonBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panel.setBackground(UIHelper.BG_COLOR);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton bookBtn = UIHelper.createAccentButton("Book Now");
        bookBtn.setPreferredSize(new Dimension(160, 40));
        bookBtn.addActionListener(e -> {
            dispose();
            /* Navigate to booking via parent frame */
            Frame owner = (Frame) getOwner();
            if (owner instanceof DashboardFrame frame) {
                frame.navigateToBooking(travelPackage);
            }
        });
        panel.add(bookBtn);

        JButton closeBtn = UIHelper.createOutlineButton("Close");
        closeBtn.setPreferredSize(new Dimension(160, 40));
        closeBtn.addActionListener(e -> dispose());
        panel.add(closeBtn);

        return panel;
    }

    // ──────────────────────── Helper Methods ────────────────────────

    /**
     * Creates a standard section panel (white card with padding).
     *
     * @return JPanel configured as a content section
     */
    private JPanel createSectionPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UIHelper.CARD_COLOR);
        panel.setBorder(new EmptyBorder(12, 20, 12, 20));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        return panel;
    }

    /**
     * Creates a styled section header label.
     *
     * @param text the header text
     * @return JLabel styled as a section header
     */
    private JLabel sectionHeader(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIHelper.SUBTITLE_FONT);
        label.setForeground(UIHelper.PRIMARY_COLOR);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    /**
     * Creates a label for empty / not-available text.
     *
     * @param text the message to display
     * @return JLabel styled for empty content
     */
    private JLabel createEmptyText(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIHelper.SMALL_FONT);
        label.setForeground(UIHelper.TEXT_SECONDARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    /**
     * Generates a star-rating string (e.g., "★★★★☆" for rating 4).
     *
     * @param rating integer star rating (1–5)
     * @return formatted star string
     */
    private String getStarRating(int rating) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            sb.append(i < rating ? "★" : "☆");
        }
        return sb.toString();
    }
}
