import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 💰 Expense Tracker (Java Swing)
 * A simple desktop app to record and manage daily expenses.
 */

public class ExpenseTracker extends JFrame implements Serializable {
    private static final String FILE_NAME = "expenses.dat";
    private static final long serialVersionUID = 1L;

    private DefaultListModel<Expense> expenseListModel;
    private JList<Expense> expenseList;
    private JTextField nameField, amountField;
    private JLabel totalLabel;

    static class Expense implements Serializable {
        String name;
        double amount;

        Expense(String name, double amount) {
            this.name = name;
            this.amount = amount;
        }

        @Override
        public String toString() {
            return name + " - ₹" + amount;
        }
    }

    public ExpenseTracker() {
        setTitle("💰 Expense Tracker");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(500, 450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ===== Input Panel =====
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add New Expense"));

        inputPanel.add(new JLabel("Expense Name:"));
        nameField = new JTextField();
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Amount (₹):"));
        amountField = new JTextField();
        inputPanel.add(amountField);

        JButton addButton = new JButton("Add Expense");
        addButton.addActionListener(e -> addExpense());
        inputPanel.add(addButton);

        JButton deleteButton = new JButton("Delete Expense");
        deleteButton.addActionListener(e -> deleteExpense());
        inputPanel.add(deleteButton);

        add(inputPanel, BorderLayout.NORTH);

        // ===== Expense List =====
        expenseListModel = new DefaultListModel<>();
        expenseList = new JList<>(expenseListModel);
        add(new JScrollPane(expenseList), BorderLayout.CENTER);

        // ===== Bottom Panel =====
        JPanel bottomPanel = new JPanel(new BorderLayout());
        totalLabel = new JLabel("Total: ₹0.0", SwingConstants.CENTER);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        bottomPanel.add(totalLabel, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadExpenses());
        bottomPanel.add(refreshButton, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        loadExpenses();
        updateTotal();

        setVisible(true);
    }

    private void addExpense() {
        try {
            String name = nameField.getText().trim();
            double amount = Double.parseDouble(amountField.getText().trim());

            if (name.isEmpty() || amount <= 0) {
                JOptionPane.showMessageDialog(this, "Enter valid name and amount!");
                return;
            }

            Expense expense = new Expense(name, amount);
            expenseListModel.addElement(expense);
            saveExpenses();
            updateTotal();

            nameField.setText("");
            amountField.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid input!");
        }
    }

    private void deleteExpense() {
        int index = expenseList.getSelectedIndex();
        if (index >= 0) {
            expenseListModel.remove(index);
            saveExpenses();
            updateTotal();
        } else {
            JOptionPane.showMessageDialog(this, "Select an expense to delete!");
        }
    }

    private void updateTotal() {
        double total = 0;
        for (int i = 0; i < expenseListModel.size(); i++) {
            total += expenseListModel.get(i).amount;
        }
        totalLabel.setText("Total: ₹" + total);
    }

    private void saveExpenses() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            List<Expense> expenses = new ArrayList<>();
            for (int i = 0; i < expenseListModel.size(); i++) {
                expenses.add(expenseListModel.get(i));
            }
            oos.writeObject(expenses);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving expenses!");
        }
    }

    @SuppressWarnings("unchecked")
    private void loadExpenses() {
        expenseListModel.clear();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            List<Expense> expenses = (List<Expense>) ois.readObject();
            for (Expense exp : expenses) expenseListModel.addElement(exp);
        } catch (Exception ignored) {}
        updateTotal();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ExpenseTracker::new);
    }
}
