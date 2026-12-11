package gui.customer;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Customer;
import model.Transaction;
import service.TransactionService;

// customer statement
public class TransactionHistoryPanel extends JPanel {
    private final Customer customer;
    private final TransactionService transactionService;

    private JTable historyTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> typeFilterCombo;

    public TransactionHistoryPanel(Customer customer, TransactionService transactionService) {
        this.customer = customer;
        this.transactionService = transactionService;

        setLayout(new BorderLayout(16, 16));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        initComponents();
        loadHistoryData();
    }

    private void initComponents() {
        JPanel topBar = new JPanel(new BorderLayout(12, 12));
        topBar.setOpaque(false);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterPanel.setOpaque(false);

        JLabel filterLabel = new JLabel("Filter Statement:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        searchField = new JTextField(16);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setPreferredSize(new Dimension(160, 36));

        typeFilterCombo = new JComboBox<>(new String[]{"All Types", "DEPOSIT", "WITHDRAW", "TRANSFER_IN", "TRANSFER_OUT"});
        typeFilterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        typeFilterCombo.setPreferredSize(new Dimension(140, 36));

        JButton applyBtn = createButton("Filter", new Color(37, 99, 235), Color.WHITE, e -> applyFilter());
        JButton resetBtn = createButton("Reset", new Color(226, 232, 240), new Color(15, 23, 42), e -> {
            searchField.setText("");
            typeFilterCombo.setSelectedIndex(0);
            loadHistoryData();
        });

        filterPanel.add(filterLabel);
        filterPanel.add(searchField);
        filterPanel.add(typeFilterCombo);
        filterPanel.add(applyBtn);
        filterPanel.add(resetBtn);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);

        JButton refreshBtn = createButton("Refresh", new Color(100, 116, 139), Color.WHITE, e -> loadHistoryData());
        rightPanel.add(refreshBtn);

        topBar.add(filterPanel, BorderLayout.WEST);
        topBar.add(rightPanel, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        String[] columnNames = {"Txn ID", "Type", "Amount (Tk)", "Date & Time", "Description", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(tableModel);
        historyTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        historyTable.setRowHeight(38);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyTable.setShowGrid(true);
        historyTable.setGridColor(new Color(241, 245, 249));
        historyTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        historyTable.getTableHeader().setBackground(new Color(241, 245, 249));
        historyTable.getTableHeader().setForeground(new Color(15, 23, 42));
        historyTable.getTableHeader().setPreferredSize(new Dimension(0, 40));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        historyTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        historyTable.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        historyTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        historyTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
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

        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        scrollPane.getViewport().setBackground(Color.WHITE);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void loadHistoryData() {
        tableModel.setRowCount(0);
        List<Transaction> transactions = transactionService.getTransactionsByAccount(customer.getAccountNumber());
        for (int i = 0; i < transactions.size(); i++) {
            Transaction t = transactions.get(i);
            tableModel.addRow(new Object[]{
                    t.getTransactionId(),
                    t.getType(),
                    String.format("%.2f", t.getAmount()),
                    t.getDateTime(),
                    t.getDescription(),
                    t.getStatus()
            });
        }
    }

    private void applyFilter() {
        String query = searchField.getText().trim().toLowerCase();
        String selectedType = (String) typeFilterCombo.getSelectedItem();
        boolean checkType = selectedType != null && !selectedType.equals("All Types");

        tableModel.setRowCount(0);
        List<Transaction> list = transactionService.getTransactionsByAccount(customer.getAccountNumber());
        for (int i = 0; i < list.size(); i++) {
            Transaction t = list.get(i);
            boolean matchesQuery = query.isEmpty() ||
                    t.getTransactionId().toLowerCase().contains(query) ||
                    (t.getDescription() != null && t.getDescription().toLowerCase().contains(query));

            boolean matchesType = !checkType || t.getType().equalsIgnoreCase(selectedType);

            if (matchesQuery && matchesType) {
                tableModel.addRow(new Object[]{
                        t.getTransactionId(),
                        t.getType(),
                        String.format("%.2f", t.getAmount()),
                        t.getDateTime(),
                        t.getDescription(),
                        t.getStatus()
                });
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
