package application;

import java.awt.*;
import javax.swing.*;
import java.util.ArrayList;

// -------------------------------------------------------------------------
/**
 * @author lquezadr
 * @version Nov 6, 2026
 */
public class CustomerWindow
    extends JFrame
{
    static
    {
        CoffeeTheme.install();
    }

    JavaHouse controller;

    final ArrayList<CustomizedItem> cartItems = new ArrayList<>();
    final DefaultListModel<String> menuModel = new DefaultListModel<>();
    final DefaultListModel<String> cartModel = new DefaultListModel<>();
    final DefaultListModel<String> pickupModel = new DefaultListModel<>();

    JList<String> menuDisplay;
    JList<String> cartDisplay;
    JList<String> pickupDisplay;
    JLabel totalLabel;
    JTextField nameField;
    JButton addButton;
    JButton removeButton;
    JButton submitButton;
    JButton pickupButton;

    public CustomerWindow(String[] menuLabels)
    {
        super("JavaHouse(Customer)");
        for (String label : menuLabels)
        {
            menuModel.addElement(label);
        }
        initComponents();
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        pack();
        setVisible(true);
    }


    public void setController(JavaHouse controller)
    {
        this.controller = controller;
    }


    private void initComponents()
    {
        getContentPane().setBackground(CoffeeTheme.CREAM);
        setLayout(new BorderLayout());

        add(
            CoffeeTheme.header("JavaHouse", "Fresh coffee, made to order"),
            BorderLayout.NORTH);

        // Menu (left)
        menuDisplay = new JList<>(menuModel);
        CoffeeTheme.styleList(menuDisplay);
        addButton =
            CoffeeTheme.button("Add to Order", CoffeeTheme.Style.PRIMARY);
        addButton.addActionListener(
            e -> controller.handleAddItem(menuDisplay.getSelectedIndex()));
        JScrollPane menuScroll = new JScrollPane(menuDisplay);
        CoffeeTheme.styleScroll(menuScroll);
        menuScroll.setPreferredSize(new Dimension(250, 260));
        JPanel menuPanel = new JPanel(new BorderLayout(0, 8));
        menuPanel.setBackground(CoffeeTheme.CREAM);
        menuPanel.setBorder(CoffeeTheme.section("Menu"));
        menuPanel.add(menuScroll, BorderLayout.CENTER);
        menuPanel.add(addButton, BorderLayout.SOUTH);

        // Cart and pickup (center)
        cartDisplay = new JList<>(cartModel);
        pickupDisplay = new JList<>(pickupModel);
        CoffeeTheme.styleList(cartDisplay);
        CoffeeTheme.styleList(pickupDisplay);
        JScrollPane cartPane = new JScrollPane(cartDisplay);
        JScrollPane pickupPane = new JScrollPane(pickupDisplay);
        CoffeeTheme.styleScroll(cartPane);
        CoffeeTheme.styleScroll(pickupPane);
        JPanel cartPanel = new JPanel(new BorderLayout());
        cartPanel.setBackground(CoffeeTheme.CREAM);
        cartPanel.setBorder(CoffeeTheme.section("Your Order"));
        cartPanel.add(cartPane, BorderLayout.CENTER);
        JPanel pickupPanel = new JPanel(new BorderLayout());
        pickupPanel.setBackground(CoffeeTheme.CREAM);
        pickupPanel.setBorder(CoffeeTheme.section("Ready for Pickup"));
        pickupPanel.add(pickupPane, BorderLayout.CENTER);

        JPanel center = new JPanel(new GridLayout(2, 1, 0, 12));
        center.setBackground(CoffeeTheme.CREAM);
        center.setPreferredSize(new Dimension(380, 260));
        center.add(cartPanel);
        center.add(pickupPanel);

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setBackground(CoffeeTheme.CREAM);
        body.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        body.add(menuPanel, BorderLayout.WEST);
        body.add(center, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        // Bottom bar
        nameField = new JTextField(10);
        CoffeeTheme.styleField(nameField);
        totalLabel = new JLabel("Total: $0.00");
        totalLabel.setFont(new Font("Serif", Font.BOLD, 20));
        totalLabel.setForeground(CoffeeTheme.MOCHA);
        removeButton =
            CoffeeTheme.button("Remove Item", CoffeeTheme.Style.SECONDARY);
        submitButton =
            CoffeeTheme.button("Submit Order", CoffeeTheme.Style.STRONG);
        pickupButton = CoffeeTheme.button("Pick Up", CoffeeTheme.Style.PRIMARY);
        removeButton.addActionListener(e -> removeItemFromOrder());
        submitButton.addActionListener(e -> submitOrder());
        pickupButton.addActionListener(e -> pickUpOrder());

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(CoffeeTheme.BOLD_FONT);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        bottom.setBackground(CoffeeTheme.LATTE);
        bottom.setBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, CoffeeTheme.TAN));
        bottom.add(nameLabel);
        bottom.add(nameField);
        bottom.add(totalLabel);
        bottom.add(removeButton);
        bottom.add(submitButton);
        bottom.add(pickupButton);
        add(bottom, BorderLayout.SOUTH);
    }


    /**
     * Prompts the customer for item customization options.
     *
     * @param itemName
     *            name of the selected menu item
     * @param isDrink
     *            true if size and milk options should be shown
     * @return {size, milk, notes}, or null if the customer cancels
     */
    public String[] promptCustomization(String itemName, boolean isDrink)
    {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 10));
        panel.setBackground(CoffeeTheme.CREAM);
        panel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JComboBox<String> sizeBox = new JComboBox<>(
            new String[] { "Small", "Medium", "Large (+$0.75)" });
        sizeBox.setSelectedIndex(1);

        JComboBox<String> milkBox = new JComboBox<>(
            new String[] { "Whole", "Skim", "Oat (+$0.50)", "Almond (+$0.50)",
                "None" });

        JTextField notesField = new JTextField(12);
        CoffeeTheme.styleCombo(sizeBox);
        CoffeeTheme.styleCombo(milkBox);
        CoffeeTheme.styleField(notesField);

        if (isDrink)
        {
            panel.add(styledLabel("Size:"));
            panel.add(sizeBox);
            panel.add(styledLabel("Milk:"));
            panel.add(milkBox);
        }
        panel.add(styledLabel("Special Notes:"));
        panel.add(notesField);

        int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Customize " + itemName,
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION)
        {
            return null;
        }

        String selectedSize = isDrink
            ? ((String)sizeBox.getSelectedItem()).split(" ")[0]
            : "Standard";
        String selectedMilk = isDrink
            ? ((String)milkBox.getSelectedItem()).split(" ")[0]
            : "None";

        return new String[] { selectedSize, selectedMilk,
            notesField.getText() };
    }


    private JLabel styledLabel(String text)
    {
        JLabel label = new JLabel(text);
        label.setFont(CoffeeTheme.BOLD_FONT);
        label.setForeground(CoffeeTheme.ESPRESSO);
        return label;
    }


    void addItemToOrder(CustomizedItem item, String itemLabel, double newTotal)
    {
        cartItems.add(item);
        cartModel.addElement(itemLabel);
        totalLabel.setText(String.format("Total: $%.2f", newTotal));
    }


    void removeItemFromOrder()
    {
        int index = cartDisplay.getSelectedIndex();
        if (index >= 0)
        {
            cartItems.remove(index);
            cartModel.remove(index);
            totalLabel.setText(
                String.format(
                    "Total: $%.2f",
                    controller.calculateCartTotal(cartItems)));
        }
    }


    void submitOrder()
    {
        if (cartItems.isEmpty())
        {
            return;
        }
        String name = nameField.getText().trim();
        controller.handleSubmitOrder(name.isEmpty() ? null : name, cartItems);
    }


    void pickUpOrder()
    {
        int index = pickupDisplay.getSelectedIndex();
        if (index >= 0)
        {
            controller.handlePickUpOrderAtIndex(index);
        }
    }


    void clearOrder()
    {
        cartItems.clear();
        cartModel.clear();
        nameField.setText("");
        totalLabel.setText("Total: $0.00");
    }


    public void refreshPickup(String[] pickupLabels)
    {
        pickupModel.clear();
        for (String label : pickupLabels)
        {
            pickupModel.addElement(label);
        }
    }


    void showMessage(String message)
    {
        JOptionPane.showMessageDialog(this, message);
    }
}
