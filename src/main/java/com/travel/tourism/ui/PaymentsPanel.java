package com.travel.tourism.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.travel.tourism.model.Booking;
import com.travel.tourism.model.Customer;
import com.travel.tourism.model.Payment;
import com.travel.tourism.service.BookingService;
import com.travel.tourism.service.PricingCalculator;
import com.travel.tourism.util.UIHelper;

/**
 * PaymentsPanel - UI class dedicated to billing, payments, and receipt history.
 *
 * <p>Separated into two coordinated sections: an action board for reservations
 * awaiting payment settlement, and an audit table displaying completed gateway transactions.</p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public class PaymentsPanel extends JPanel {

    private final Customer customer;
    private final BookingService bookingService = new BookingService();

    private JPanel pendingCardsContainer;
    private JTable paymentHistoryTable;
    private DefaultTableModel historyTableModel;

    public PaymentsPanel(Customer customer) {
        this.customer = customer;
        setLayout(new BorderLayout());
        setBackground(UIHelper.BG_COLOR);

        initUI();

        addAncestorListener(new AncestorListener() {
            @Override
            public void ancestorAdded(AncestorEvent event) {
                refreshData();
            }
            @Override
            public void ancestorRemoved(AncestorEvent event) {}
            @Override
            public void ancestorMoved(AncestorEvent event) {}
        });
    }

    private void initUI() {
        // Top Header
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JPanel header = UIHelper.createHeaderPanel("Payment Central",
                "Complete outstanding payments for your pending reservations and view transaction receipts.");
        topPanel.add(header, BorderLayout.CENTER);

        JPanel refreshWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 20));
        refreshWrap.setOpaque(false);
        JButton refreshBtn = UIHelper.createOutlineButton("↻ Refresh");
        refreshBtn.addActionListener(e -> refreshData());
        refreshWrap.add(refreshBtn);
        topPanel.add(refreshWrap, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Center split pane: Top = Pending payments, Bottom = History
        JPanel pendingSection = createPendingSection();
        JPanel historySection = createHistorySection();

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, pendingSection, historySection);
        splitPane.setDividerLocation(260);
        splitPane.setResizeWeight(0.4);
        splitPane.setBorder(null);

        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createPendingSection() {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(UIHelper.BG_COLOR);
        UIHelper.addPadding(section, 10, 20, 10, 20);

        JLabel sectionTitle = new JLabel("Pending Payments (Action Required)");
        sectionTitle.setFont(UIHelper.FONT_SUBTITLE);
        sectionTitle.setForeground(UIHelper.PRIMARY_COLOR);
        sectionTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        section.add(sectionTitle, BorderLayout.NORTH);

        pendingCardsContainer = new JPanel();
        pendingCardsContainer.setLayout(new BoxLayout(pendingCardsContainer, BoxLayout.Y_AXIS));
        pendingCardsContainer.setBackground(UIHelper.BG_COLOR);

        JScrollPane scrollPane = new JScrollPane(pendingCardsContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(UIHelper.BG_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(12);

        section.add(scrollPane, BorderLayout.CENTER);
        return section;
    }

    private JPanel createHistorySection() {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(UIHelper.BG_COLOR);
        UIHelper.addPadding(section, 10, 20, 15, 20);

        JLabel sectionTitle = new JLabel("Payment History & Receipts");
        sectionTitle.setFont(UIHelper.FONT_SUBTITLE);
        sectionTitle.setForeground(UIHelper.PRIMARY_COLOR);
        sectionTitle.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        section.add(sectionTitle, BorderLayout.NORTH);

        String[] columns = {"Payment ID", "Booking ID", "Method", "Amount Paid", "Transaction ID", "Status", "Payment Date"};
        historyTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        paymentHistoryTable = new JTable(historyTableModel);
        UIHelper.styleTable(paymentHistoryTable);
        paymentHistoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        DefaultTableCellRenderer badgeRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                setHorizontalAlignment(JLabel.CENTER);
                String val = String.valueOf(value);
                if (!isSelected) {
                    if ("SUCCESS".equalsIgnoreCase(val)) {
                        setForeground(UIHelper.SUCCESS_COLOR);
                        setFont(UIHelper.FONT_BUTTON);
                    } else if ("FAILED".equalsIgnoreCase(val)) {
                        setForeground(UIHelper.ERROR_COLOR);
                        setFont(UIHelper.FONT_BUTTON);
                    } else {
                        setForeground(UIHelper.TEXT_PRIMARY);
                    }
                }
                return c;
            }
        };

        paymentHistoryTable.getColumnModel().getColumn(5).setCellRenderer(badgeRenderer);

        JScrollPane scroll = new JScrollPane(paymentHistoryTable);
        scroll.getViewport().setBackground(UIHelper.CARD_COLOR);
        section.add(scroll, BorderLayout.CENTER);

        return section;
    }

    public void refreshData() {
        refreshPendingPayments();
        refreshPaymentHistory();
    }

    private void refreshPendingPayments() {
        pendingCardsContainer.removeAll();

        try {
            List<Booking> pending = bookingService.getPendingPaymentBookings(customer.getId());

            if (pending.isEmpty()) {
                JPanel emptyCard = UIHelper.createCardPanel();
                emptyCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
                emptyCard.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 24));
                JLabel noPendingLbl = new JLabel("✓ No pending payments! All your active bookings are settled.");
                noPendingLbl.setFont(UIHelper.FONT_BODY);
                noPendingLbl.setForeground(UIHelper.SUCCESS_COLOR);
                emptyCard.add(noPendingLbl);
                pendingCardsContainer.add(emptyCard);
            } else {
                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMM yyyy");
                for (Booking b : pending) {
                    JPanel card = UIHelper.createCardPanel();
                    card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
                    card.setLayout(new BorderLayout(15, 0));
                    UIHelper.addPadding(card, 12, 18, 12, 18);

                    // Left Details
                    JPanel left = new JPanel();
                    left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
                    left.setOpaque(false);

                    JLabel pkgName = new JLabel("Booking #" + b.getId() + " — " +
                            (b.getPackageName() != null ? b.getPackageName() : "Package #" + b.getPackageId()));
                    pkgName.setFont(UIHelper.FONT_BUTTON);
                    pkgName.setForeground(UIHelper.TEXT_PRIMARY);

                    String dateStr = b.getTravelDate() != null ? b.getTravelDate().format(dtf) : "N/A";
                    JLabel sub = new JLabel(String.format("Departure: %s | Travelers: %d | Status: %s",
                            dateStr, b.getTravelers(), b.getStatus()));
                    sub.setFont(UIHelper.FONT_SMALL);
                    sub.setForeground(UIHelper.TEXT_SECONDARY);

                    left.add(pkgName);
                    left.add(Box.createVerticalStrut(4));
                    left.add(sub);
                    card.add(left, BorderLayout.CENTER);

                    // Right Price + Button
                    JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 6));
                    right.setOpaque(false);

                    JLabel amtLbl = new JLabel(PricingCalculator.formatCurrency(b.getTotalPrice()));
                    amtLbl.setFont(UIHelper.FONT_TITLE.deriveFont(18f));
                    amtLbl.setForeground(UIHelper.ACCENT_COLOR);

                    JButton payBtn = UIHelper.createAccentButton("Pay Now");
                    payBtn.setPreferredSize(new Dimension(110, 36));
                    payBtn.addActionListener(e -> {
                        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
                        PaymentDialog dialog = new PaymentDialog(parentFrame, b, bookingService);
                        dialog.setVisible(true);
                        if (dialog.isPaymentSuccessful()) {
                            refreshData();
                        }
                    });

                    right.add(amtLbl);
                    right.add(payBtn);
                    card.add(right, BorderLayout.EAST);

                    pendingCardsContainer.add(card);
                    pendingCardsContainer.add(Box.createVerticalStrut(8));
                }
            }
        } catch (Exception ex) {
            JLabel errLbl = new JLabel("Error loading pending payments: " + ex.getMessage());
            errLbl.setForeground(UIHelper.ERROR_COLOR);
            pendingCardsContainer.add(errLbl);
        }

        pendingCardsContainer.revalidate();
        pendingCardsContainer.repaint();
    }

    private void refreshPaymentHistory() {
        historyTableModel.setRowCount(0);
        try {
            List<Payment> payments = bookingService.getUserPayments(customer.getId());
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

            for (Payment p : payments) {
                String dateStr = p.getPaymentDate() != null ? p.getPaymentDate().format(dtf) : "—";
                historyTableModel.addRow(new Object[]{
                    "#" + p.getId(),
                    "#" + p.getBookingId(),
                    p.getMethod(),
                    PricingCalculator.formatCurrency(p.getAmount()),
                    p.getTransactionId() != null ? p.getTransactionId() : "—",
                    p.getStatus(),
                    dateStr
                });
            }
        } catch (Exception ex) {
            UIHelper.showError(this, "Could not load payment history: " + ex.getMessage());
        }
    }
}
