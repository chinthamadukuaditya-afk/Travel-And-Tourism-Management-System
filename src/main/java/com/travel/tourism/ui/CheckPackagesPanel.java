package com.travel.tourism.ui;

import com.travel.tourism.dao.PackageDAO;
import com.travel.tourism.model.Customer;
import com.travel.tourism.model.TravelPackage;
import com.travel.tourism.service.PricingCalculator;
import com.travel.tourism.util.UIHelper;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * UI class - search and browse travel packages.
 *
 * OOP Concept: Composition – this panel composes multiple Swing components
 * (spinner, combo boxes, text field, buttons, card panels) to build a cohesive
 * search-and-browse interface. It also demonstrates the Observer pattern via
 * event listeners and the Strategy pattern through dynamic filter-based queries.
 *
 * @author Travel & Tourism Management System
 */
public class CheckPackagesPanel extends JPanel {

    // ──────────────────────── Fields ────────────────────────

    /** The currently logged-in customer. */
    private final Customer customer;

    /** Spinner for selecting the number of travelers (1–10). */
    private JSpinner travelersSpinner;

    /** Combo box for filtering by destination country. */
    private JComboBox<String> destinationCombo;

    /** Combo box for filtering by package type (All / Domestic / International). */
    private JComboBox<String> typeCombo;

    /** Text field for maximum budget filter. */
    private JTextField budgetField;

    /** Container panel that holds all generated package cards. */
    private JPanel cardsContainer;

    /** Reference to the parent dashboard frame for navigation. */
    private DashboardFrame dashboardFrame;

    /** DAO for loading travel package data. */
    private final PackageDAO packageDAO;

    // ──────────────────────── Constructor ────────────────────────

    /**
     * Constructs the CheckPackagesPanel with search filters and a scrollable
     * grid of package cards.
     *
     * @param customer the logged-in customer used for booking context
     */
    public CheckPackagesPanel(Customer customer) {
        this.customer = customer;
        this.packageDAO = new PackageDAO();
        setLayout(new BorderLayout());
        setBackground(UIHelper.BG_COLOR);

        /* ── TOP: Filter bar ── */
        add(createFilterBar(), BorderLayout.NORTH);

        /* ── CENTER: Scrollable package card grid ── */
        cardsContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        cardsContainer.setBackground(UIHelper.BG_COLOR);

        JScrollPane scrollPane = new JScrollPane(cardsContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);

        /* ── Load packages when panel becomes visible ── */
        addAncestorListener(new AncestorListener() {
            @Override
            public void ancestorAdded(AncestorEvent event) {
                loadPackagesAsync(null, null, null);
            }

            @Override
            public void ancestorRemoved(AncestorEvent event) { /* no-op */ }

            @Override
            public void ancestorMoved(AncestorEvent event) { /* no-op */ }
        });
    }

    // ──────────────────────── Filter Bar ────────────────────────

    /**
     * Creates the styled filter bar panel containing all search controls.
     *
     * @return JPanel with filter components
     */
    private JPanel createFilterBar() {
        JPanel filterPanel = new JPanel();
        filterPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 10));
        filterPanel.setBackground(UIHelper.CARD_COLOR);
        filterPanel.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE0E0E0)),
                new EmptyBorder(8, 15, 8, 15)
        ));

        /* Travelers spinner */
        JLabel travelersLabel = new JLabel("Travelers:");
        travelersLabel.setFont(UIHelper.BODY_FONT);
        filterPanel.add(travelersLabel);

        travelersSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        travelersSpinner.setPreferredSize(new Dimension(60, 30));
        travelersSpinner.setFont(UIHelper.BODY_FONT);
        filterPanel.add(travelersSpinner);

        /* Destination combo */
        JLabel destLabel = new JLabel("Destination:");
        destLabel.setFont(UIHelper.BODY_FONT);
        filterPanel.add(destLabel);

        destinationCombo = new JComboBox<>();
        destinationCombo.setPreferredSize(new Dimension(150, 30));
        destinationCombo.setFont(UIHelper.BODY_FONT);
        populateDestinations();
        filterPanel.add(destinationCombo);

        /* Type combo */
        JLabel typeLabel = new JLabel("Type:");
        typeLabel.setFont(UIHelper.BODY_FONT);
        filterPanel.add(typeLabel);

        typeCombo = new JComboBox<>(new String[]{"All", "Domestic", "International"});
        typeCombo.setPreferredSize(new Dimension(130, 30));
        typeCombo.setFont(UIHelper.BODY_FONT);
        filterPanel.add(typeCombo);

        /* Budget field */
        JLabel budgetLabel = new JLabel("Max Budget (₹):");
        budgetLabel.setFont(UIHelper.BODY_FONT);
        filterPanel.add(budgetLabel);

        budgetField = new JTextField(8);
        budgetField.setFont(UIHelper.BODY_FONT);
        budgetField.setPreferredSize(new Dimension(100, 30));
        filterPanel.add(budgetField);

        /* Search button */
        JButton searchBtn = UIHelper.createAccentButton("\uD83D\uDD0D Search");
        searchBtn.addActionListener(e -> performSearch());
        filterPanel.add(searchBtn);

        /* Reset button */
        JButton resetBtn = UIHelper.createOutlineButton("↻ Reset");
        resetBtn.addActionListener(e -> resetFilters());
        filterPanel.add(resetBtn);

        return filterPanel;
    }

    // ──────────────────────── Data Loading ────────────────────────

    /**
     * Populates the destination combo box with countries from the database.
     * Adds "All" as the first option.
     */
    private void populateDestinations() {
        destinationCombo.removeAllItems();
        destinationCombo.addItem("All");
        try {
            List<String> countries = packageDAO.getAllCountries();
            for (String country : countries) {
                destinationCombo.addItem(country);
            }
        } catch (Exception ex) {
            UIHelper.showError(this, "Failed to load destinations: " + ex.getMessage());
        }
    }

    /**
     * Loads packages asynchronously using a SwingWorker so the UI remains
     * responsive. Displays a "Loading..." placeholder while data is fetched.
     *
     * @param destination destination country filter (null or "All" for no filter)
     * @param type        package type filter (null or "All" for no filter)
     * @param maxBudget   maximum budget filter (null for no filter)
     */
    private void loadPackagesAsync(String destination, String type, Double maxBudget) {
        /* Show loading indicator */
        cardsContainer.removeAll();
        JLabel loadingLabel = new JLabel("Loading packages...", SwingConstants.CENTER);
        loadingLabel.setFont(UIHelper.SUBTITLE_FONT);
        loadingLabel.setForeground(UIHelper.TEXT_SECONDARY);
        loadingLabel.setPreferredSize(new Dimension(600, 200));
        cardsContainer.add(loadingLabel);
        cardsContainer.revalidate();
        cardsContainer.repaint();

        SwingWorker<List<TravelPackage>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<TravelPackage> doInBackground() {
                double budget = (maxBudget != null) ? maxBudget : 0.0;
                return packageDAO.searchPackages(destination, type, budget);
            }

            @Override
            protected void done() {
                try {
                    List<TravelPackage> packages = get();
                    buildCardGrid(packages);
                } catch (Exception ex) {
                    cardsContainer.removeAll();
                    JLabel errorLabel = new JLabel("Failed to load packages. Please try again.",
                            SwingConstants.CENTER);
                    errorLabel.setFont(UIHelper.BODY_FONT);
                    errorLabel.setForeground(Color.RED);
                    errorLabel.setPreferredSize(new Dimension(600, 200));
                    cardsContainer.add(errorLabel);
                    cardsContainer.revalidate();
                    cardsContainer.repaint();
                    UIHelper.showError(CheckPackagesPanel.this,
                            "Error loading packages: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    /**
     * Rebuilds the card grid with the supplied list of packages.
     *
     * @param packages list of travel packages to display
     */
    private void buildCardGrid(List<TravelPackage> packages) {
        cardsContainer.removeAll();

        if (packages == null || packages.isEmpty()) {
            JLabel emptyLabel = new JLabel("No packages found matching your criteria.",
                    SwingConstants.CENTER);
            emptyLabel.setFont(UIHelper.SUBTITLE_FONT);
            emptyLabel.setForeground(UIHelper.TEXT_SECONDARY);
            emptyLabel.setPreferredSize(new Dimension(600, 200));
            cardsContainer.add(emptyLabel);
        } else {
            int travelers = (int) travelersSpinner.getValue();
            for (TravelPackage pkg : packages) {
                cardsContainer.add(createPackageCard(pkg, travelers));
            }
        }

        cardsContainer.revalidate();
        cardsContainer.repaint();
    }

    // ──────────────────────── Package Card ────────────────────────

    /**
     * Creates a single styled package card panel for the given travel package.
     * Each card shows key package information and action buttons.
     *
     * @param pkg       the travel package to display
     * @param travelers current traveler count for price calculation
     * @return JPanel representing the package card
     */
    private JPanel createPackageCard(TravelPackage pkg, int travelers) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UIHelper.CARD_COLOR);
        card.setPreferredSize(new Dimension(340, 480));
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(0xE0E0E0), 1, true),
                new EmptyBorder(0, 0, 10, 0)
        ));

        /* ── Image placeholder ── */
        JPanel imagePlaceholder = UIHelper.createImagePlaceholder(
                pkg.getDestinationCountry(), 340, 140);
        imagePlaceholder.setMaximumSize(new Dimension(340, 140));
        imagePlaceholder.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(imagePlaceholder);

        /* ── Content area ── */
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UIHelper.CARD_COLOR);
        content.setBorder(new EmptyBorder(10, 12, 5, 12));
        content.setAlignmentX(Component.LEFT_ALIGNMENT);

        /* Package name */
        JLabel nameLabel = new JLabel(pkg.getPackageName());
        nameLabel.setFont(new Font(UIHelper.BODY_FONT.getFamily(), Font.BOLD, 16));
        nameLabel.setForeground(UIHelper.PRIMARY_COLOR);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(nameLabel);
        content.add(Box.createVerticalStrut(4));

        /* Destination */
        JLabel destLabel = new JLabel("📍 " + pkg.getDestinationCity() + ", "
                + pkg.getDestinationCountry());
        destLabel.setFont(UIHelper.SMALL_FONT);
        destLabel.setForeground(UIHelper.TEXT_SECONDARY);
        destLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(destLabel);
        content.add(Box.createVerticalStrut(3));

        /* Hotel + star rating */
        String stars = getStarRating(pkg.getHotelRating());
        JLabel hotelLabel = new JLabel("🏨 " + pkg.getHotelName() + " " + stars);
        hotelLabel.setFont(UIHelper.SMALL_FONT);
        hotelLabel.setForeground(UIHelper.TEXT_SECONDARY);
        hotelLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(hotelLabel);
        content.add(Box.createVerticalStrut(3));

        /* Days / Nights */
        JLabel durationLabel = new JLabel("📅 " + pkg.getDays() + " Days / "
                + pkg.getNights() + " Nights");
        durationLabel.setFont(UIHelper.SMALL_FONT);
        durationLabel.setForeground(UIHelper.TEXT_SECONDARY);
        durationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(durationLabel);
        content.add(Box.createVerticalStrut(3));

        /* Meal Plan */
        JLabel mealLabel = new JLabel("🍽 " + pkg.getMealPlan());
        mealLabel.setFont(UIHelper.SMALL_FONT);
        mealLabel.setForeground(UIHelper.TEXT_SECONDARY);
        mealLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(mealLabel);
        content.add(Box.createVerticalStrut(3));

        /* Transport */
        JLabel transportLabel = new JLabel("🚌 " + pkg.getTransportType()
                + (pkg.getTransportDetails() != null ? " - " + pkg.getTransportDetails() : ""));
        transportLabel.setFont(UIHelper.SMALL_FONT);
        transportLabel.setForeground(UIHelper.TEXT_SECONDARY);
        transportLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(transportLabel);
        content.add(Box.createVerticalStrut(3));

        /* Places Covered (truncated) */
        String places = pkg.getPlacesCovered();
        if (places != null && places.length() > 50) {
            places = places.substring(0, 47) + "...";
        }
        JLabel placesLabel = new JLabel("📌 " + (places != null ? places : "N/A"));
        placesLabel.setFont(UIHelper.SMALL_FONT);
        placesLabel.setForeground(UIHelper.TEXT_SECONDARY);
        placesLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(placesLabel);
        content.add(Box.createVerticalStrut(8));

        /* ── Price section ── */
        JPanel pricePanel = new JPanel();
        pricePanel.setLayout(new BoxLayout(pricePanel, BoxLayout.Y_AXIS));
        pricePanel.setBackground(new Color(0xE8F5E9));
        pricePanel.setBorder(new EmptyBorder(8, 10, 8, 10));
        pricePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        pricePanel.setMaximumSize(new Dimension(320, 60));

        double basePrice = pkg.getPricePerPerson();
        JLabel priceLabel = new JLabel(PricingCalculator.formatCurrency(basePrice) + " /person");
        priceLabel.setFont(new Font(UIHelper.BODY_FONT.getFamily(), Font.BOLD, 18));
        priceLabel.setForeground(UIHelper.ACCENT_COLOR);
        priceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        pricePanel.add(priceLabel);

        if (travelers > 1) {
            double total = PricingCalculator.calculateTotal(pkg, travelers);
            JLabel totalLabel = new JLabel("Total for " + travelers + " travelers: "
                    + PricingCalculator.formatCurrency(total));
            totalLabel.setFont(UIHelper.SMALL_FONT);
            totalLabel.setForeground(UIHelper.TEXT_SECONDARY);
            totalLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            pricePanel.add(totalLabel);
        }

        /* Show discount if applicable */
        double discountPct = PricingCalculator.getDiscountPercentage(pkg, travelers);
        if (discountPct > 0) {
            JLabel discountLabel = new JLabel("🏷 " + String.format("%.0f", discountPct)
                    + "% group discount applied!");
            discountLabel.setFont(new Font(UIHelper.SMALL_FONT.getFamily(), Font.ITALIC, 11));
            discountLabel.setForeground(new Color(0x2E7D32));
            discountLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            pricePanel.add(discountLabel);
        }

        content.add(pricePanel);
        content.add(Box.createVerticalStrut(8));

        /* ── Action buttons ── */
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        buttonPanel.setBackground(UIHelper.CARD_COLOR);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton viewBtn = UIHelper.createOutlineButton("View Details");
        viewBtn.setPreferredSize(new Dimension(140, 32));
        viewBtn.addActionListener(e -> openPackageDetails(pkg));
        buttonPanel.add(viewBtn);

        JButton bookBtn = UIHelper.createAccentButton("Book Now");
        bookBtn.setPreferredSize(new Dimension(140, 32));
        bookBtn.addActionListener(e -> navigateToBooking(pkg));
        buttonPanel.add(bookBtn);

        content.add(buttonPanel);
        card.add(content);

        /* Hover effect */
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(new CompoundBorder(
                        new LineBorder(UIHelper.ACCENT_COLOR, 2, true),
                        new EmptyBorder(0, 0, 10, 0)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(new CompoundBorder(
                        new LineBorder(new Color(0xE0E0E0), 1, true),
                        new EmptyBorder(0, 0, 10, 0)
                ));
            }
        });

        return card;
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

    // ──────────────────────── Actions ────────────────────────

    /**
     * Reads the current filter values and triggers an asynchronous search.
     */
    private void performSearch() {
        String destination = (String) destinationCombo.getSelectedItem();
        if ("All".equals(destination)) {
            destination = null;
        }

        String type = (String) typeCombo.getSelectedItem();
        if ("All".equals(type)) {
            type = null;
        }

        Double maxBudget = null;
        String budgetText = budgetField.getText().trim();
        if (!budgetText.isEmpty()) {
            try {
                maxBudget = Double.parseDouble(budgetText);
                if (maxBudget <= 0) {
                    UIHelper.showError(this, "Budget must be a positive number.");
                    return;
                }
            } catch (NumberFormatException ex) {
                UIHelper.showError(this, "Please enter a valid numeric budget.");
                return;
            }
        }

        loadPackagesAsync(destination, type, maxBudget);
    }

    /**
     * Resets all filter fields to their default values and reloads all packages.
     */
    private void resetFilters() {
        travelersSpinner.setValue(1);
        destinationCombo.setSelectedIndex(0);
        typeCombo.setSelectedIndex(0);
        budgetField.setText("");
        loadPackagesAsync(null, null, null);
    }

    /**
     * Opens the PackageDetailDialog for the selected travel package.
     *
     * @param pkg the package to display details for
     */
    private void openPackageDetails(TravelPackage pkg) {
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        int travelers = (int) travelersSpinner.getValue();
        PackageDetailDialog dialog = new PackageDetailDialog(parentFrame, pkg, travelers);
        dialog.setVisible(true);
    }

    /**
     * Navigates to the BookPackagePanel with the selected package pre-filled.
     * Uses CardLayout in the parent DashboardFrame.
     *
     * @param pkg the package to pre-select for booking
     */
    private void navigateToBooking(TravelPackage pkg) {
        Container parent = getParent();
        while (parent != null && !(parent instanceof DashboardFrame)) {
            parent = parent.getParent();
        }
        if (parent instanceof DashboardFrame frame) {
            frame.navigateToBooking(pkg);
        }
    }

    /**
     * Allows external callers (e.g., DashboardFrame) to set the dashboard
     * reference for navigation.
     *
     * @param frame the parent DashboardFrame
     */
    public void setDashboardFrame(DashboardFrame frame) {
        this.dashboardFrame = frame;
    }
}
