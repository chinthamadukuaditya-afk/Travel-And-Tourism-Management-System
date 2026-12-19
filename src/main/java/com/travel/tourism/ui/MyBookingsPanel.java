package com.travel.tourism.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.travel.tourism.dao.PackageDAO;
import com.travel.tourism.model.Booking;
import com.travel.tourism.model.Customer;
import com.travel.tourism.model.TravelPackage;
import com.travel.tourism.service.BookingService;
import com.travel.tourism.service.PricingCalculator;
import com.travel.tourism.util.UIHelper;

/**
 * MyBookingsPanel - UI class for managing customer reservations.
 *
 * <p>Displays customer bookings in a styled table with real-time status indicators.
 * Supports viewing full package itineraries, initiating payments for pending trips,
 * and cancellation of upcoming reservations.</p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public class MyBookingsPanel extends JPanel {

    private final Customer customer;
    private final BookingService bookingService = new BookingService();
    private final PackageDAO packageDAO = new PackageDAO();

    private JTable bookingsTable;
    private DefaultTableModel tableModel;
    private List<Booking> currentBookings;

    private JButton viewDetailsBtn;
    private JButton payNowBtn;
    private JButton cancelBtn;

    public MyBookingsPanel(Customer customer) {
        this.customer = customer;
        setLayout(new BorderLayout());
        setBackground(UIHelper.BG_COLOR);

        initUI();

        // Refresh when panel is displayed
        addAncestorListener(new AncestorListener() {
            @Override
            public void ancestorAdded(AncestorEvent event) {
                refreshBookings();
            }
            @Override
            public void ancestorRemoved(AncestorEvent event) {}
            @Override
            public void ancestorMoved(AncestorEvent event) {}
        });
    }

    private void initUI() {
        // Top Bar
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JPanel header = UIHelper.createHeaderPanel("My Bookings",
                "Review your active and past reservations, complete pending payments, or cancel upcoming trips.");
        topPanel.add(header, BorderLayout.CENTER);

        JPanel refreshWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 20));
        refreshWrap.setOpaque(false);
        JButton refreshBtn = UIHelper.createOutlineButton("↻ Refresh");
        refreshBtn.addActionListener(e -> refreshBookings());
        refreshWrap.add(refreshBtn);
        topPanel.add(refreshWrap, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Center Table
        String[] columns = {
            "Booking ID", "Package Name", "Destination", "Travel Date",
            "Travelers", "Total Price", "Booking Status", "Payment Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bookingsTable = new JTable(tableModel);
        UIHelper.styleTable(bookingsTable);
        bookingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Custom Cell Renderers for badges and formatted currency
        bookingsTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                setHorizontalAlignment(JLabel.RIGHT);
                return c;
            }
        });

        DefaultTableCellRenderer badgeRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                setHorizontalAlignment(JLabel.CENTER);
                String val = String.valueOf(value);
                if (!isSelected) {
                    if ("CONFIRMED".equalsIgnoreCase(val) || "SUCCESS".equalsIgnoreCase(val)) {
                        setForeground(UIHelper.SUCCESS_COLOR);
                        setFont(UIHelper.FONT_BUTTON);
                    } else if ("PENDING_PAYMENT".equalsIgnoreCase(val) || "PENDING".equalsIgnoreCase(val) || "NOT_PAID".equalsIgnoreCase(val)) {
                        setForeground(UIHelper.WARNING_COLOR);
                        setFont(UIHelper.FONT_BUTTON);
                    } else if ("CANCELLED".equalsIgnoreCase(val) || "FAILED".equalsIgnoreCase(val)) {
                        setForeground(UIHelper.ERROR_COLOR);
                        setFont(UIHelper.FONT_BUTTON);
                    } else {
                        setForeground(UIHelper.TEXT_PRIMARY);
                    }
                }
                return c;
            }
        };

        bookingsTable.getColumnModel().getColumn(6).setCellRenderer(badgeRenderer);
        bookingsTable.getColumnModel().getColumn(7).setCellRenderer(badgeRenderer);

        bookingsTable.getSelectionModel().addListSelectionListener(e -> updateButtonStates());

        JScrollPane scrollPane = new JScrollPane(bookingsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        scrollPane.getViewport().setBackground(UIHelper.CARD_COLOR);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Action Bar
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 16));
        bottomBar.setBackground(UIHelper.BG_COLOR);

        viewDetailsBtn = UIHelper.createOutlineButton("View Details");
        viewDetailsBtn.setEnabled(false);
        viewDetailsBtn.addActionListener(e -> handleViewDetails());

        payNowBtn = UIHelper.createAccentButton("Pay Now");
        payNowBtn.setEnabled(false);
        payNowBtn.addActionListener(e -> handlePayNow());

        cancelBtn = UIHelper.createDangerButton("Cancel Booking");
        cancelBtn.setEnabled(false);
        cancelBtn.addActionListener(e -> handleCancelBooking());

        bottomBar.add(viewDetailsBtn);
        bottomBar.add(payNowBtn);
        bottomBar.add(cancelBtn);

        add(bottomBar, BorderLayout.SOUTH);
    }

    public void refreshBookings() {
        try {
            currentBookings = bookingService.getUserBookings(customer.getId());
            tableModel.setRowCount(0);

            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMM yyyy");
            for (Booking b : currentBookings) {
                tableModel.addRow(new Object[]{
                    "#" + b.getId(),
                    b.getPackageName() != null ? b.getPackageName() : "Package #" + b.getPackageId(),
                    b.getDestinationName() != null ? b.getDestinationName() : "—",
                    b.getTravelDate() != null ? b.getTravelDate().format(dtf) : "—",
                    b.getTravelers() + " traveler(s)",
                    PricingCalculator.formatCurrency(b.getTotalPrice()),
                    b.getStatus(),
                    b.getPaymentStatus() != null ? b.getPaymentStatus() : "NOT_PAID"
                });
            }
            updateButtonStates();
        } catch (Exception ex) {
            UIHelper.showError(this, "Could not load bookings: " + ex.getMessage());
        }
    }

    private void updateButtonStates() {
        int selectedRow = bookingsTable.getSelectedRow();
        if (selectedRow < 0 || currentBookings == null || selectedRow >= currentBookings.size()) {
            viewDetailsBtn.setEnabled(false);
            payNowBtn.setEnabled(false);
            cancelBtn.setEnabled(false);
            return;
        }

        Booking b = currentBookings.get(selectedRow);
        viewDetailsBtn.setEnabled(true);

        // Pay now enabled only if status is PENDING_PAYMENT
        boolean isPending = "PENDING_PAYMENT".equalsIgnoreCase(b.getStatus()) ||
                            !"SUCCESS".equalsIgnoreCase(b.getPaymentStatus());
        payNowBtn.setEnabled(isPending && !"CANCELLED".equalsIgnoreCase(b.getStatus()));

        // Cancel enabled only if not already cancelled and travel date is future
        boolean isFuture = b.getTravelDate() != null && b.getTravelDate().isAfter(LocalDate.now());
        cancelBtn.setEnabled(isFuture && !"CANCELLED".equalsIgnoreCase(b.getStatus()));
    }

    private void handleViewDetails() {
        int selectedRow = bookingsTable.getSelectedRow();
        if (selectedRow < 0) return;
        Booking b = currentBookings.get(selectedRow);

        TravelPackage pkg = packageDAO.findById(b.getPackageId());
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);

        if (pkg != null) {
            PackageDetailDialog dialog = new PackageDetailDialog(parentFrame, pkg, b.getTravelers());
            dialog.setVisible(true);
        } else {
            UIHelper.showInfo(this, "Booking Details",
                    String.format("Booking #%d\nPackage ID: %d\nTravelers: %d\nDeparture: %s\nTotal: %s\nStatus: %s",
                            b.getId(), b.getPackageId(), b.getTravelers(), b.getTravelDate(),
                            PricingCalculator.formatCurrency(b.getTotalPrice()), b.getStatus()));
        }
    }

    private void handlePayNow() {
        int selectedRow = bookingsTable.getSelectedRow();
        if (selectedRow < 0) return;
        Booking b = currentBookings.get(selectedRow);

        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        PaymentDialog dialog = new PaymentDialog(parentFrame, b, bookingService);
        dialog.setVisible(true);

        if (dialog.isPaymentSuccessful()) {
            refreshBookings();
        }
    }

    private void handleCancelBooking() {
        int selectedRow = bookingsTable.getSelectedRow();
        if (selectedRow < 0) return;
        Booking b = currentBookings.get(selectedRow);

        boolean confirm = UIHelper.showConfirm(this,
                "Are you sure you want to cancel Booking #" + b.getId() + " for " + b.getPackageName() + "?\n\n" +
                "According to cancellation policy, this action cannot be undone.");

        if (!confirm) return;

        try {
            boolean success = bookingService.cancelBooking(b.getId());
            if (success) {
                UIHelper.showSuccess(this, "Booking #" + b.getId() + " has been cancelled successfully.");
                refreshBookings();
            } else {
                UIHelper.showError(this, "Failed to cancel booking.");
            }
        } catch (Exception ex) {
            UIHelper.showError(this, "Cancellation error: " + ex.getMessage());
        }
    }
}
