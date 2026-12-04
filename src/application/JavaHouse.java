package application;

import java.util.ArrayList;
import javax.swing.SwingUtilities;

/**
 * Controls communication between the JavaHouse model and its windows. Handles
 * customer and barista actions, validates input, and refreshes the windows when
 * the model changes.
 *
 * @author Daana Doddabendigere
 * @version Nov 12, 2026
 */
public class JavaHouse
{
    // Fields
    private JavaHouseModel model;
    private CustomerWindow customerWindow;
    private BaristaWindow baristaWindow;

    /**
     * Creates the model and both application windows.
     */
    public JavaHouse()
    {
        model = new JavaHouseModel(buildMenu());

        Item[] menu = model.getMenu();
        String[] menuLabels = new String[menu.length];
        for (int i = 0; i < menu.length; i++)
        {
            menuLabels[i] = menu[i].toString();
        }

        customerWindow = new CustomerWindow(menuLabels);
        baristaWindow = new BaristaWindow();

        customerWindow.setController(this);
        baristaWindow.setController(this);

        refreshAll();
    }


    /**
     * Prompts for customizations via the customer window and adds the
     * customized item to the customer's cart.
     *
     * @param index
     *            the selected menu item index
     */
    public void handleAddItem(int index)
    {
        Item[] menu = model.getMenu();

        // Make sure the selected index is valid.
        if (index < 0 || index >= menu.length)
        {
            customerWindow.showMessage("Please select an item from the menu.");
            return;
        }

        Item selectedItem = menu[index];

        // Make sure the item is in stock.
        if (!selectedItem.inStock())
        {
            customerWindow
                .showMessage(selectedItem.getName() + " is out of stock.");
            return;
        }

        boolean isDrink = "Coffee".equalsIgnoreCase(selectedItem.getCategory())
            || "Tea".equalsIgnoreCase(selectedItem.getCategory())
            || "Other".equalsIgnoreCase(selectedItem.getCategory());

        String[] choices =
            customerWindow.promptCustomization(selectedItem.getName(), isDrink);

        // User cancelled the customization dialog.
        if (choices == null)
        {
            return;
        }

        String size = choices[0];
        String milk = choices[1];
        String notes = choices[2];

        double extraCost = 0.0;
        if ("Large".equalsIgnoreCase(size))
        {
            extraCost += 0.75;
        }
        if ("Oat".equalsIgnoreCase(milk) || "Almond".equalsIgnoreCase(milk))
        {
            extraCost += 0.50;
        }

        CustomizedItem customized =
            new CustomizedItem(selectedItem, size, milk, notes, extraCost);

        ArrayList<CustomizedItem> preview =
            new ArrayList<>(customerWindow.cartItems);
        preview.add(customized);

        customerWindow.addItemToOrder(
            customized,
            customized.toString(),
            calculateCartTotal(preview));
    }


    /**
     * Calculates the total price for a list of customized cart items.
     *
     * @param items
     *            the customized items in the cart
     * @return the total dollar amount
     */
    public double calculateCartTotal(ArrayList<CustomizedItem> items)
    {
        double total = 0;
        for (CustomizedItem item : items)
        {
            if (item != null)
            {
                total += item.getTotalPrice();
            }
        }
        return total;
    }


    /**
     * Submits the customer's order after validating the name and customized
     * cart.
     *
     * @param name
     *            the customer's name
     * @param cartItems
     *            the customized items in the customer's cart
     */
    public
        void
        handleSubmitOrder(String name, ArrayList<CustomizedItem> cartItems)
    {

        // Check that a customer name was entered.
        if (name == null || name.trim().isEmpty())
        {
            customerWindow.showMessage("Please enter your name.");
            return;
        }

        // Check that the name contains only letters.
        if (!name.trim().matches("[A-Za-z]+"))
        {
            customerWindow.showMessage("Your name can only contain letters.");
            return;
        }

        // Check that the cart contains at least one item.
        if (cartItems == null || cartItems.isEmpty())
        {
            customerWindow
                .showMessage("Please add at least one item to your order.");
            return;
        }

        CustomizedItem[] submittedItems =
            cartItems.toArray(new CustomizedItem[0]);

        try
        {
            model.submitOrder(name.trim(), submittedItems);

            // Clear the customer's cart only after a successful submission.
            customerWindow.clearOrder();

            refreshAll();

            customerWindow
                .showMessage("Your order has been submitted successfully!");
        }
        catch (IllegalArgumentException e)
        {
            customerWindow.showMessage(
                "Unable to submit your order. Please check your information.");
        }
        catch (IllegalStateException e)
        {
            customerWindow.showMessage(
                "One or more items are out of stock. Please update your order.");
        }
    }


    /**
     * Starts preparing the first order in the queue.
     */
    public void handleNextOrder()
    {
        if (model.getOrderQueue().isEmpty())
        {
            baristaWindow.showMessage("There are no orders waiting.");
            return;
        }

        try
        {
            model.nextOrder();
            refreshAll();
        }
        catch (IllegalStateException e)
        {
            baristaWindow.showMessage("There are no orders waiting.");
        }
    }


    /**
     * Completes the order currently being prepared.
     */
    public void handleCompleteOrder()
    {
        if (model.getOrderQueue().isEmpty())
        {
            baristaWindow.showMessage("There is no order to complete.");
            return;
        }

        try
        {
            model.completeOrder();
            refreshAll();

            baristaWindow.showMessage("Order marked as complete.");
        }
        catch (IllegalStateException e)
        {
            baristaWindow.showMessage("There is no order to complete.");
        }
    }


    /**
     * Looks up the order at the given pickup list index and processes pickup.
     *
     * @param index
     *            the selected index in the pickup list
     */
    public void handlePickUpOrderAtIndex(int index)
    {
        DoublyLinkedList<Order> pickup = model.getPickupList();
        if (index < 0 || index >= pickup.size())
        {
            return;
        }

        Order target = pickup.get(index);
        handlePickUpOrder(target.getID(), target.getName());
    }


    /**
     * Checks the order ID and customer name before allowing pickup.
     *
     * @param id
     *            the order ID
     * @param name
     *            the customer's name
     */
    public void handlePickUpOrder(int id, String name)
    {
        if (name == null || name.trim().isEmpty())
        {
            customerWindow.showMessage(
                "Please enter the name associated with your order.");
            return;
        }

        try
        {
            boolean pickedUp = model.pickUpOrder(id, name.trim().toLowerCase());

            if (!pickedUp)
            {
                customerWindow
                    .showMessage("No order was found with that ID and name.");
                return;
            }

            refreshAll();

            customerWindow.showMessage("Your order has been picked up. Enjoy!");
        }
        catch (IllegalArgumentException e)
        {
            customerWindow
                .showMessage("No order was found with that ID and name.");
        }
    }


    /**
     * Refreshes both windows using plain strings/primitives derived from the
     * model.
     */
    public void refreshAll()
    {
        DoublyLinkedList<Order> pickup = model.getPickupList();
        String[] pickupLabels = new String[pickup.size()];
        String[] baristaPickupDetails = new String[pickup.size()];

        for (int i = 0; i < pickup.size(); i++)
        {
            Order o = pickup.get(i);
            pickupLabels[i] = o.toString();
            baristaPickupDetails[i] = describeOrder(o);
        }

        customerWindow.refreshPickup(pickupLabels);

        LinkedQueue<Order> q = model.getOrderQueue();
        baristaWindow.refreshQueue(q.size());

        Order head = q.peek();
        if (head != null && "PREPARING".equals(head.getStatus()))
        {
            baristaWindow.refreshCurrentOrder(describeOrder(head));
        }
        else
        {
            baristaWindow.refreshCurrentOrder("No order in progress");
        }

        baristaWindow.refreshPickup(baristaPickupDetails);
    }


    /**
     * Formats an order's summary, status, and customized item descriptions into
     * multi-line text.
     *
     * @param order
     *            the order to describe
     * @return the formatted description
     */
    private String describeOrder(Order order)
    {
        StringBuilder sb = new StringBuilder();
        sb.append(order).append("\nStatus: ").append(order.getStatus());
        for (CustomizedItem item : order.getItems())
        {
            sb.append("\n- ").append(item.getSummary());
        }
        return sb.toString();
    }


    /**
     * Creates the menu for JavaHouse.
     *
     * @return an array containing the menu items
     */
    private Item[] buildMenu()
    {
        return new Item[] { new Item("Hot Coffee", "Hot Drink", 4.00, 100),
            new Item("Hot Latte", "Hot Drink", 6.00, 100),
            new Item("Hot Chocolate", "Hot Drink", 3.00, 100),
            new Item("Iced Coffee", "Cold Drink", 4.00, 100),
            new Item("Iced Latte", "Cold Drink", 6.00, 100),
            new Item("Blended Coffee", "Cold Drink", 5.50, 100),
            new Item("Croissant", "Snack", 5.00, 75),
            new Item("Chocolate Croissant", "Snack", 5.00, 50),
            new Item("Donut", "Snack", 5.00, 75),
            new Item("Donut Hole (12)", "Snack", 7.00, 40) };
    }


    /**
     * Starts the JavaHouse application.
     *
     * @param args
     *            command-line arguments
     */
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() -> new JavaHouse());
    }
}
