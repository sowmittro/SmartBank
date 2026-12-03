package gui.customer;

import gui.components.SummaryCard;
import model.Account;
import model.Customer;
import model.Transaction;
import service.AccountService;
import service.BankService;
import service.TransactionService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

// Customer home balance and recent transaction
public class DashboardPanel extends JPanel {
    private final Customer customer;
    private final BankService bankService;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final Consumer<String> navigationConsumer;

    private SummaryCard balanceCard;
    private SummaryCard accountNumCard;
    private SummaryCard typeCard;
    private SummaryCard statusCard;
    private JTable recentTable;
    private DefaultTableModel tableModel;

    public DashboardPanel(Customer customer, BankService bankService, Consumer<String> navigationConsumer) {
        this.customer = customer;
        this.bankService = bankService;
        this.accountService = bankService.getAccountService();
        this.transactionService = bankService.getTransactionService();
        this.navigationConsumer = navigationConsumer;

        setLayout(new BorderLayout(16, 20));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        initComponents();
        refreshData();
    }

    private void initComponents() {
        JPanel cardsGrid = new JPanel(new GridLayout(1, 4, 16, 16));
        cardsGrid.setOpaque(false);

        balanceCard = new SummaryCard("AVAILABLE BALANCE", "Tk 0.00", "Updated real-time", new Color(16, 185, 129));
        accountNumCard = new SummaryCard("ACCOUNT NUMBER", customer.getAccountNumber(), "Primary Account", new Color(37, 99, 235));
        typeCard = new SummaryCard("ACCOUNT TYPE", "Savings", "Active Tier", new Color(79, 70, 229));
        statusCard = new SummaryCard("ACCOUNT STATUS", "ACTIVE", "Operational", new Color(16, 185, 129));

        cardsGrid.add(balanceCard);
        cardsGrid.add(accountNumCard);
        cardsGrid.add(typeCard);
        cardsGrid.add(statusCard);

        JPanel quickActionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        quickActionsPanel.setBackground(Color.WHITE);
        quickActionsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));

        JLabel qaLabel = new JLabel("Quick Actions:");
        qaLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        qaLabel.setForeground(new Color(15, 23, 42));

        JButton depositBtn = createActionButton("Deposit Money", new Color(16, 185, 129), e -> {
            if (navigationConsumer != null) navigationConsumer.accept("DEPOSIT");
        });
        JButton withdrawBtn = createActionButton("Withdraw Money", new Color(245, 158, 11), e -> {
            if (navigationConsumer != null) navigationConsumer.accept("WITHDRAW");
        });
        JButton transferBtn = createActionButton("Transfer Funds", new Color(37, 99, 235), e -> {
            if (navigationConsumer != null) navigationConsumer.accept("TRANSFER");
        });
        JButton historyBtn = createActionButton("View Statement", new Color(79, 70, 229), e -> {
            if (navigationConsumer != null) navigationConsumer.accept("HISTORY");
        });

        quickActionsPanel.add(qaLabel);
        quickActionsPanel.add(depositBtn);
        quickActionsPanel.add(withdrawBtn);
        quickActionsPanel.add(transferBtn);
        quickActionsPanel.add(historyBtn);

        JPanel topContainer = new JPanel(new BorderLayout(0, 16));
        topContainer.setOpaque(false);
        topContainer.add(cardsGrid, BorderLayout.NORTH);
        topContainer.add(quickActionsPanel, BorderLayout.SOUTH);
        add(topContainer, BorderLayout.NORTH);

        JPanel activityPanel = new JPanel(new BorderLayout(0, 10));
        activityPanel.setOpaque(false);

        JPanel tableHeaderBar = new JPanel(new BorderLayout());
        tableHeaderBar.setOpaque(false);

        JLabel sectionTitle = new JLabel("Recent Transactions");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        sectionTitle.setForeground(new Color(15, 23, 42));

        JButton viewAllBtn = new JButton("View All History →");
        viewAllBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        viewAllBtn.setForeground(new Color(37, 99, 235));
        viewAllBtn.setContentAreaFilled(false);
        viewAllBtn.setBorderPainted(false);
        viewAllBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewAllBtn.addActionListener(e -> {
            if (navigationConsumer != null) navigationConsumer.accept("HISTORY");
        });

        tableHeaderBar.add(sectionTitle, BorderLayout.WEST);
        tableHeaderBar.add(viewAllBtn, BorderLayout.EAST);

        String[] columnNames = {"Txn ID", "Type", "Amount (Tk)", "Date & Time", "Description", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        recentTable = new JTable(tableModel);
        recentTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        recentTable.setRowHeight(36);
        recentTable.setShowGrid(true);
        recentTable.setGridColor(new Color(241, 245, 249));
        recentTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        recentTable.getTableHeader().setBackground(new Color(241, 245, 249));
        recentTable.getTableHeader().setPreferredSize(new Dimension(0, 36));

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        recentTable.getColumnModel().getColumn(0).setCellRenderer(center);
        recentTable.getColumnModel().getColumn(1).setCellRenderer(center);
        recentTable.getColumnModel().getColumn(3).setCellRenderer(center);

        recentTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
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

        JScrollPane scrollPane = new JScrollPane(recentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        scrollPane.getViewport().setBackground(Color.WHITE);

        activityPanel.add(tableHeaderBar, BorderLayout.NORTH);
        activityPanel.add(scrollPane, BorderLayout.CENTER);

        add(activityPanel, BorderLayout.CENTER);
    }

    public void refreshData() {
        Account account = accountService.getAccountByNumber(customer.getAccountNumber());
        if (account != null) {
            balanceCard.setValue(String.format("Tk %.2f", account.getBalance()));
            accountNumCard.setValue(account.getAccountNumber());
            typeCard.setValue(account.getAccountType());
            statusCard.setValue(account.getStatus());
            if (account.isActive()) {
                statusCard.setSubtitle("Operational");
            } else if (account.isFrozen()) {
                statusCard.setSubtitle("Frozen - contact bank");
            } else {
                statusCard.setSubtitle("Closed");
            }
        }

        tableModel.setRowCount(0);
        List<Transaction> transactions = transactionService.getTransactionsByAccount(customer.getAccountNumber());
        int limit = Math.min(5, transactions.size());
        for (int i = 0; i < limit; i++) {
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

    private JButton createActionButton(String text, Color bg, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 16, 34));
        btn.addActionListener(action);
        return btn;
    }
}
