import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.*;

/**
 * Creative Budget Tracker using Core Java + Swing
 * Features:
 * - Tabbed UI (Add Expense, Dashboard)
 * - Monthly budget with progress bar
 * - Category-wise totals
 * - Search / filter by category
 * - Clean modern layout (still pure Swing)
 */
public class CreativeBudgetTracker extends JFrame {

    // ---------- Data Models ----------
    static class Expense {
        String category;
        double amount;
        String note;
        LocalDate date;

        Expense(String category, double amount, String note, LocalDate date) {
            this.category = category;
            this.amount = amount;
            this.note = note;
            this.date = date;
        }
    }

    private final java.util.List<Expense> expenses = new ArrayList<>();
    private final DecimalFormat df = new DecimalFormat("0.00");

    // ---------- UI Components ----------
    private DefaultTableModel tableModel;
    private JLabel totalLabel;
    private JLabel budgetLabel;
    private JProgressBar budgetBar;
    private JTextField budgetField;
    private JComboBox<String> filterCombo;

    private double monthlyBudget = 0.0;

    public CreativeBudgetTracker() {
        setTitle("Creative Budget Tracker");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Add Expense", buildAddExpensePanel());
        tabs.addTab("Dashboard", buildDashboardPanel());

        add(tabs);
    }

    // ---------- Add Expense Tab ----------
    private JPanel buildAddExpensePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));

        JComboBox<String> categoryBox = new JComboBox<>(
                new String[]{"Food", "Transport", "Shopping", "Bills", "Entertainment", "Other"});
        JTextField amountField = new JTextField();
        JTextField noteField = new JTextField();
        JButton addBtn = new JButton("Add Expense");

        form.add(new JLabel("Category"));
        form.add(categoryBox);
        form.add(new JLabel("Amount"));
        form.add(amountField);
        form.add(new JLabel("Note"));
        form.add(noteField);
        form.add(new JLabel("Date"));
        form.add(new JLabel(LocalDate.now().toString()));
        form.add(new JLabel(""));
        form.add(addBtn);

        panel.add(form, BorderLayout.NORTH);

        addBtn.addActionListener(e -> {
            try {
                double amount = Double.parseDouble(amountField.getText());
                Expense ex = new Expense(
                        categoryBox.getSelectedItem().toString(),
                        amount,
                        noteField.getText(),
                        LocalDate.now()
                );
                expenses.add(ex);
                refreshTable();
                updateSummary();
                amountField.setText("");
                noteField.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid amount");
            }
        });

        return panel;
    }

    // ---------- Dashboard Tab ----------
    private JPanel buildDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Top summary panel
        JPanel summary = new JPanel(new GridLayout(2, 3, 10, 10));

        totalLabel = new JLabel("Total Spent: 0.00");
        budgetLabel = new JLabel("Monthly Budget: 0.00");
        budgetBar = new JProgressBar(0, 100);
        budgetBar.setStringPainted(true);

        budgetField = new JTextField();
        JButton setBudgetBtn = new JButton("Set Budget");

        summary.add(totalLabel);
        summary.add(budgetLabel);
        summary.add(budgetBar);
        summary.add(new JLabel("Enter Monthly Budget:"));
        summary.add(budgetField);
        summary.add(setBudgetBtn);

        panel.add(summary, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(
                new String[]{"Date", "Category", "Amount", "Note"}, 0);
        JTable table = new JTable(tableModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom controls
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterCombo = new JComboBox<>(new String[]{"All", "Food", "Transport", "Shopping", "Bills", "Entertainment", "Other"});
        JButton deleteBtn = new JButton("Delete Selected");

        bottom.add(new JLabel("Filter by Category:"));
        bottom.add(filterCombo);
        bottom.add(deleteBtn);

        panel.add(bottom, BorderLayout.SOUTH);

        // Actions
        setBudgetBtn.addActionListener(e -> {
            try {
                monthlyBudget = Double.parseDouble(budgetField.getText());
                updateSummary();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid budget amount");
            }
        });

        filterCombo.addActionListener(e -> refreshTable());

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                expenses.remove(row);
                refreshTable();
                updateSummary();
            }
        });

        return panel;
    }

    // ---------- Helpers ----------
    private void refreshTable() {
        tableModel.setRowCount(0);
        String filter = filterCombo.getSelectedItem().toString();

        for (Expense e : expenses) {
            if (filter.equals("All") || e.category.equals(filter)) {
                tableModel.addRow(new Object[]{
                        e.date, e.category, df.format(e.amount), e.note
                });
            }
        }
    }

    private void updateSummary() {
        double total = expenses.stream().mapToDouble(x -> x.amount).sum();
        totalLabel.setText("Total Spent: " + df.format(total));
        budgetLabel.setText("Monthly Budget: " + df.format(monthlyBudget));

        if (monthlyBudget > 0) {
            int percent = (int) Math.min(100, (total / monthlyBudget) * 100);
            budgetBar.setValue(percent);
            budgetBar.setString(percent + "% used");
        } else {
            budgetBar.setValue(0);
            budgetBar.setString("No budget set");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CreativeBudgetTracker().setVisible(true));
    }
}
