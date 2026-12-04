package application;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

// -------------------------------------------------------------------------
/**
 * Shared cream-and-brown look for the JavaHouse windows. Holds the color
 * palette, fonts, and small factory methods so both windows look consistent.
 *
 * @author lquezadr
 * @version Nov 13, 2026
 */
public final class CoffeeTheme
{
    // ~ Palette ...............................................................

    /** Page background. */
    public static final Color CREAM = new Color(0xF5EBDD);
    /** Lighter surface used inside lists and text areas. */
    public static final Color CREAM_LIGHT = new Color(0xFFFBF4);
    /** Soft tan used for bars and secondary buttons. */
    public static final Color LATTE = new Color(0xE6D5BE);
    /** Border / divider tan. */
    public static final Color TAN = new Color(0xCBB08F);
    /** Primary brown. */
    public static final Color MOCHA = new Color(0x8B5E3C);
    /** Dark brown used for headers and strong buttons. */
    public static final Color ESPRESSO = new Color(0x4A3228);
    /** Muted color for disabled controls. */
    public static final Color DISABLED = new Color(0xD8CBBA);

    // ~ Fonts .................................................................

    /** Font used for the header title. */
    public static final Font TITLE_FONT = new Font("Serif", Font.BOLD, 26);
    /** Font used for section titles. */
    public static final Font SECTION_FONT =
        new Font("SansSerif", Font.BOLD, 13);
    /** Font used for regular text. */
    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 14);
    /** Font used for buttons and totals. */
    public static final Font BOLD_FONT = new Font("SansSerif", Font.BOLD, 14);

    /** Button color styles. */
    public enum Style
    {
        /** Mocha brown with cream text. */
        PRIMARY,
        /** Light latte with brown text. */
        SECONDARY,
        /** Dark espresso with cream text. */
        STRONG
    }

    private CoffeeTheme()
    {
        // utility class
    }

    // ~ Public Methods ........................................................


    // ----------------------------------------------------------
    /**
     * Sets Swing defaults so dialogs and combo boxes match the theme.
     */
    public static void install()
    {
        UIManager.put("Panel.background", CREAM);
        UIManager.put("OptionPane.background", CREAM);
        UIManager.put("OptionPane.messageForeground", ESPRESSO);
        UIManager.put("OptionPane.messageFont", BODY_FONT);
        UIManager.put("Label.foreground", ESPRESSO);
        UIManager.put("Label.font", BODY_FONT);
        UIManager.put("Button.disabledText", new Color(0x9C8A78));
        UIManager.put("List.selectionBackground", MOCHA);
        UIManager.put("List.selectionForeground", CREAM_LIGHT);
        UIManager.put("TextField.selectionBackground", MOCHA);
        UIManager.put("TextField.selectionForeground", CREAM_LIGHT);
    }


    // ----------------------------------------------------------
    /**
     * Builds the dark brown banner shown at the top of each window.
     *
     * @param title
     *            the large title text
     * @param subtitle
     *            the smaller line under the title
     * @return the header panel
     */
    public static JPanel header(String title, String subtitle)
    {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 2));
        panel.setBackground(ESPRESSO);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(CREAM);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(new Font("SansSerif", Font.ITALIC, 13));
        subLabel.setForeground(TAN);

        panel.add(titleLabel);
        panel.add(subLabel);
        return panel;
    }


    // ----------------------------------------------------------
    /**
     * Creates a rounded, themed button.
     *
     * @param text
     *            the button label
     * @param style
     *            the color style
     * @return the new button
     */
    public static JButton button(String text, Style style)
    {
        return new CoffeeButton(text, style);
    }


    // ----------------------------------------------------------
    /**
     * Creates a rounded titled border for a section.
     *
     * @param title
     *            the section title
     * @return the border
     */
    public static Border section(String title)
    {
        TitledBorder titled = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(TAN, 1, true),
            " " + title + " ",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            SECTION_FONT,
            MOCHA);
        return BorderFactory.createCompoundBorder(
            titled,
            BorderFactory.createEmptyBorder(4, 6, 6, 6));
    }


    // ----------------------------------------------------------
    /**
     * Styles a list with cream rows, padding, and a brown selection.
     *
     * @param list
     *            the list to style
     */
    public static void styleList(JList<String> list)
    {
        list.setBackground(CREAM_LIGHT);
        list.setForeground(ESPRESSO);
        list.setFont(BODY_FONT);
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                JList<?> l,
                Object value,
                int index,
                boolean selected,
                boolean focused)
            {
                // Only show the first line so multi-line summaries stay tidy.
                String text = value == null ? "" : value.toString();
                int newline = text.indexOf('\n');
                if (newline >= 0)
                {
                    text = text.substring(0, newline);
                }
                JLabel label = (JLabel)super.getListCellRendererComponent(
                    l,
                    text,
                    index,
                    selected,
                    false);
                label.setBorder(
                    BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, LATTE),
                        BorderFactory.createEmptyBorder(7, 10, 7, 10)));
                label.setFont(BODY_FONT);
                if (selected)
                {
                    label.setBackground(MOCHA);
                    label.setForeground(CREAM_LIGHT);
                }
                else
                {
                    label.setBackground(CREAM_LIGHT);
                    label.setForeground(ESPRESSO);
                }
                return label;
            }
        });
    }


    // ----------------------------------------------------------
    /**
     * Styles a read-only text area.
     *
     * @param area
     *            the text area to style
     */
    public static void styleTextArea(JTextArea area)
    {
        area.setBackground(CREAM_LIGHT);
        area.setForeground(ESPRESSO);
        area.setFont(BODY_FONT);
        area.setMargin(new Insets(8, 10, 8, 10));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
    }


    // ----------------------------------------------------------
    /**
     * Styles a scroll pane with a thin tan outline and cream viewport.
     *
     * @param pane
     *            the scroll pane to style
     */
    public static void styleScroll(JScrollPane pane)
    {
        pane.setBorder(BorderFactory.createLineBorder(TAN));
        pane.getViewport().setBackground(CREAM_LIGHT);
    }


    // ----------------------------------------------------------
    /**
     * Styles a text field.
     *
     * @param field
     *            the field to style
     */
    public static void styleField(JTextField field)
    {
        field.setBackground(CREAM_LIGHT);
        field.setForeground(ESPRESSO);
        field.setCaretColor(MOCHA);
        field.setFont(BODY_FONT);
        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TAN, 1, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    }


    // ----------------------------------------------------------
    /**
     * Styles a combo box.
     *
     * @param box
     *            the combo box to style
     */
    public static void styleCombo(JComboBox<String> box)
    {
        box.setBackground(CREAM_LIGHT);
        box.setForeground(ESPRESSO);
        box.setFont(BODY_FONT);
    }

    // ~ Inner Classes .........................................................

    /**
     * A rounded button that paints its own background so the colors show on
     * every platform look-and-feel.
     */
    private static class CoffeeButton
        extends JButton
    {
        private final Color base;

        CoffeeButton(String text, Style style)
        {
            super(text);
            switch (style)
            {
                case SECONDARY:
                    base = LATTE;
                    setForeground(ESPRESSO);
                    break;
                case STRONG:
                    base = ESPRESSO;
                    setForeground(CREAM_LIGHT);
                    break;
                default:
                    base = MOCHA;
                    setForeground(CREAM_LIGHT);
                    break;
            }
            setFont(BOLD_FONT);
            setContentAreaFilled(false);
            setOpaque(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        }


        @Override
        protected void paintComponent(Graphics g)
        {
            Graphics2D g2 = (Graphics2D)g.create();
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = base;
            if (!isEnabled())
            {
                fill = DISABLED;
            }
            else if (getModel().isPressed())
            {
                fill = base.darker();
            }
            else if (getModel().isRollover())
            {
                fill = blend(base, Color.WHITE, 0.15f);
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            g2.dispose();

            super.paintComponent(g);
        }


        private static Color blend(Color a, Color b, float amount)
        {
            int r = (int)(a.getRed() + (b.getRed() - a.getRed()) * amount);
            int gr =
                (int)(a.getGreen() + (b.getGreen() - a.getGreen()) * amount);
            int bl = (int)(a.getBlue() + (b.getBlue() - a.getBlue()) * amount);
            return new Color(r, gr, bl);
        }
    }
}
