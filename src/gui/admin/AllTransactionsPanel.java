package gui.admin;

import gui.components.WrapLayout;

import model.Transaction;
import service.TransactionService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

// admin view all transactions with filter
public class AllTransactionsPanel extends JPanel {
    private final TransactionService transactionService;
    private JTable transactionTable;
    private DefaultTableModel tableModel;
    private JTextField filterField;
    private JComboBox<String> typeFilterCombo;
    private final List<Transaction> displayedTransactions = new ArrayList<>();

    public AllTransactionsPanel(TransactionService transactionService) {
        this.transactionService = transactionService;

        setLayout(new BorderLayout(16, 16));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        initComponents();
        loadTransactionsData();
    }

    private void initComponents() {
        JPanel topBar = new JPanel(new BorderLayout(0, 10));
        topBar.setOpaque(false);

        JPanel filterPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 4));
        filterPanel.setOpaque(false);

        JLabel filterLabel = new JLabel("Filter:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        filterField = new JTextField(16);
        filterField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterField.setPreferredSize(new Dimension(140, 36));

        typeFilterCombo = new JComboBox<>(new String[]{"All Types", "DEPOSIT", "WITHDRAW", "TRANSFER_IN", "TRANSFER_OUT"});
        typeFilterCombo.setPreferredSize(new Dimension(140, 36));
        typeFilterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton applyBtn = createButton("Apply Filter", new Color(37, 99, 235), Color.WHITE, e -> applyFilter());
        JButton resetBtn = createButton("Reset", new Color(226, 232, 240), new Color(15, 23, 42), e -> {
            filterField.setText("");
            typeFilterCombo.setSelectedIndex(0);
            loadTransactionsData();
        });

        filterPanel.add(filterLabel);
        filterPanel.add(filterField);
        filterPanel.add(typeFilterCombo);
        filterPanel.add(applyBtn);
        filterPanel.add(resetBtn);

        JPanel rightGroup = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 4));
        rightGroup.setOpaque(false);
        JButton detailsBtn = createButton("View Details", new Color(79, 70, 229), Color.WHITE, e -> showSelectedTransactionDetails());
        JButton refreshBtn = createButton("Refresh", new Color(100, 116, 139), Color.WHITE, e -> loadTransactionsData());
        rightGroup.add(detailsBtn);
        rightGroup.add(refreshBtn);

        topBar.add(filterPanel, BorderLayout.NORTH);
        topBar.add(rightGroup, BorderLayout.CENTER);
        add(topBar, BorderLayout.NORTH);

        String[] columnNames = {"Txn ID", "Account No", "Type", "Amount (Tk)", "Date & Time", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        transactionTable = new JTable(tableModel);
        transactionTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        transactionTable.setRowHeight(38);
        transactionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        transactionTable.setShowGrid(true);
        transactionTable.setGridColor(new Color(241, 245, 249));
        transactionTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        transactionTable.getTableHeader().setBackground(new Color(241, 245, 249));
        transactionTable.getTableHeader().setForeground(new Color(15, 23, 42));
        transactionTable.getTableHeader().setPreferredSize(new Dimension(0, 40));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        transactionTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        transactionTable.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        transactionTable.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);

        transactionTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if ("SUCCESS".equalsIgnoreCase(String.valueOf(value))) {
                    setForeground(new Color(22, 163, 74));
                    setFont(getFont().deriveFont(Font.BOLD));
                } else {
                    setForeground(new Color(220, 38, 38));
                    setFont(getFont().deriveFont(Font.BOLD));
                }
                return c;
            }
        });

        transactionTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && transactionTable.getSelectedRow() >= 0) {
                    showSelectedTransactionDetails();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        scrollPane.getViewport().setBackground(Color.WHITE);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void loadTransactionsData() {
        clearTable();
        List<Transaction> transactions = transactionService.getAllTransactions();
        for (int i = 0; i < transactions.size(); i++) {
            Transaction t = transactions.get(i);
            addTransactionRow(t);
        }
    }

    private void clearTable() {
        tableModel.setRowCount(0);
        displayedTransactions.clear();
    }

    private void addTransactionRow(Transaction t) {
        displayedTransactions.add(t);
        tableModel.addRow(new Object[]{
                t.getTransactionId(),
                t.getAccountNumber(),
                t.getType(),
                String.format("%.2f", t.getAmount()),
                t.getDateTime(),
                t.getStatus()
        });
    }

    private void showSelectedTransactionDetails() {
        int row = transactionTable.getSelectedRow();
        if (row < 0 || row >= displayedTransactions.size()) {
            JOptionPane.showMessageDialog(this, "Please select a transaction row to view its details.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Transaction t = displayedTransactions.get(row);

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Transaction Details", true);
        dialog.setSize(480, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(12, 12));

        JPanel grid = new JPanel(new GridLayout(6, 2, 10, 12));
        grid.setBorder(BorderFactory.createEmptyBorder(20, 24, 8, 24));
        addDetailRow(grid, "Transaction ID:", t.getTransactionId());
        addDetailRow(grid, "Account No:", t.getAccountNumber());
        addDetailRow(grid, "Type:", t.getType());
        addDetailRow(grid, "Amount (Tk):", String.format("%.2f", t.getAmount()));
        addDetailRow(grid, "Date & Time:", t.getDateTime());
        addDetailRow(grid, "Status:", t.getStatus());

        JTextArea descArea = new JTextArea(t.getDescription() != null ? t.getDescription() : "-");
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setBackground(new Color(248, 250, 252));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(BorderFactory.createTitledBorder("Description"));
        descScroll.setPreferredSize(new Dimension(0, 90));

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.add(grid, BorderLayout.CENTER);
        JPanel descWrap = new JPanel(new BorderLayout());
        descWrap.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));
        descWrap.add(descScroll, BorderLayout.CENTER);
        center.add(descWrap, BorderLayout.SOUTH);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.add(createButton("Close", new Color(226, 232, 240), new Color(15, 23, 42), e -> dialog.dispose()));

        dialog.add(center, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void addDetailRow(JPanel grid, String label, String value) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(new Color(100, 116, 139));
        JLabel v = new JLabel(value != null ? value : "-");
        v.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        grid.add(l);
        grid.add(v);
    }

    private void applyFilter() {
        String query = filterField.getText().trim().toLowerCase();
        String selectedType = (String) typeFilterCombo.getSelectedItem();
        boolean checkType = selectedType != null && !selectedType.equals("All Types");

        clearTable();
        List<Transaction> all = transactionService.getAllTransactions();
        for (int i = 0; i < all.size(); i++) {
            Transaction t = all.get(i);
            boolean matchesQuery = query.isEmpty() ||
                    t.getTransactionId().toLowerCase().contains(query) ||
                    t.getAccountNumber().toLowerCase().contains(query) ||
                    (t.getDescription() != null && t.getDescription().toLowerCase().contains(query));

            boolean matchesType = !checkType || t.getType().equalsIgnoreCase(selectedType);

            if (matchesQuery && matchesType) {
                addTransactionRow(t);
            }
        }
    }

    private JButton createButton(String text, Color bg, Color fg, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 16, 36));
        btn.addActionListener(action);
        return btn;
    }
}
