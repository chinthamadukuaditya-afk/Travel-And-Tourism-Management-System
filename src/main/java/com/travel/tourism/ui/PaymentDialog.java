package com.travel.tourism.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.Year;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

import com.travel.tourism.exception.PaymentFailedException;
import com.travel.tourism.model.Booking;
import com.travel.tourism.model.CardPayment;
import com.travel.tourism.model.NetBankingPayment;
import com.travel.tourism.model.Payment;
import com.travel.tourism.model.UpiPayment;
import com.travel.tourism.service.BookingService;
import com.travel.tourism.service.PricingCalculator;
import com.travel.tourism.util.UIHelper;

/**
 * PaymentDialog - Demonstrates POLYMORPHISM in action.
 *
 * <p>Presents interactive payment options (UPI, Card, Net Banking). Instantiates
 * the appropriate {@link Payment} subclass polymorphically and processes it via
 * {@link BookingService}.</p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public class PaymentDialog extends JDialog {

    private final Frame parent;
    private final Booking booking;
    private final BookingService bookingService;
    private boolean paymentSuccessful = false;

    // Tabs
    private JTabbedPane tabbedPane;

    // UPI Fields
    private JTextField upiField;

    // Card Fields
    private JTextField cardNumberField;
    private JTextField cardNameField;
    private JComboBox<String> monthCombo;
    private JComboBox<String> yearCombo;
    private JPasswordField cvvField;

    // Net Banking Fields
    private JComboBox<String> bankCombo;

    public PaymentDialog(Frame parent, Booking booking, BookingService bookingService) {
        super(parent, "Payment Gateway - Booking #" + (booking != null ? booking.getId() : ""), true);
        this.parent = parent;
        this.booking = booking;
        this.bookingService = bookingService != null ? bookingService : new BookingService();

        initUI();
    }

    public boolean isPaymentSuccessful() {
        return paymentSuccessful;
    }

    private void initUI() {
        setSize(560, 620);
        setLocationRelativeTo(parent);
        setResizable(false);
        setLayout(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(UIHelper.PRIMARY_COLOR);
        UIHelper.addPadding(headerPanel, 20, 24, 20, 24);

        JLabel titleLbl = new JLabel("Secure Payment Checkout");
        titleLbl.setFont(UIHelper.FONT_TITLE);
        titleLbl.setForeground(java.awt.Color.WHITE);
        headerPanel.add(titleLbl);

        double totalAmount = booking != null ? booking.getTotalPrice() : 0.0;
        JLabel amountLbl = new JLabel("Total Payable: " + PricingCalculator.formatCurrency(totalAmount));
        amountLbl.setFont(UIHelper.FONT_SUBTITLE);
        amountLbl.setForeground(UIHelper.ACCENT_LIGHT);
        headerPanel.add(Box.createVerticalStrut(6));
        headerPanel.add(amountLbl);

        add(headerPanel, BorderLayout.NORTH);

        // Center tabs
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UIHelper.FONT_BUTTON);

        tabbedPane.addTab("  UPI Payment  ", createUpiPanel());
        tabbedPane.addTab("  Credit / Debit Card  ", createCardPanel());
        tabbedPane.addTab("  Net Banking  ", createNetBankingPanel());

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(UIHelper.BG_COLOR);
        UIHelper.addPadding(centerWrapper, 16, 20, 16, 20);
        centerWrapper.add(tabbedPane, BorderLayout.CENTER);

        add(centerWrapper, BorderLayout.CENTER);

        // Bottom Action Buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        actionPanel.setBackground(UIHelper.BG_COLOR);

        JButton cancelBtn = UIHelper.createOutlineButton("Cancel");
        cancelBtn.setPreferredSize(new Dimension(110, 40));
        cancelBtn.addActionListener(e -> dispose());

        JButton payBtn = UIHelper.createAccentButton("Pay Now " + PricingCalculator.formatCurrency(totalAmount));
        payBtn.setPreferredSize(new Dimension(220, 40));
        payBtn.addActionListener(e -> handlePayment());

        actionPanel.add(cancelBtn);
        actionPanel.add(payBtn);

        add(actionPanel, BorderLayout.SOUTH);
    }

    private JPanel createUpiPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIHelper.CARD_COLOR);
        UIHelper.addPadding(panel, 20, 20, 20, 20);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;

        JLabel infoLbl = new JLabel("<html><b>Supported Apps:</b> Google Pay, PhonePe, Paytm, BHIM, Amazon Pay</html>");
        infoLbl.setFont(UIHelper.FONT_BODY);
        panel.add(infoLbl, gbc);

        gbc.gridy = 1;
        JLabel lbl = new JLabel("Enter your UPI ID / VPA:");
        lbl.setFont(UIHelper.FONT_BUTTON);
        panel.add(lbl, gbc);

        gbc.gridy = 2;
        upiField = UIHelper.createStyledTextField("e.g. mobile@upi or username@okaxis");
        panel.add(upiField, gbc);

        gbc.gridy = 3;
        JLabel hintLbl = new JLabel("Example format: username@bank (e.g. aditya@oksbi)");
        hintLbl.setFont(UIHelper.FONT_SMALL);
        hintLbl.setForeground(UIHelper.TEXT_SECONDARY);
        panel.add(hintLbl, gbc);

        return panel;
    }

    private JPanel createCardPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIHelper.CARD_COLOR);
        UIHelper.addPadding(panel, 15, 20, 15, 20);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        // Cardholder Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel nameLbl = new JLabel("Cardholder Name:");
        nameLbl.setFont(UIHelper.FONT_BUTTON);
        panel.add(nameLbl, gbc);

        gbc.gridy = 1;
        cardNameField = UIHelper.createStyledTextField("Name as printed on card");
        panel.add(cardNameField, gbc);

        // Card Number
        gbc.gridy = 2;
        JLabel numberLbl = new JLabel("Card Number (16 digits):");
        numberLbl.setFont(UIHelper.FONT_BUTTON);
        panel.add(numberLbl, gbc);

        gbc.gridy = 3;
        cardNumberField = UIHelper.createStyledTextField("4532 0150 1234 5678");
        panel.add(cardNumberField, gbc);

        // Expiry and CVV row
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.weightx = 0.6;
        JLabel expiryLbl = new JLabel("Expiry Date:");
        expiryLbl.setFont(UIHelper.FONT_BUTTON);
        panel.add(expiryLbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.4;
        JLabel cvvLbl = new JLabel("CVV (3 digits):");
        cvvLbl.setFont(UIHelper.FONT_BUTTON);
        panel.add(cvvLbl, gbc);

        // Expiry selector
        gbc.gridy = 5;
        gbc.gridx = 0;
        JPanel expiryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        expiryPanel.setOpaque(false);

        String[] months = {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"};
        monthCombo = new JComboBox<>(months);

        int currentYear = Year.now().getValue();
        String[] years = new String[12];
        for (int i = 0; i < 12; i++) {
            years[i] = String.valueOf(currentYear + i);
        }
        yearCombo = new JComboBox<>(years);

        expiryPanel.add(monthCombo);
        expiryPanel.add(new JLabel("/"));
        expiryPanel.add(yearCombo);
        panel.add(expiryPanel, gbc);

        // CVV Field
        gbc.gridx = 1;
        cvvField = UIHelper.createStyledPasswordField("CVV");
        cvvField.setColumns(5);
        panel.add(cvvField, gbc);

        return panel;
    }

    private JPanel createNetBankingPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIHelper.CARD_COLOR);
        UIHelper.addPadding(panel, 20, 20, 20, 20);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;

        JLabel lbl = new JLabel("Select Your Bank:");
        lbl.setFont(UIHelper.FONT_BUTTON);
        panel.add(lbl, gbc);

        gbc.gridy = 1;
        String[] banks = {
            "Select Bank",
            "State Bank of India (SBI)",
            "HDFC Bank",
            "ICICI Bank",
            "Axis Bank",
            "Punjab National Bank (PNB)",
            "Bank of Baroda",
            "Kotak Mahindra Bank",
            "Canara Bank",
            "Union Bank of India",
            "IndusInd Bank",
            "Yes Bank"
        };
        bankCombo = new JComboBox<>(banks);
        bankCombo.setFont(UIHelper.FONT_BODY);
        panel.add(bankCombo, gbc);

        gbc.gridy = 2;
        JLabel info = new JLabel("<html><i>You will be redirected to the secure banking gateway to authorize the transaction.</i></html>");
        info.setFont(UIHelper.FONT_SMALL);
        info.setForeground(UIHelper.TEXT_SECONDARY);
        panel.add(info, gbc);

        return panel;
    }

    private void handlePayment() {
        if (booking == null) {
            UIHelper.showError(this, "No valid booking associated with payment.");
            return;
        }

        int selectedTab = tabbedPane.getSelectedIndex();
        Payment payment;
        double amount = booking.getTotalPrice();

        try {
            // Polymorphism: instantiate concrete subclass depending on selected tab
            switch (selectedTab) {
                case 0: { // UPI
                    String upiId = upiField.getText().trim();
                    payment = new UpiPayment(booking.getId(), amount, upiId);
                    break;
                }
                case 1: { // Card
                    String cardName = cardNameField.getText().trim();
                    String cardNum = cardNumberField.getText().trim().replace(" ", "");
                    int month = Integer.parseInt((String) monthCombo.getSelectedItem());
                    int year = Integer.parseInt((String) yearCombo.getSelectedItem());
                    String cvv = new String(cvvField.getPassword()).trim();

                    payment = new CardPayment(booking.getId(), amount, cardNum, cardName, month, year, cvv);
                    break;
                }
                case 2: { // Net Banking
                    String bank = (String) bankCombo.getSelectedItem();
                    payment = new NetBankingPayment(booking.getId(), amount, bank);
                    break;
                }
                default:
                    UIHelper.showError(this, "Please choose a payment method.");
                    return;
            }

            // Process payment through service layer
            String txnId = bookingService.processPayment(booking.getId(), payment);
            paymentSuccessful = true;

            // Show receipt dialog
            dispose();
            ReceiptDialog receiptDialog = new ReceiptDialog(parent, booking, txnId, payment.getPaymentMethod(), amount);
            receiptDialog.setVisible(true);

        } catch (PaymentFailedException ex) {
            UIHelper.showError(this, ex.getMessage());
        } catch (Exception ex) {
            UIHelper.showError(this, "Payment processing error: " + ex.getMessage());
        }
    }
}
