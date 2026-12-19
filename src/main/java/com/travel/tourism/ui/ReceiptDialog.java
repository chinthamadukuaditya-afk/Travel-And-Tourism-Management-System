package com.travel.tourism.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;

import com.travel.tourism.model.Booking;
import com.travel.tourism.service.PricingCalculator;
import com.travel.tourism.util.UIHelper;

/**
 * ReceiptDialog - Demonstrates UI modularity and Encapsulation.
 *
 * <p>Presents a clean, printable-style receipt after successful payment
 * processing, detailing transaction reference, amount, package, and travel dates.</p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public class ReceiptDialog extends JDialog {

    private final Booking booking;
    private final String transactionId;
    private final String paymentMethod;
    private final double amount;

    public ReceiptDialog(Frame parent, Booking booking, String transactionId, String paymentMethod, double amount) {
        super(parent, "Payment Receipt - " + transactionId, true);
        this.booking = booking;
        this.transactionId = transactionId;
        this.paymentMethod = paymentMethod;
        this.amount = amount;

        initUI();
    }

    private void initUI() {
        setSize(500, 580);
        setLocationRelativeTo(getParent());
        setResizable(false);
        setLayout(new BorderLayout());

        JPanel card = UIHelper.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        UIHelper.addPadding(card, 24, 28, 24, 28);

        // Header
        JLabel successIcon = new JLabel("✓", SwingConstants.CENTER);
        successIcon.setFont(UIHelper.FONT_TITLE.deriveFont(38f));
        successIcon.setForeground(UIHelper.SUCCESS_COLOR);
        successIcon.setAlignmentX(CENTER_ALIGNMENT);
        card.add(successIcon);

        JLabel titleLbl = new JLabel("Payment Successful!", SwingConstants.CENTER);
        titleLbl.setFont(UIHelper.FONT_TITLE);
        titleLbl.setForeground(UIHelper.TEXT_PRIMARY);
        titleLbl.setAlignmentX(CENTER_ALIGNMENT);
        card.add(titleLbl);

        JLabel subLbl = new JLabel("Thank you for your booking with Travel & Tourism", SwingConstants.CENTER);
        subLbl.setFont(UIHelper.FONT_SMALL);
        subLbl.setForeground(UIHelper.TEXT_SECONDARY);
        subLbl.setAlignmentX(CENTER_ALIGNMENT);
        card.add(subLbl);

        card.add(Box.createVerticalStrut(15));
        JSeparator sep1 = new JSeparator();
        sep1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        card.add(sep1);
        card.add(Box.createVerticalStrut(15));

        // Details grid
        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        int row = 0;
        addDetailRow(detailsPanel, gbc, row++, "Transaction ID:", transactionId);
        addDetailRow(detailsPanel, gbc, row++, "Payment Method:", paymentMethod);
        addDetailRow(detailsPanel, gbc, row++, "Amount Paid:", PricingCalculator.formatCurrency(amount));
        addDetailRow(detailsPanel, gbc, row++, "Date & Time:",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));

        if (booking != null) {
            addDetailRow(detailsPanel, gbc, row++, "Booking ID:", "#" + booking.getId());
            addDetailRow(detailsPanel, gbc, row++, "Package Name:",
                    booking.getPackageName() != null ? booking.getPackageName() : "Package #" + booking.getPackageId());
            addDetailRow(detailsPanel, gbc, row++, "Travelers:", String.valueOf(booking.getTravelers()));
            addDetailRow(detailsPanel, gbc, row++, "Travel Date:",
                    booking.getTravelDate() != null ? booking.getTravelDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy")) : "N/A");
            addDetailRow(detailsPanel, gbc, row++, "Booking Status:", "CONFIRMED");
        }

        card.add(detailsPanel);

        card.add(Box.createVerticalStrut(15));
        JSeparator sep2 = new JSeparator();
        sep2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        card.add(sep2);
        card.add(Box.createVerticalStrut(15));

        // Footer note
        JLabel footerNote = new JLabel("A confirmation email has been sent to your registered address.", SwingConstants.CENTER);
        footerNote.setFont(UIHelper.FONT_SMALL);
        footerNote.setForeground(UIHelper.TEXT_SECONDARY);
        footerNote.setAlignmentX(CENTER_ALIGNMENT);
        card.add(footerNote);

        add(card, BorderLayout.CENTER);

        // Bottom close button
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setBackground(UIHelper.BG_COLOR);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 15, 10));

        JButton closeBtn = UIHelper.createPrimaryButton("Close Receipt");
        closeBtn.setPreferredSize(new Dimension(160, 40));
        closeBtn.addActionListener(e -> dispose());
        btnPanel.add(closeBtn);

        add(btnPanel, BorderLayout.SOUTH);
    }

    private void addDetailRow(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.4;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UIHelper.FONT_BODY);
        lbl.setForeground(UIHelper.TEXT_SECONDARY);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.6;
        JLabel val = new JLabel(value);
        val.setFont(UIHelper.FONT_BUTTON);
        val.setForeground(UIHelper.TEXT_PRIMARY);
        panel.add(val, gbc);
    }
}
