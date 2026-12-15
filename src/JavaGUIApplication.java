import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * JavaGUIApplication.java  -  Expense Tracker (Assignment 3, Option B)
 *
 * A small Java Swing desktop application that lets the user:
 *   - enter an expense name, choose a category, and type an amount
 *   - add the expense to a list
 *   - remove a selected expense or clear the whole list
 *   - see the running total, which updates after every change
 *
 * Layout overview (BorderLayout on the main panel):
 *   NORTH  : input form (GridLayout) + row of buttons (FlowLayout)
 *   CENTER : scrollable JList with all expenses
 *   SOUTH  : total label and status / feedback label
 *
 * Invalid input (empty name, text instead of a number, negative or zero
 * amounts) is caught and reported to the user; the program never crashes.
 */
public class JavaGUIApplication extends JFrame {

    // ----- Constants -----
    private static final String[] CATEGORIES =
            {"Food", "Transport", "Housing", "Entertainment", "School", "Other"};
    private static final double MAX_AMOUNT = 1000000.00;
    private static final int MAX_NAME_LENGTH = 25;
    private static final Color ERROR_COLOR = new Color(178, 34, 34);
    private static final Color OK_COLOR = new Color(0, 110, 50);

    // ----- GUI components that the event handlers need to access -----
    private final JTextField nameField = new JTextField(15);
    private final JTextField amountField = new JTextField(15);
    private final JComboBox<String> categoryBox = new JComboBox<>(CATEGORIES);
    private final JButton addButton = new JButton("Add Expense");
    private final JButton removeButton = new JButton("Remove Selected");
    private final JButton clearButton = new JButton("Clear All");
    private final JLabel totalLabel = new JLabel();
    private final JLabel statusLabel = new JLabel(" ");

    // The list model holds the Expense objects; the JList displays them.
    private final DefaultListModel<Expense> expenseModel = new DefaultListModel<>();
    private final JList<Expense> expenseList = new JList<>(expenseModel);

    /**
     * Constructor: sets up the window and builds every part of the interface.
     */
    public JavaGUIApplication() {
        super("Expense Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setJMenuBar(buildMenuBar());

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        mainPanel.add(buildInputPanel(), BorderLayout.NORTH);
        mainPanel.add(buildListPanel(), BorderLayout.CENTER);
        mainPanel.add(buildSummaryPanel(), BorderLayout.SOUTH);
        setContentPane(mainPanel);

        registerEventListeners();
        updateTotal();

        setMinimumSize(new Dimension(520, 480));
        pack();
        setLocationRelativeTo(null); // center the window on screen
    }

    // =====================================================================
    //  GUI construction methods
    // =====================================================================

    /** Builds the menu bar with File > Exit and Help > About. */
    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem clearItem = new JMenuItem("Clear All Expenses");
        clearItem.addActionListener(e -> clearAllExpenses());
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(clearItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Expense Tracker\nEnter a name and an amount, then click \"Add Expense\".\n"
                        + "Select an item and click \"Remove Selected\" to delete it.",
                "About", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }

    /** Builds the top section: a 3-row form and a row of buttons. */
    private JPanel buildInputPanel() {
        // GridLayout(rows, cols, hgap, vgap) lines labels up with their fields.
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        formPanel.add(new JLabel("Expense name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryBox);
        formPanel.add(new JLabel("Amount ($):"));
        formPanel.add(amountField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.add(addButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(clearButton);

        JPanel inputPanel = new JPanel(new BorderLayout(0, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("New Expense"));
        inputPanel.add(formPanel, BorderLayout.CENTER);
        inputPanel.add(buttonPanel, BorderLayout.SOUTH);
        return inputPanel;
    }

    /** Builds the center section: a scrollable list of expenses. */
    private JPanel buildListPanel() {
        expenseList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        expenseList.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(expenseList);
        scrollPane.setPreferredSize(new Dimension(480, 200));

        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.setBorder(BorderFactory.createTitledBorder("Expenses"));
        listPanel.add(scrollPane, BorderLayout.CENTER);
        return listPanel;
    }

    /** Builds the bottom section: total label and status/feedback label. */
    private JPanel buildSummaryPanel() {
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 16f));
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.ITALIC, 12f));

        JPanel summaryPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        summaryPanel.add(totalLabel);
        summaryPanel.add(statusLabel);
        return summaryPanel;
    }

    // =====================================================================
    //  Event handling
    // =====================================================================

    /**
     * Connects each button to the method that handles its click.
     * The "Add Expense" button uses a named ActionListener (an anonymous
     * inner class); the other buttons use lambda expressions, which are a
     * shorter way of writing the same ActionListener interface.
     */
    private void registerEventListeners() {
        ActionListener addListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                addExpense();
            }
        };
        addButton.addActionListener(addListener);
        // Pressing Enter inside either text field also adds the expense.
        nameField.addActionListener(addListener);
        amountField.addActionListener(addListener);

        removeButton.addActionListener(e -> removeSelectedExpense());
        clearButton.addActionListener(e -> clearAllExpenses());
    }

    /**
     * Called when the user clicks "Add Expense" (or presses Enter).
     * Reads the input, validates it, and adds a new Expense to the list.
     */
    private void addExpense() {
        String name = nameField.getText().trim();
        String amountText = amountField.getText().trim();
        String category = (String) categoryBox.getSelectedItem();

        // --- Validation 1: the name must not be empty or too long ---
        if (name.isEmpty()) {
            showError("Please enter an expense name.", nameField);
            return;
        }
        if (name.length() > MAX_NAME_LENGTH) {
            showError("Expense name must be at most " + MAX_NAME_LENGTH + " characters.", nameField);
            return;
        }

        // --- Validation 2: the amount must not be empty ---
        if (amountText.isEmpty()) {
            showError("Please enter an amount.", amountField);
            return;
        }

        // --- Validation 3: the amount must be a valid, positive number ---
        double amount;
        try {
            // Allow users to type "$12.50" or "1,200" by removing $ and commas.
            amount = Double.parseDouble(amountText.replace("$", "").replace(",", ""));
        } catch (NumberFormatException ex) {
            showError("\"" + amountText + "\" is not a valid number. Example: 12.50", amountField);
            return;
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount)) {
            showError("Please enter a real number for the amount.", amountField);
            return;
        }
        if (amount <= 0) {
            showError("Amount must be greater than zero.", amountField);
            return;
        }
        if (amount > MAX_AMOUNT) {
            showError("Amount is too large (maximum is $1,000,000).", amountField);
            return;
        }

        // Round to cents so totals stay clean.
        amount = Math.round(amount * 100.0) / 100.0;

        // All checks passed: create the expense and update the display.
        try {
            Expense expense = new Expense(name, category, amount);
            expenseModel.addElement(expense);
            updateTotal();
            showStatus(String.format("Added \"%s\" ($%,.2f).", name, amount));
            clearInputFields();
        } catch (IllegalArgumentException ex) {
            // Safety net: the Expense constructor rejected the data.
            showError(ex.getMessage(), nameField);
        }
    }

    /** Called when the user clicks "Remove Selected". */
    private void removeSelectedExpense() {
        int index = expenseList.getSelectedIndex();
        if (index == -1) {
            showError("Select an expense in the list before clicking Remove.", null);
            return;
        }
        Expense removed = expenseModel.remove(index);
        updateTotal();
        showStatus("Removed \"" + removed.getName() + "\".");
    }

    /** Called when the user clicks "Clear All" (asks for confirmation first). */
    private void clearAllExpenses() {
        if (expenseModel.isEmpty()) {
            showStatus("The list is already empty.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Remove all " + expenseModel.size() + " expenses?",
                "Confirm Clear", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            expenseModel.clear();
            updateTotal();
            showStatus("All expenses cleared.");
        }
    }

    // =====================================================================
    //  Helper methods
    // =====================================================================

    /** Adds up every expense in the list. */
    private double calculateTotal() {
        double total = 0;
        for (int i = 0; i < expenseModel.size(); i++) {
            total += expenseModel.get(i).getAmount();
        }
        return total;
    }

    /** Refreshes the total label after any change to the list. */
    private void updateTotal() {
        int count = expenseModel.size();
        totalLabel.setText(String.format("Total: $%,.2f   (%d expense%s)",
                calculateTotal(), count, count == 1 ? "" : "s"));
    }

    /** Empties the text fields and puts the cursor back in the name field. */
    private void clearInputFields() {
        nameField.setText("");
        amountField.setText("");
        nameField.requestFocusInWindow();
    }

    /** Shows a green confirmation message in the status label. */
    private void showStatus(String message) {
        statusLabel.setForeground(OK_COLOR);
        statusLabel.setText(message);
    }

    /**
     * Shows an error in the status label and in a pop-up dialog, then
     * moves the cursor to the field that needs fixing (if one is given).
     */
    private void showError(String message, JTextField fieldToFix) {
        statusLabel.setForeground(ERROR_COLOR);
        statusLabel.setText("Error: " + message);
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
        if (fieldToFix != null) {
            fieldToFix.requestFocusInWindow();
            fieldToFix.selectAll();
        }
    }

    // =====================================================================
    //  Program entry point
    // =====================================================================

    public static void main(String[] args) {
        // Swing components must be created on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> new JavaGUIApplication().setVisible(true));
    }
}
