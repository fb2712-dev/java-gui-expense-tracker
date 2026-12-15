/**
 * Expense.java
 *
 * A simple data class that represents one expense entered by the user.
 * Each expense has a name, a category, and an amount in dollars.
 * Objects of this class are stored in the list shown by the GUI.
 */
public class Expense {

    private final String name;
    private final String category;
    private final double amount;

    /**
     * Creates a new expense. Validation is done by the GUI before this
     * constructor is called, but we double-check here so that an Expense
     * object can never hold invalid data.
     */
    public Expense(String name, String category, double amount) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Expense name cannot be empty.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        this.name = name.trim();
        this.category = category;
        this.amount = amount;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    /**
     * Controls how the expense appears inside the JList,
     * padded into columns so names, categories and amounts line up
     */
    @Override
    public String toString() {
        return String.format("%-25s %-15s %12s", name, "(" + category + ")",
                String.format("$%,.2f", amount));
    }
}
