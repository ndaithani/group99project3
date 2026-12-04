package application;

import javax.swing.*;
import java.awt.*;

// -------------------------------------------------------------------------
/**
 * @author lquezadr
 * @version Nov 6, 2026
 */

public class BaristaWindow
    extends JFrame
{
    static
    {
        CoffeeTheme.install();
    }

    JavaHouse controller;

    final DefaultListModel<String> pickupModel = new DefaultListModel<>();

    JTextArea currentOrderDisplay;
    JTextArea selectedOrderDisplay;
    JList<String> pickupDisplay;
    JButton nextOrderButton;
    JButton completeOrderButton;
    JButton removeOrderButton;

    public BaristaWindow()
    {
        super("JavaHouse (Barista)");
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

        // Header and action buttons
        nextOrderButton =
            CoffeeTheme.button("Next Order (0)", CoffeeTheme.Style.PRIMARY);
        completeOrderButton =
            CoffeeTheme.button("Complete Order", CoffeeTheme.Style.STRONG);
        removeOrderButton = CoffeeTheme
            .button("Remove Picked-Up Order", CoffeeTheme.Style.SECONDARY);
        nextOrderButton.addActionListener(e -> nextOrder());
        completeOrderButton.addActionListener(e -> completeOrder());
        removeOrderButton.addActionListener(e -> removeOrder());

        JPanel buttonBar =
            new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        buttonBar.setBackground(CoffeeTheme.LATTE);
        buttonBar.setBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, CoffeeTheme.TAN));
        buttonBar.add(nextOrderButton);
        buttonBar.add(completeOrderButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(
            CoffeeTheme.header("JavaHouse Barista", "Orders at the bar"),
            BorderLayout.NORTH);
        top.add(buttonBar, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        // Displays
        currentOrderDisplay = new JTextArea(5, 25);
        currentOrderDisplay.setEditable(false);
        selectedOrderDisplay = new JTextArea(5, 25);
        selectedOrderDisplay.setEditable(false);
        CoffeeTheme.styleTextArea(currentOrderDisplay);
        CoffeeTheme.styleTextArea(selectedOrderDisplay);
        pickupDisplay = new JList<>(pickupModel);
        CoffeeTheme.styleList(pickupDisplay);
        pickupDisplay.addListSelectionListener(e -> showSelectedOrder());

        JScrollPane currentScroll = new JScrollPane(currentOrderDisplay);
        JScrollPane pickupScroll = new JScrollPane(pickupDisplay);
        JScrollPane selectedScroll = new JScrollPane(selectedOrderDisplay);
        CoffeeTheme.styleScroll(currentScroll);
        CoffeeTheme.styleScroll(pickupScroll);
        CoffeeTheme.styleScroll(selectedScroll);

        JPanel center = new JPanel(new GridLayout(3, 1, 0, 12));
        center.setBackground(CoffeeTheme.CREAM);
        center.setBorder(BorderFactory.createEmptyBorder(14, 14, 6, 14));
        center.add(sectionPanel("Current Order", currentScroll));
        center.add(sectionPanel("Ready for Pickup", pickupScroll));
        center.add(sectionPanel("Selected Order", selectedScroll));
        add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        bottom.setBackground(CoffeeTheme.CREAM);
        bottom.add(removeOrderButton);
        add(bottom, BorderLayout.SOUTH);
    }


    private JPanel sectionPanel(String title, JScrollPane content)
    {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CoffeeTheme.CREAM);
        panel.setBorder(CoffeeTheme.section(title));
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }


    void nextOrder()
    {
        controller.handleNextOrder();
    }


    void completeOrder()
    {
        controller.handleCompleteOrder();
    }


    void removeOrder()
    {
        int index = pickupDisplay.getSelectedIndex();
        if (index >= 0)
        {
            controller.handlePickUpOrderAtIndex(index);
        }
    }


    public void refreshQueue(int count)
    {
        nextOrderButton.setText("Next Order (" + count + ")");
        nextOrderButton.setEnabled(count > 0);
    }


    public void refreshCurrentOrder(String currentText)
    {
        currentOrderDisplay.setText(currentText);
    }


    public void refreshPickup(String[] pickupSummaries)
    {
        pickupModel.clear();
        for (String s : pickupSummaries)
        {
            pickupModel.addElement(s);
        }
        showSelectedOrder();
    }


    void showSelectedOrder()
    {
        String selected = pickupDisplay.getSelectedValue();
        selectedOrderDisplay.setText(selected == null ? "" : selected);
    }


    void showMessage(String message)
    {
        JOptionPane.showMessageDialog(this, message);
    }
}
