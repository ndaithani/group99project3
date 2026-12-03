package application;

// -------------------------------------------------------------------------
/**
 * Wraps a base menu Item with customer-selected customizations (size, milk,
 * and special notes) plus any extra cost, while preserving the reference to
 * the underlying menu Item for stock tracking.
 *
 * @author Naomika Aithani
 * @version Nov 13, 2026
 */
public class CustomizedItem {
    private final Item baseItem;
    private final String size;
    private final String milk;
    private final String notes;
    private final double extraCost;

    // ----------------------------------------------------------
    /**
     * Creates a new CustomizedItem wrapping a base menu item.
     *
     * @param baseItem
     *            the underlying menu Item
     * @param size
     *            drink size (e.g., "Small", "Medium", "Large") or "Standard"
     * @param milk
     *            milk choice (e.g., "Whole", "Oat", "Almond") or "None"
     * @param notes
     *            additional preparation notes
     * @param extraCost
     *            additional price from customizations
     */
    public CustomizedItem(
        Item baseItem,
        String size,
        String milk,
        String notes,
        double extraCost) {
        if (baseItem == null) {
            throw new IllegalArgumentException("Base item cannot be null.");
        }
        if (extraCost < 0) {
            throw new IllegalArgumentException("Extra cost cannot be negative.");
        }
        this.baseItem = baseItem;
        this.size = (size == null || size.trim().isEmpty())
            ? "Standard"
            : size.trim();
        this.milk = (milk == null || milk.trim().isEmpty())
            ? "None"
            : milk.trim();
        this.notes = (notes == null) ? "" : notes.trim();
        this.extraCost = extraCost;
    }


    // ----------------------------------------------------------
    /**
     * Creates a CustomizedItem with default options and no extra cost.
     *
     * @param baseItem
     *            the underlying menu Item
     */
    public CustomizedItem(Item baseItem) {
        this(baseItem, "Standard", "None", "", 0.0);
    }


    // ----------------------------------------------------------
    /**
     * Gets the underlying menu Item.
     *
     * @return the base Item
     */
    public Item getBaseItem() {
        return baseItem;
    }


    // ----------------------------------------------------------
    /**
     * Gets the selected size.
     *
     * @return the size
     */
    public String getSize() {
        return size;
    }


    // ----------------------------------------------------------
    /**
     * Gets the selected milk option.
     *
     * @return the milk option
     */
    public String getMilk() {
        return milk;
    }


    // ----------------------------------------------------------
    /**
     * Gets any custom preparation notes.
     *
     * @return the notes
     */
    public String getNotes() {
        return notes;
    }


    // ----------------------------------------------------------
    /**
     * Gets the additional cost from customizations.
     *
     * @return the extra cost
     */
    public double getExtraCost() {
        return extraCost;
    }


    // ----------------------------------------------------------
    /**
     * Gets the total price of the base item plus customizations.
     *
     * @return the total item price
     */
    public double getTotalPrice() {
        return baseItem.getPrice() + extraCost;
    }


    // ----------------------------------------------------------
    /**
     * Returns a formatted name including any non-default customizations.
     *
     * @return formatted item description
     */
    public String getSummary() {
        StringBuilder details = new StringBuilder();
        if (!"Standard".equalsIgnoreCase(size)) {
            details.append(size);
        }
        if (!"None".equalsIgnoreCase(milk)) {
            if (details.length() > 0) {
                details.append(", ");
            }
            details.append(milk).append(" Milk");
        }
        if (!notes.isEmpty()) {
            if (details.length() > 0) {
                details.append(", ");
            }
            details.append(notes);
        }
        if (details.length() == 0) {
            return baseItem.getName();
        }
        return baseItem.getName() + " (" + details + ")";
    }


    @Override
    public String toString() {
        return String.format("%s ($%.2f)", getSummary(), getTotalPrice());
    }
}