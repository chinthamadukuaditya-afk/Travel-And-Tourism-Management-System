package com.travel.tourism.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;

import com.travel.tourism.model.Customer;
import com.travel.tourism.model.TravelPackage;
import com.travel.tourism.util.UIHelper;

/**
 * DashboardFrame - Main Application Window after user authentication.
 *
 * <p>Demonstrates the {@link CardLayout} pattern for seamless desktop tab switching.
 * Coordinates sidebar navigation across the customer lifecycle: Profile, Package
 * Discovery, Reservations, Checkout/Payments, and System Documentation.</p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public class DashboardFrame extends JFrame {

    private Customer currentCustomer;

    // Layout components
    private JPanel sidebarPanel;
    private JPanel contentArea;
    private CardLayout cardLayout;

    // Header labels
    private JLabel welcomeLabel;

    // Child panels
    private PersonalDetailsPanel personalDetailsPanel;
    private UpdateDetailsPanel updateDetailsPanel;
    private CheckPackagesPanel checkPackagesPanel;
    private BookPackagePanel bookPackagePanel;
    private MyBookingsPanel myBookingsPanel;
    private PaymentsPanel paymentsPanel;
    private AboutPanel aboutPanel;

    // Sidebar navigation tracking
    private final List<JButton> navButtons = new ArrayList<>();
    private final List<String> cardNames = new ArrayList<>();

    // Card identifiers
    public static final String CARD_PERSONAL = "PERSONAL";
    public static final String CARD_UPDATE = "UPDATE";
    public static final String CARD_CHECK_PKGS = "CHECK_PKGS";
    public static final String CARD_BOOK_PKG = "BOOK_PKG";
    public static final String CARD_BOOKINGS = "MY_BOOKINGS";
    public static final String CARD_PAYMENTS = "PAYMENTS";
    public static final String CARD_ABOUT = "ABOUT";

    public DashboardFrame(Customer customer) {
        super("Travel & Tourism Management System - Welcome " + (customer != null ? customer.getName() : ""));
        this.currentCustomer = customer;

        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 750);
        setMinimumSize(new Dimension(1024, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. Sidebar (WEST)
        sidebarPanel = createSidebar();
        add(sidebarPanel, BorderLayout.WEST);

        // 2. Content Area (CENTER - CardLayout)
        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(UIHelper.BG_COLOR);

        // Initialize view panels
        personalDetailsPanel = new PersonalDetailsPanel(currentCustomer);
        updateDetailsPanel = new UpdateDetailsPanel(currentCustomer, this::onProfileUpdated);
        checkPackagesPanel = new CheckPackagesPanel(currentCustomer);
        checkPackagesPanel.setDashboardFrame(this);
        bookPackagePanel = new BookPackagePanel(currentCustomer);
        myBookingsPanel = new MyBookingsPanel(currentCustomer);
        paymentsPanel = new PaymentsPanel(currentCustomer);
        aboutPanel = new AboutPanel();

        // Register cards
        contentArea.add(checkPackagesPanel, CARD_CHECK_PKGS); // Default starting view
        contentArea.add(personalDetailsPanel, CARD_PERSONAL);
        contentArea.add(updateDetailsPanel, CARD_UPDATE);
        contentArea.add(bookPackagePanel, CARD_BOOK_PKG);
        contentArea.add(myBookingsPanel, CARD_BOOKINGS);
        contentArea.add(paymentsPanel, CARD_PAYMENTS);
        contentArea.add(aboutPanel, CARD_ABOUT);

        add(contentArea, BorderLayout.CENTER);

        // Default selection: Check Packages
        setActiveCard(CARD_CHECK_PKGS);

        setVisible(true);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(UIHelper.SIDEBAR_WIDTH, getHeight()));
        sidebar.setBackground(UIHelper.PRIMARY_DARK);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        // App Brand Header
        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setOpaque(false);
        UIHelper.addPadding(brandPanel, 20, 16, 12, 16);

        JLabel logoLbl = new JLabel("✈ Travel & Tourism");
        logoLbl.setFont(UIHelper.FONT_TITLE.deriveFont(20f));
        logoLbl.setForeground(Color.WHITE);
        logoLbl.setAlignmentX(LEFT_ALIGNMENT);
        brandPanel.add(logoLbl);

        JLabel subBrand = new JLabel("Management System");
        subBrand.setFont(UIHelper.FONT_SMALL);
        subBrand.setForeground(new Color(179, 229, 252));
        subBrand.setAlignmentX(LEFT_ALIGNMENT);
        brandPanel.add(subBrand);

        brandPanel.add(Box.createVerticalStrut(14));

        welcomeLabel = new JLabel("Welcome, " + (currentCustomer != null ? currentCustomer.getName() : "Guest"));
        welcomeLabel.setFont(UIHelper.FONT_BODY);
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setAlignmentX(LEFT_ALIGNMENT);
        brandPanel.add(welcomeLabel);

        brandPanel.add(Box.createVerticalStrut(10));
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        sep.setForeground(new Color(255, 255, 255, 60));
        brandPanel.add(sep);

        sidebar.add(brandPanel);

        // Navigation Buttons
        addNavItem(sidebar, "🔍 Check Packages", CARD_CHECK_PKGS);
        addNavItem(sidebar, "📦 Book Package", CARD_BOOK_PKG);
        addNavItem(sidebar, "📅 My Bookings", CARD_BOOKINGS);
        addNavItem(sidebar, "💳 Payments", CARD_PAYMENTS);
        addNavItem(sidebar, "📋 Personal Details", CARD_PERSONAL);
        addNavItem(sidebar, "✏️ Update Details", CARD_UPDATE);
        addNavItem(sidebar, "ℹ️ About / Help", CARD_ABOUT);

        // Spacer to push Logout to bottom
        sidebar.add(Box.createVerticalGlue());

        // Logout Button
        JPanel logoutPanel = new JPanel(new BorderLayout());
        logoutPanel.setOpaque(false);
        UIHelper.addPadding(logoutPanel, 12, 12, 16, 12);

        JButton logoutBtn = UIHelper.createDangerButton("🚪 Logout");
        logoutBtn.setPreferredSize(new Dimension(UIHelper.SIDEBAR_WIDTH - 24, 40));
        logoutBtn.addActionListener(e -> handleLogout());
        logoutPanel.add(logoutBtn, BorderLayout.CENTER);

        sidebar.add(logoutPanel);

        return sidebar;
    }

    private void addNavItem(JPanel container, String text, String cardName) {
        JButton btn = UIHelper.createSidebarButton(text, false);
        btn.setMaximumSize(new Dimension(UIHelper.SIDEBAR_WIDTH, 44));
        btn.addActionListener(e -> setActiveCard(cardName));

        navButtons.add(btn);
        cardNames.add(cardName);
        container.add(btn);
    }

    public void setActiveCard(String cardName) {
        cardLayout.show(contentArea, cardName);

        // Highlight active button
        for (int i = 0; i < cardNames.size(); i++) {
            boolean isActive = cardNames.get(i).equals(cardName);
            JButton btn = navButtons.get(i);
            btn.setBackground(isActive ? UIHelper.PRIMARY_COLOR : UIHelper.PRIMARY_DARK);
            btn.setBorder(isActive ?
                    BorderFactory.createMatteBorder(0, 5, 0, 0, UIHelper.ACCENT_COLOR) :
                    BorderFactory.createEmptyBorder(10, 16, 10, 16));
        }
    }

    /**
     * Programmatic navigation when customer clicks "Book Now" on a card.
     *
     * @param pkg package to pre-fill
     */
    public void navigateToBooking(TravelPackage pkg) {
        bookPackagePanel.preselectPackage(pkg);
        setActiveCard(CARD_BOOK_PKG);
    }

    private void onProfileUpdated() {
        if (currentCustomer != null) {
            welcomeLabel.setText("Welcome, " + currentCustomer.getName());
            setTitle("Travel & Tourism Management System - Welcome " + currentCustomer.getName());
            personalDetailsPanel.refreshData(currentCustomer);
        }
    }

    private void handleLogout() {
        boolean confirm = UIHelper.showConfirm(this, "Are you sure you want to log out of your session?");
        if (confirm) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
