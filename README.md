# Expense Tracker – Java Swing GUI (Assignment 3, Option B)

A small Java Swing desktop app for tracking expenses. Enter a name, pick a category, type an amount, and click **Add Expense**. The list and the running total update immediately. Expenses can be removed one at a time or cleared all at once.

![Application running](screenshots/app_running.png)

## Features
- `JFrame` window with `BorderLayout`, `GridLayout` and `FlowLayout` panels
- `JTextField`, `JComboBox`, `JButton`, `JList` (in a `JScrollPane`), `JLabel`, `JMenuBar`
- `ActionListener` event handling (button clicks, Enter key, menu items)
- Input validation with `try-catch`: empty fields, non-numeric amounts, `NaN`/`Infinity`, zero/negative/too-large amounts, over-long names, Remove with nothing selected
- Errors shown in a dialog and in a red status line; the program never crashes on bad input

## How to run
Requires Java 11 or newer.

```bash
cd src
javac *.java
java JavaGUIApplication
```

## Files
| Path | Description |
|------|-------------|
| `src/JavaGUIApplication.java` | Main class: builds the GUI and handles events |
| `src/Expense.java` | Data class for a single expense |
| `screenshots/` | Screenshots of the app running and of input validation |
| `JavaGUIApplication_Report.pdf` | Short report on design and implementation |
