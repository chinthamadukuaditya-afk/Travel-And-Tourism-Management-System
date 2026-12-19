package com.travel.tourism.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSeparator;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;

import com.travel.tourism.dao.PackageDAO;
import com.travel.tourism.exception.InvalidInputException;
import com.travel.tourism.model.Booking;
import com.travel.tourism.model.Customer;
import com.travel.tourism.model.TravelPackage;
import com.travel.tourism.service.BookingService;
import com.travel.tourism.service.PricingCalculator;
import com.travel.tourism.util.UIHelper;

/**
 * BookPackagePanel - UI class for creating package bookings.
 *
 * <p>Allows selecting package, group size, and future departure date. Dynamically
 * recalculates group discounts, room estimates, and GST. Provides immediate Pay Now
 * or Pay Later checkout paths.</p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public class BookPackagePanel extends JPanel {

    private final Customer customer;
    private final PackageDAO packageDAO = new PackageDAO();
    private final BookingService bookingService = new BookingService();
    private final PricingCalculator pricingCalculator = new PricingCalculator();

    private List<TravelPackage> allPackages;
    private JComboBox<PackageItem> packageComboBox;
    private JSpinner travelersSpinner;
    private JSpinner dateSpinner;

    // Price summary labels
    private JLabel summaryPackageName;
    private JLabel summaryBasePrice;
    private JLabel summaryRooms;
    private JLabel summaryGroupType;
    private JLabel summaryDiscount;
    private JLabel summaryTax;
    private JLabel summaryGrandTotal;

    private static class PackageItem {
        final TravelPackage pkg;

        PackageItem(TravelPackage pkg) {
            this.pkg = pkg;
        }

        @Override
        public String toString() {
            if (pkg == null) return "-- Select a Package --";
            return String.format("%s (%s, %s) - %s/person",
                    pkg.getName(),
                    pkg.getDestinationCity() != null ? pkg.getDestinationCity() : "",
                    pkg.getDestinationCountry() != null ? pkg.getDestinationCountry() : "",
                    PricingCalculator.formatCurrency(pkg.getPricePerPerson()));
        }
    }

    public BookPackagePanel(Customer customer) {
        this.customer = customer;
        setLayout(new BorderLayout());
        setBackground(UIHelper.BG_COLOR);

        initUI();
        loadPackages();
    }

    private void initUI() {
        // Top Header
        JPanel headerPanel = UIHelper.createHeaderPanel("Book a Travel Package",
                "Select a destination, number of travelers, and departure date to book your dream vacation.");
        add(headerPanel, BorderLayout.NORTH);

        // Center Form and Summary in ScrollPane
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(UIHelper.BG_COLOR);
        UIHelper.addPadding(contentPanel, 20, 30, 20, 30);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Left Form Card
        JPanel formCard = UIHelper.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        UIHelper.addPadding(formCard, 24, 24, 24, 24);

        GridBagConstraints fgbc = new GridBagConstraints();
        fgbc.fill = GridBagConstraints.HORIZONTAL;
        fgbc.insets = new Insets(8, 8, 8, 8);
        fgbc.gridx = 0;
        fgbc.gridy = 0;
        fgbc.weightx = 1.0;

        JLabel formTitle = new JLabel("Booking Details");
        formTitle.setFont(UIHelper.FONT_SUBTITLE);
        formTitle.setForeground(UIHelper.PRIMARY_COLOR);
        formCard.add(formTitle, fgbc);

        // Package Selector
        fgbc.gridy = 1;
        JLabel pkgLbl = new JLabel("Select Package:");
        pkgLbl.setFont(UIHelper.FONT_BUTTON);
        formCard.add(pkgLbl, fgbc);

        fgbc.gridy = 2;
        packageComboBox = new JComboBox<>();
        packageComboBox.setFont(UIHelper.FONT_BODY);
        packageComboBox.setPreferredSize(new Dimension(380, 38));
        packageComboBox.addActionListener(e -> updatePriceSummary());
        formCard.add(packageComboBox, fgbc);

        // Number of Travelers
        fgbc.gridy = 3;
        JLabel trvLbl = new JLabel("Number of Travelers (1 - 10):");
        trvLbl.setFont(UIHelper.FONT_BUTTON);
        formCard.add(trvLbl, fgbc);

        fgbc.gridy = 4;
        travelersSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 10, 1));
        travelersSpinner.setFont(UIHelper.FONT_BODY);
        travelersSpinner.setPreferredSize(new Dimension(120, 36));
        travelersSpinner.addChangeListener(e -> updatePriceSummary());
        formCard.add(travelersSpinner, fgbc);

        // Travel Date Selector (Tomorrow onwards)
        fgbc.gridy = 5;
        JLabel dateLbl = new JLabel("Departure Date (must be in future):");
        dateLbl.setFont(UIHelper.FONT_BUTTON);
        formCard.add(dateLbl, fgbc);

        fgbc.gridy = 6;
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 1);
        Date tomorrow = cal.getTime();
        cal.add(Calendar.YEAR, 2);
        Date maxDate = cal.getTime();

        SpinnerDateModel dateModel = new SpinnerDateModel(tomorrow, tomorrow, maxDate, Calendar.DAY_OF_MONTH);
        dateSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateSpinner, "dd-MM-yyyy");
        dateSpinner.setEditor(editor);
        dateSpinner.setFont(UIHelper.FONT_BODY);
        dateSpinner.setPreferredSize(new Dimension(200, 36));
        formCard.add(dateSpinner, fgbc);

        // Confirm Button
        fgbc.gridy = 7;
        fgbc.insets = new Insets(20, 8, 8, 8);
        JButton confirmBtn = UIHelper.createAccentButton("Confirm Booking");
        confirmBtn.setPreferredSize(new Dimension(200, 42));
        confirmBtn.addActionListener(e -> handleBooking());
        formCard.add(confirmBtn, fgbc);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.55;
        gbc.weighty = 1.0;
        contentPanel.add(formCard, gbc);

        // Right Summary Card
        JPanel summaryCard = UIHelper.createCardPanel();
        summaryCard.setLayout(new BoxLayout(summaryCard, BoxLayout.Y_AXIS));
        UIHelper.addPadding(summaryCard, 24, 24, 24, 24);

        JLabel sumTitle = new JLabel("Live Fare Breakdown");
        sumTitle.setFont(UIHelper.FONT_SUBTITLE);
        sumTitle.setForeground(UIHelper.PRIMARY_COLOR);
        summaryCard.add(sumTitle);
        summaryCard.add(Box.createVerticalStrut(14));

        summaryPackageName = new JLabel("Select a package to see pricing");
        summaryPackageName.setFont(UIHelper.FONT_BUTTON);
        summaryCard.add(summaryPackageName);
        summaryCard.add(Box.createVerticalStrut(12));

        JSeparator s1 = new JSeparator();
        s1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        summaryCard.add(s1);
        summaryCard.add(Box.createVerticalStrut(12));

        summaryBasePrice = createSummaryRow(summaryCard, "Base Fare:");
        summaryRooms = createSummaryRow(summaryCard, "Rooms Needed (2/room):");
        summaryGroupType = createSummaryRow(summaryCard, "Group Category:");
        summaryDiscount = createSummaryRow(summaryCard, "Discount Applied:");
        summaryTax = createSummaryRow(summaryCard, "GST Tax (5%):");

        summaryCard.add(Box.createVerticalStrut(10));
        JSeparator s2 = new JSeparator();
        s2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        summaryCard.add(s2);
        summaryCard.add(Box.createVerticalStrut(12));

        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        JLabel gtLabel = new JLabel("Grand Total:");
        gtLabel.setFont(UIHelper.FONT_TITLE);
        gtLabel.setForeground(UIHelper.TEXT_PRIMARY);

        summaryGrandTotal = new JLabel("₹0.00");
        summaryGrandTotal.setFont(UIHelper.FONT_TITLE);
        summaryGrandTotal.setForeground(UIHelper.ACCENT_COLOR);

        totalRow.add(gtLabel, BorderLayout.WEST);
        totalRow.add(summaryGrandTotal, BorderLayout.EAST);
        summaryCard.add(totalRow);

        gbc.gridx = 1;
        gbc.weightx = 0.45;
        contentPanel.add(summaryCard, gbc);

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JLabel createSummaryRow(JPanel parent, String labelText) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(UIHelper.FONT_BODY);
        lbl.setForeground(UIHelper.TEXT_SECONDARY);

        JLabel val = new JLabel("—");
        val.setFont(UIHelper.FONT_BODY);
        val.setForeground(UIHelper.TEXT_PRIMARY);

        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.EAST);
        parent.add(row);
        return val;
    }

    public void loadPackages() {
        try {
            allPackages = packageDAO.findAll();
            packageComboBox.removeAllItems();
            packageComboBox.addItem(new PackageItem(null));
            for (TravelPackage pkg : allPackages) {
                packageComboBox.addItem(new PackageItem(pkg));
            }
        } catch (Exception ex) {
            UIHelper.showError(this, "Could not load travel packages: " + ex.getMessage());
        }
    }

    public void preselectPackage(TravelPackage pkg) {
        if (pkg == null) return;
        for (int i = 0; i < packageComboBox.getItemCount(); i++) {
            PackageItem item = packageComboBox.getItemAt(i);
            if (item != null && item.pkg != null && item.pkg.getId() == pkg.getId()) {
                packageComboBox.setSelectedIndex(i);
                break;
            }
        }
        updatePriceSummary();
    }

    private void updatePriceSummary() {
        PackageItem item = (PackageItem) packageComboBox.getSelectedItem();
        if (item == null || item.pkg == null) {
            summaryPackageName.setText("Select a package to see pricing");
            summaryBasePrice.setText("—");
            summaryRooms.setText("—");
            summaryGroupType.setText("—");
            summaryDiscount.setText("—");
            summaryTax.setText("—");
            summaryGrandTotal.setText("₹0.00");
            return;
        }

        TravelPackage pkg = item.pkg;
        int travelers = (Integer) travelersSpinner.getValue();

        summaryPackageName.setText(pkg.getName() + " (" + pkg.getPackageCategory() + ")");
        double baseTotal = pricingCalculator.calculateBaseTotal(pkg, travelers);
        summaryBasePrice.setText(PricingCalculator.formatCurrency(baseTotal) + " (" + travelers + " × " + PricingCalculator.formatCurrency(pkg.getPricePerPerson()) + ")");
        summaryRooms.setText(pricingCalculator.calculateRoomsNeeded(travelers) + " room(s)");
        summaryGroupType.setText(pricingCalculator.getGroupLabel(travelers));

        double discAmt = pricingCalculator.calculateDiscountAmount(pkg, travelers);
        double discRate = pricingCalculator.calculateDiscount(pkg, travelers) * 100;
        summaryDiscount.setText(String.format("- %s (%.1f%%)", PricingCalculator.formatCurrency(discAmt), discRate));

        double subtotal = baseTotal - discAmt;
        double taxAmt = pricingCalculator.calculateTaxAmount(subtotal);
        summaryTax.setText("+ " + PricingCalculator.formatCurrency(taxAmt));

        double grandTotal = pricingCalculator.calculateGrandTotal(pkg, travelers);
        summaryGrandTotal.setText(PricingCalculator.formatCurrency(grandTotal));
    }

    private void handleBooking() {
        PackageItem item = (PackageItem) packageComboBox.getSelectedItem();
        if (item == null || item.pkg == null) {
            UIHelper.showError(this, "Please choose a travel package from the dropdown.");
            return;
        }

        TravelPackage pkg = item.pkg;
        int travelers = (Integer) travelersSpinner.getValue();

        Date selectedDate = (Date) dateSpinner.getValue();
        LocalDate travelDate = selectedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        if (!travelDate.isAfter(LocalDate.now())) {
            UIHelper.showError(this, "Travel departure date must be in the future.");
            return;
        }

        double grandTotal = pricingCalculator.calculateGrandTotal(pkg, travelers);
        String confirmMsg = String.format(
                "Confirm booking for:\n\n" +
                "• Package: %s\n" +
                "• Travelers: %d\n" +
                "• Departure Date: %s\n" +
                "• Grand Total: %s\n\n" +
                "Proceed with this booking?",
                pkg.getName(), travelers, travelDate, PricingCalculator.formatCurrency(grandTotal));

        if (!UIHelper.showConfirm(this, confirmMsg)) {
            return;
        }

        try {
            // Save booking through service layer
            Booking booking = bookingService.createBooking(customer.getId(), pkg.getId(), travelers, travelDate);

            // Present Pay Now / Pay Later options
            Object[] options = {"Pay Now", "Pay Later"};
            int choice = JOptionPane.showOptionDialog(
                    this,
                    "Booking #" + booking.getId() + " created successfully!\n\nWould you like to pay now or pay later?",
                    "Booking Confirmed",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);

            if (choice == 0) { // Pay Now
                PaymentDialog paymentDialog = new PaymentDialog(parentFrame, booking, bookingService);
                paymentDialog.setVisible(true);
            } else { // Pay Later
                UIHelper.showSuccess(this,
                        "Booking #" + booking.getId() + " saved with status 'Pending Payment'.\nYou can complete payment anytime from the Payments tab.");
            }

            // Reset form
            packageComboBox.setSelectedIndex(0);
            travelersSpinner.setValue(2);
            updatePriceSummary();

        } catch (InvalidInputException ex) {
            UIHelper.showError(this, ex.getMessage());
        } catch (Exception ex) {
            UIHelper.showError(this, "Failed to create booking: " + ex.getMessage());
        }
    }
}
