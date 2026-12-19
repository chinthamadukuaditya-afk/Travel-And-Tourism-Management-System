package com.travel.tourism.util;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * UIHelper - Centralized UI styling and component factory utility.
 *
 * <p><b>OOP Concept Demonstrated: Encapsulation & Utility Class Pattern</b></p>
 * <p>This class centralizes all UI styling for the Travel & Tourism Management System,
 * ensuring visual consistency across every screen. It encapsulates the design system
 * (colors, fonts, spacing, component styles) behind a clean, static API, so individual
 * UI classes never need to specify raw colors or fonts directly.</p>
 *
 * <p>By following the Factory Method pattern for component creation, this class
 * guarantees that every button, text field, label, and panel in the application
 * adheres to the same design language. Changes to the visual theme only need to
 * be made in this single class.</p>
 *
 * <p>Design system:</p>
 * <ul>
 *   <li><b>Primary</b>: Deep blue (#1A237E) - used for headers, sidebar, primary buttons</li>
 *   <li><b>Accent</b>: Teal (#00897B) - used for CTAs, active states, highlights</li>
 *   <li><b>Background</b>: Light gray (#F5F5F5) - main content area background</li>
 *   <li><b>Cards</b>: White (#FFFFFF) - elevated content containers</li>
 *   <li><b>Typography</b>: Segoe UI (fallback: SansSerif) at various weights/sizes</li>
 * </ul>
 *
 * @author Travel & Tourism Management System
 * @version 1.0
 */
public final class UIHelper {

    // ======================== COLOR PALETTE ========================

    /** Primary deep blue color (#1A237E) - used for headers, primary buttons, sidebar */
    public static final Color PRIMARY_COLOR = new Color(26, 35, 126);

    /** Darker primary blue (#283593) - used for sidebar background, hover states */
    public static final Color PRIMARY_DARK = new Color(40, 53, 147);

    /** Teal accent color (#00897B) - used for CTAs, active indicators, highlights */
    public static final Color ACCENT_COLOR = new Color(0, 137, 123);

    /** Lighter teal (#00AC9B) - used for hover state on accent buttons */
    public static final Color ACCENT_LIGHT = new Color(0, 172, 155);

    /** Light gray background (#F5F5F5) - main content area background */
    public static final Color BG_COLOR = new Color(245, 245, 245);

    /** White card background - used for elevated content panels */
    public static final Color CARD_COLOR = Color.WHITE;

    /** Primary text color - near black (#212121) for maximum readability */
    public static final Color TEXT_PRIMARY = new Color(33, 33, 33);

    /** Secondary text color - medium gray (#757575) for supporting text */
    public static final Color TEXT_SECONDARY = new Color(117, 117, 117);

    /** Border color - light gray (#E0E0E0) for subtle borders and dividers */
    public static final Color BORDER_COLOR = new Color(224, 224, 224);

    /** Success color - green (#2E7D32) for success messages and indicators */
    public static final Color SUCCESS_COLOR = new Color(46, 125, 50);

    /** Error color - red (#C62828) for error messages and danger buttons */
    public static final Color ERROR_COLOR = new Color(198, 40, 40);

    /** Warning color - orange (#F57C00) for warning messages and indicators */
    public static final Color WARNING_COLOR = new Color(245, 124, 0);

    // Aliases for compatibility
    public static final Color BACKGROUND_COLOR = BG_COLOR;
    public static final Color DANGER_COLOR = ERROR_COLOR;
    public static final Color PRIMARY_TEXT = TEXT_PRIMARY;
    public static final Color SECONDARY_TEXT = TEXT_SECONDARY;
    public static final Color CARD_BG = CARD_COLOR;

    // ======================== LAYOUT CONSTANTS ========================

    /** Width of the sidebar navigation panel in pixels */
    public static final int SIDEBAR_WIDTH = 240;

    // ======================== TYPOGRAPHY ========================

    /**
     * The primary font family used throughout the application.
     * <p>Attempts to use "Segoe UI" (native on Windows), falling back to
     * the generic "SansSerif" logical font if unavailable.</p>
     */
    public static final String FONT_FAMILY;

    /** Title font - Bold, 24pt - used for page titles and major headings */
    public static final Font FONT_TITLE;

    /** Subtitle font - Bold, 18pt - used for section headings and card titles */
    public static final Font FONT_SUBTITLE;

    /** Body font - Plain, 14pt - used for regular body text and form labels */
    public static final Font FONT_BODY;

    /** Small font - Plain, 12pt - used for captions, timestamps, and metadata */
    public static final Font FONT_SMALL;

    /** Button font - Bold, 14pt - used for button labels */
    public static final Font FONT_BUTTON;

    // Static initializer to detect font availability and create Font objects
    static {
        // Check if "Segoe UI" is available on this system
        String[] availableFonts = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        boolean segoeAvailable = false;
        for (String fontName : availableFonts) {
            if ("Segoe UI".equalsIgnoreCase(fontName)) {
                segoeAvailable = true;
                break;
            }
        }

        FONT_FAMILY = segoeAvailable ? "Segoe UI" : "SansSerif";

        FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 24);
        FONT_SUBTITLE = new Font(FONT_FAMILY, Font.BOLD, 18);
        FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 14);
        FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
        FONT_BUTTON = new Font(FONT_FAMILY, Font.BOLD, 14);
        LABEL_FONT = new Font(FONT_FAMILY, Font.BOLD, 13);

        TITLE_FONT = FONT_TITLE;
        SUBTITLE_FONT = FONT_SUBTITLE;
        BODY_FONT = FONT_BODY;
        SMALL_FONT = FONT_SMALL;
        BUTTON_FONT = FONT_BUTTON;
    }

    public static final Font LABEL_FONT;
    public static final Font TITLE_FONT;
    public static final Font SUBTITLE_FONT;
    public static final Font BODY_FONT;
    public static final Font SMALL_FONT;
    public static final Font BUTTON_FONT;

    public static Image getAppIcon() {
        BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(PRIMARY_COLOR);
        g2.fillRoundRect(0, 0, 32, 32, 8, 8);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(FONT_FAMILY, Font.BOLD, 18));
        g2.drawString("T", 10, 23);
        g2.dispose();
        return img;
    }

    public static javax.swing.border.Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        );
    }

    /**
     * A palette of pleasant colors used by {@link #createImagePlaceholder} to generate
     * deterministic but varied placeholder backgrounds based on text content.
     */
    private static final Color[] PLACEHOLDER_COLORS = {
            new Color(41, 128, 185),   // Blue
            new Color(39, 174, 96),    // Green
            new Color(142, 68, 173),   // Purple
            new Color(231, 76, 60),    // Red
            new Color(243, 156, 18),   // Orange
            new Color(22, 160, 133),   // Teal
            new Color(52, 73, 94),     // Dark Gray Blue
            new Color(192, 57, 43),    // Dark Red
            new Color(44, 62, 80),     // Navy
            new Color(211, 84, 0)      // Burnt Orange
    };

    /**
     * Private constructor to prevent instantiation of this utility class.
     *
     * @throws UnsupportedOperationException always, if called via reflection
     */
    private UIHelper() {
        throw new UnsupportedOperationException(
                "UIHelper is a utility class and cannot be instantiated.");
    }

    // ======================== BUTTON FACTORY METHODS ========================

    /**
     * Creates a styled button with rounded corners, custom colors, and hover effects.
     * <p>The button features:</p>
     * <ul>
     *   <li>Rounded corners (8px radius) via custom painting</li>
     *   <li>Smooth hover effect (lighter shade on mouse enter)</li>
     *   <li>White text on colored background</li>
     *   <li>Hand cursor to indicate clickability</li>
     *   <li>Consistent padding and font</li>
     * </ul>
     *
     * @param text    the button label text
     * @param bgColor the background color of the button
     * @return a styled {@link JButton} with rounded corners and hover effects
     */
    public static JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            private boolean hovering = false;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                // Determine the fill color based on hover state
                Color fillColor = hovering ? bgColor.brighter() : bgColor;
                if (!isEnabled()) {
                    fillColor = new Color(189, 189, 189); // Gray when disabled
                }

                // Draw the rounded rectangle background
                g2.setColor(fillColor);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));

                // Draw the text centered
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), textX, textY);

                g2.dispose();
            }

            {
                // Add mouse listener for hover effect tracking
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovering = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovering = false;
                        repaint();
                    }
                });
            }
        };

        button.setFont(FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(
                button.getPreferredSize().width + 40, 40));
        button.setMargin(new Insets(8, 20, 8, 20));

        return button;
    }

    /**
     * Creates a primary-colored styled button (deep blue background).
     *
     * @param text the button label text
     * @return a styled {@link JButton} with the primary color theme
     */
    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, PRIMARY_COLOR);
    }

    /**
     * Creates an accent-colored styled button (teal background).
     *
     * @param text the button label text
     * @return a styled {@link JButton} with the accent color theme
     */
    public static JButton createAccentButton(String text) {
        return createStyledButton(text, ACCENT_COLOR);
    }

    /**
     * Creates a danger-colored styled button (red background).
     * <p>Used for destructive actions like delete, cancel booking, etc.</p>
     *
     * @param text the button label text
     * @return a styled {@link JButton} with the error/danger color theme
     */
    public static JButton createDangerButton(String text) {
        return createStyledButton(text, ERROR_COLOR);
    }

    /**
     * Creates an outline-style button with white background and colored border/text.
     * <p>Used for secondary actions where a filled button would be too visually heavy.
     * Features a subtle hover effect that fills the background with the primary color.</p>
     *
     * @param text the button label text
     * @return a styled outline {@link JButton}
     */
    public static JButton createOutlineButton(String text) {
        JButton button = new JButton(text) {
            private boolean hovering = false;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                if (hovering) {
                    // Fill with primary color on hover
                    g2.setColor(PRIMARY_COLOR);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                    g2.setColor(Color.WHITE);
                } else {
                    // White background with colored border
                    g2.setColor(Color.WHITE);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                    g2.setColor(PRIMARY_COLOR);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.draw(new RoundRectangle2D.Float(1, 1,
                            getWidth() - 2, getHeight() - 2, 8, 8));
                    g2.setColor(PRIMARY_COLOR);
                }

                // Draw text centered
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), textX, textY);

                g2.dispose();
            }

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovering = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovering = false;
                        repaint();
                    }
                });
            }
        };

        button.setFont(FONT_BUTTON);
        button.setForeground(PRIMARY_COLOR);
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(
                button.getPreferredSize().width + 40, 40));
        button.setMargin(new Insets(8, 20, 8, 20));

        return button;
    }

    // ======================== TEXT FIELD FACTORY METHODS ========================

    /**
     * Creates a styled text field with placeholder text, rounded border, and focus effects.
     * <p>Features:</p>
     * <ul>
     *   <li>Gray placeholder text that disappears on focus and reappears when empty</li>
     *   <li>Rounded border that highlights (teal) on focus</li>
     *   <li>Consistent font and padding</li>
     * </ul>
     *
     * @param placeholder the placeholder text to display when the field is empty and unfocused
     * @return a styled {@link JTextField} with placeholder behavior
     */
    public static JTextField createStyledTextField(String placeholder) {
        JTextField textField = new JTextField();
        textField.setFont(FONT_BODY);
        textField.setForeground(TEXT_SECONDARY);
        textField.setText(placeholder);
        textField.setMargin(new Insets(8, 12, 8, 12));
        textField.setBorder(new CompoundBorder(
                createRoundedBorder(6, BORDER_COLOR),
                new EmptyBorder(4, 8, 4, 8)
        ));
        textField.setPreferredSize(new Dimension(200, 40));

        // Placeholder behavior via FocusListener
        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (textField.getText().equals(placeholder)) {
                    textField.setText("");
                    textField.setForeground(TEXT_PRIMARY);
                }
                // Highlight border on focus
                textField.setBorder(new CompoundBorder(
                        createRoundedBorder(6, ACCENT_COLOR),
                        new EmptyBorder(4, 8, 4, 8)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (textField.getText().isEmpty()) {
                    textField.setText(placeholder);
                    textField.setForeground(TEXT_SECONDARY);
                }
                // Restore default border
                textField.setBorder(new CompoundBorder(
                        createRoundedBorder(6, BORDER_COLOR),
                        new EmptyBorder(4, 8, 4, 8)
                ));
            }
        });

        return textField;
    }

    /**
     * Creates a styled password field with placeholder text and rounded border.
     * <p>Works the same as {@link #createStyledTextField(String)} but uses a JPasswordField
     * to mask the input. The echo character is temporarily disabled while showing
     * the placeholder text.</p>
     *
     * @param placeholder the placeholder text to display when the field is empty and unfocused
     * @return a styled {@link JPasswordField} with placeholder behavior
     */
    public static JPasswordField createStyledPasswordField(String placeholder) {
        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(FONT_BODY);
        passwordField.setForeground(TEXT_SECONDARY);
        passwordField.setEchoChar((char) 0); // Show placeholder as plain text initially
        passwordField.setText(placeholder);
        passwordField.setMargin(new Insets(8, 12, 8, 12));
        passwordField.setBorder(new CompoundBorder(
                createRoundedBorder(6, BORDER_COLOR),
                new EmptyBorder(4, 8, 4, 8)
        ));
        passwordField.setPreferredSize(new Dimension(200, 40));

        passwordField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                String currentText = new String(passwordField.getPassword());
                if (currentText.equals(placeholder)) {
                    passwordField.setText("");
                    passwordField.setForeground(TEXT_PRIMARY);
                    passwordField.setEchoChar('\u2022'); // Bullet character for masking
                }
                passwordField.setBorder(new CompoundBorder(
                        createRoundedBorder(6, ACCENT_COLOR),
                        new EmptyBorder(4, 8, 4, 8)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                String currentText = new String(passwordField.getPassword());
                if (currentText.isEmpty()) {
                    passwordField.setText(placeholder);
                    passwordField.setForeground(TEXT_SECONDARY);
                    passwordField.setEchoChar((char) 0); // Show placeholder as plain text
                }
                passwordField.setBorder(new CompoundBorder(
                        createRoundedBorder(6, BORDER_COLOR),
                        new EmptyBorder(4, 8, 4, 8)
                ));
            }
        });

        return passwordField;
    }

    /**
     * Creates a styled combo box with custom appearance.
     * <p>Features a clean white background, rounded border, consistent font,
     * and custom renderer for items.</p>
     *
     * @param items the array of items to populate the combo box with
     * @return a styled {@link JComboBox} matching the application theme
     */
    public static JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setFont(FONT_BODY);
        comboBox.setBackground(Color.WHITE);
        comboBox.setForeground(TEXT_PRIMARY);
        comboBox.setBorder(new CompoundBorder(
                createRoundedBorder(6, BORDER_COLOR),
                new EmptyBorder(4, 8, 4, 8)
        ));
        comboBox.setPreferredSize(new Dimension(200, 40));
        comboBox.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Custom renderer for consistent styling of dropdown items
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setFont(FONT_BODY);
                setBorder(new EmptyBorder(6, 10, 6, 10));
                if (isSelected) {
                    setBackground(ACCENT_COLOR);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(Color.WHITE);
                    setForeground(TEXT_PRIMARY);
                }
                return this;
            }
        });

        return comboBox;
    }

    // ======================== LABEL FACTORY METHODS ========================

    /**
     * Creates a styled label with the specified text and font.
     *
     * @param text the label text
     * @param font the font to apply to the label
     * @return a styled {@link JLabel} with the primary text color
     */
    public static JLabel createStyledLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    /**
     * Creates a large, bold title label.
     * <p>Used for page titles and major section headings.</p>
     *
     * @param text the title text
     * @return a styled title {@link JLabel} using FONT_TITLE
     */
    public static JLabel createTitleLabel(String text) {
        return createStyledLabel(text, FONT_TITLE);
    }

    // ======================== PANEL FACTORY METHODS ========================

    /**
     * Creates a header panel with a title and optional subtitle.
     * <p>Used at the top of content pages to display the page title and a brief description.
     * The panel has a white background with bottom padding.</p>
     *
     * @param title    the main title text
     * @param subtitle the subtitle/description text (can be null or empty to omit)
     * @return a styled header {@link JPanel} containing the title and optional subtitle
     */
    public static JPanel createHeaderPanel(String title, String subtitle) {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(CARD_COLOR);
        headerPanel.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(20, 25, 20, 25)
        ));

        // Title label
        JLabel titleLabel = createTitleLabel(title);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.add(titleLabel);

        // Optional subtitle
        if (subtitle != null && !subtitle.isEmpty()) {
            headerPanel.add(Box.createVerticalStrut(5));
            JLabel subtitleLabel = createStyledLabel(subtitle, FONT_BODY);
            subtitleLabel.setForeground(TEXT_SECONDARY);
            subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            headerPanel.add(subtitleLabel);
        }

        return headerPanel;
    }

    /**
     * Creates a card panel with white background, rounded border, and subtle shadow.
     * <p>Cards are the primary content container in the application, used to group
     * related information visually. They feature a white background with a light
     * border and internal padding.</p>
     *
     * @return a styled card {@link JPanel} with rounded corners and padding
     */
    public static JPanel createCardPanel() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw a subtle shadow effect
                g2.setColor(new Color(0, 0, 0, 15));
                g2.fill(new RoundRectangle2D.Float(2, 2,
                        getWidth() - 2, getHeight() - 2, 12, 12));

                // Draw the white card background
                g2.setColor(CARD_COLOR);
                g2.fill(new RoundRectangle2D.Float(0, 0,
                        getWidth() - 3, getHeight() - 3, 12, 12));

                // Draw the border
                g2.setColor(BORDER_COLOR);
                g2.setStroke(new BasicStroke(1.0f));
                g2.draw(new RoundRectangle2D.Float(0, 0,
                        getWidth() - 3, getHeight() - 3, 12, 12));

                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBackground(CARD_COLOR);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        return card;
    }

    /**
     * Creates a sidebar navigation button.
     * <p>Sidebar buttons span the full width, have left-aligned text, and feature
     * an active state with a teal left border indicator and lighter background.
     * Inactive buttons have a transparent background with a hover effect.</p>
     *
     * @param text     the button label text (typically the page/section name)
     * @param isActive whether this button represents the currently active section
     * @return a styled sidebar {@link JButton}
     */
    public static JButton createSidebarButton(String text, boolean isActive) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw background
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Draw active indicator (teal left border)
                if (isActive) {
                    g2.setColor(ACCENT_COLOR);
                    g2.fillRect(0, 0, 4, getHeight());
                }

                // Draw text left-aligned with padding
                g2.setColor(getForeground());
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int textX = 25; // Left padding
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), textX, textY);

                g2.dispose();
            }
        };

        button.setFont(FONT_BODY);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(SIDEBAR_WIDTH, 48));
        button.setPreferredSize(new Dimension(SIDEBAR_WIDTH, 48));
        button.setMinimumSize(new Dimension(SIDEBAR_WIDTH, 48));

        if (isActive) {
            button.setBackground(new Color(255, 255, 255, 25));  // Slight highlight
            button.setForeground(Color.WHITE);
            button.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
        } else {
            button.setBackground(new Color(0, 0, 0, 0));  // Transparent
            button.setForeground(new Color(200, 200, 220));

            // Hover effect for inactive buttons
            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    button.setBackground(new Color(255, 255, 255, 15));
                    button.setForeground(Color.WHITE);
                    button.repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    button.setBackground(new Color(0, 0, 0, 0));
                    button.setForeground(new Color(200, 200, 220));
                    button.repaint();
                }
            });
        }

        return button;
    }

    // ======================== TABLE STYLING ========================

    /**
     * Applies consistent styling to a JTable and its header.
     * <p>Styling includes:</p>
     * <ul>
     *   <li>Primary-colored header with white text</li>
     *   <li>Alternating row colors (white and light gray) for readability</li>
     *   <li>Row height of 40px for comfortable spacing</li>
     *   <li>Teal selection background color</li>
     *   <li>Consistent font throughout</li>
     *   <li>Light grid lines</li>
     * </ul>
     *
     * @param table the {@link JTable} to style
     */
    public static void styleTable(JTable table) {
        // Style the table header
        JTableHeader header = table.getTableHeader();
        header.setBackground(PRIMARY_COLOR);
        header.setForeground(Color.WHITE);
        header.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 44));
        header.setReorderingAllowed(false);

        // Custom header renderer for consistent look
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBackground(PRIMARY_COLOR);
                setForeground(Color.WHITE);
                setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 0, 1, PRIMARY_DARK),
                        new EmptyBorder(0, 8, 0, 8)
                ));
                return this;
            }
        });

        // Style the table body
        table.setFont(FONT_BODY);
        table.setRowHeight(40);
        table.setGridColor(BORDER_COLOR);
        table.setShowGrid(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(0, 137, 123, 40)); // Semi-transparent teal
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        // Alternating row colors via custom renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setFont(FONT_BODY);
                setBorder(new EmptyBorder(0, 10, 0, 10));

                if (isSelected) {
                    setBackground(new Color(0, 137, 123, 40));
                    setForeground(TEXT_PRIMARY);
                } else {
                    // Alternating row colors
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 249, 250));
                    setForeground(TEXT_PRIMARY);
                }
                return this;
            }
        });
    }

    // ======================== SPINNER FACTORY ========================

    /**
     * Creates a styled JSpinner with consistent font and appearance.
     *
     * @param model the spinner model (e.g., SpinnerNumberModel, SpinnerDateModel)
     * @return a styled {@link JSpinner} matching the application theme
     */
    public static JSpinner createStyledSpinner(SpinnerModel model) {
        JSpinner spinner = new JSpinner(model);
        spinner.setFont(FONT_BODY);
        spinner.setPreferredSize(new Dimension(120, 40));

        // Style the text field portion of the spinner
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setFont(FONT_BODY);
            tf.setForeground(TEXT_PRIMARY);
            tf.setHorizontalAlignment(JTextField.CENTER);
        }

        spinner.setBorder(new CompoundBorder(
                createRoundedBorder(6, BORDER_COLOR),
                new EmptyBorder(2, 4, 2, 4)
        ));

        return spinner;
    }

    // ======================== DIALOG METHODS ========================

    /**
     * Displays an error dialog with a styled error message.
     * <p>Uses a red error icon and the application's standard font.</p>
     *
     * @param parent  the parent component for centering the dialog
     * @param message the error message to display
     */
    public static void showError(Component parent, String message) {
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BUTTON);
        JOptionPane.showMessageDialog(parent, message, "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Displays a success dialog with a styled success message.
     * <p>Uses an information icon and the application's standard font.</p>
     *
     * @param parent  the parent component for centering the dialog
     * @param message the success message to display
     */
    public static void showSuccess(Component parent, String message) {
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BUTTON);
        JOptionPane.showMessageDialog(parent, message, "Success",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Displays a confirmation dialog and returns the user's response.
     * <p>Presents a Yes/No dialog with the application's standard styling.</p>
     *
     * @param parent  the parent component for centering the dialog
     * @param message the confirmation question to display
     * @return {@code true} if the user clicked "Yes", {@code false} otherwise
     */
    public static boolean showConfirm(Component parent, String message) {
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BUTTON);
        int result = JOptionPane.showConfirmDialog(parent, message, "Confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }

    /**
     * Displays an informational dialog with a custom title.
     *
     * @param parent  the parent component for centering the dialog
     * @param title   the dialog title
     * @param message the informational message to display
     */
    public static void showInfo(Component parent, String title, String message) {
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BUTTON);
        JOptionPane.showMessageDialog(parent, message, title,
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ======================== IMAGE & PLACEHOLDER METHODS ========================

    /**
     * Creates a colored placeholder panel with centered text, suitable for displaying
     * where a destination image would normally appear.
     * <p>The background color is deterministically chosen based on the hash of the text,
     * ensuring the same destination always gets the same color while different destinations
     * get different colors from a curated palette.</p>
     *
     * @param text   the text to display (typically a destination or country name)
     * @param width  the preferred width of the placeholder panel
     * @param height the preferred height of the placeholder panel
     * @return a {@link JPanel} with a colored background and centered white text
     */
    public static JPanel createImagePlaceholder(String text, int width, int height) {
        // Use hash of text to deterministically pick a color from the palette
        int colorIndex = Math.abs(text.hashCode()) % PLACEHOLDER_COLORS.length;
        Color bgColor = PLACEHOLDER_COLORS[colorIndex];

        JPanel placeholder = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                // Draw gradient background for visual interest
                GradientPaint gradient = new GradientPaint(
                        0, 0, bgColor,
                        getWidth(), getHeight(), bgColor.darker()
                );
                g2.setPaint(gradient);
                g2.fill(new RoundRectangle2D.Float(0, 0,
                        getWidth(), getHeight(), 10, 10));

                // Draw centered text
                g2.setColor(Color.WHITE);
                g2.setFont(new Font(FONT_FAMILY, Font.BOLD, 16));
                FontMetrics fm = g2.getFontMetrics();

                // Truncate text if too long for the panel
                String displayText = text;
                if (fm.stringWidth(displayText) > getWidth() - 20) {
                    while (fm.stringWidth(displayText + "...") > getWidth() - 20
                            && displayText.length() > 1) {
                        displayText = displayText.substring(0, displayText.length() - 1);
                    }
                    displayText += "...";
                }

                int textX = (getWidth() - fm.stringWidth(displayText)) / 2;
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(displayText, textX, textY);

                g2.dispose();
            }
        };

        placeholder.setPreferredSize(new Dimension(width, height));
        placeholder.setMinimumSize(new Dimension(width, height));
        placeholder.setOpaque(false);
        return placeholder;
    }

    /**
     * Loads an image from the /images/ resource directory and scales it to the specified dimensions.
     * <p>The image is loaded from the classpath resource path "/images/{fileName}".
     * If the file is not found or an error occurs during loading, {@code null} is returned.</p>
     *
     * @param fileName the image file name (e.g., "paris.jpg", "logo.png")
     * @param width    the desired width to scale the image to
     * @param height   the desired height to scale the image to
     * @return an {@link ImageIcon} containing the scaled image, or {@code null} if not found
     */
    public static ImageIcon loadImage(String fileName, int width, int height) {
        try {
            InputStream stream = UIHelper.class.getResourceAsStream("/images/" + fileName);
            if (stream == null) {
                // Image not found in resources
                return null;
            }

            BufferedImage originalImage = ImageIO.read(stream);
            stream.close();

            if (originalImage == null) {
                return null;
            }

            // Scale the image smoothly to the desired dimensions
            Image scaledImage = originalImage.getScaledInstance(
                    width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaledImage);
        } catch (IOException e) {
            // Silently return null - callers should handle missing images gracefully
            return null;
        }
    }

    // ======================== BORDER & PADDING UTILITIES ========================

    /**
     * Creates a custom rounded border with the specified radius and color.
     * <p>Uses a custom {@link AbstractBorder} implementation to draw smooth,
     * anti-aliased rounded corners.</p>
     *
     * @param radius the corner radius in pixels
     * @param color  the border color
     * @return an {@link AbstractBorder} with rounded corners
     */
    public static AbstractBorder createRoundedBorder(int radius, Color color) {
        return new AbstractBorder() {
            @Override
            public void paintBorder(Component c, Graphics g, int x, int y,
                                    int width, int height) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.0f));
                g2.draw(new RoundRectangle2D.Float(
                        x, y, width - 1, height - 1, radius, radius));
                g2.dispose();
            }

            @Override
            public Insets getBorderInsets(Component c) {
                return new Insets(radius / 2, radius / 2, radius / 2, radius / 2);
            }

            @Override
            public Insets getBorderInsets(Component c, Insets insets) {
                insets.left = insets.right = radius / 2;
                insets.top = insets.bottom = radius / 2;
                return insets;
            }

            @Override
            public boolean isBorderOpaque() {
                return false;
            }
        };
    }

    /**
     * Adds empty border padding to a component.
     * <p>This is a convenience method that wraps
     * {@link BorderFactory#createEmptyBorder(int, int, int, int)}.</p>
     *
     * @param comp   the component to add padding to
     * @param top    top padding in pixels
     * @param left   left padding in pixels
     * @param bottom bottom padding in pixels
     * @param right  right padding in pixels
     */
    public static void addPadding(JComponent comp, int top, int left, int bottom, int right) {
        comp.setBorder(new EmptyBorder(top, left, bottom, right));
    }
}
