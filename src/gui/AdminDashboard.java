package gui;

import gui.admin.AccountManagementPanel;
import gui.admin.AllTransactionsPanel;
import gui.admin.AuditLogPanel;
import gui.admin.StaffManagementPanel;
import gui.admin.CustomerManagementPanel;
import gui.admin.KycApprovalsPanel;
import gui.admin.PendingApprovalsPanel;
import gui.components.HeaderPanel;
import gui.components.Sidebar;
import gui.components.SummaryCard;
import model.Admin;
import model.Transaction;
import service.AuthService;
import service.BankService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

// window for administrator
public class AdminDashboard extends JFrame {
    private final Admin admin;
    private final BankService bankService;
    private final AuthService authService;

    private HeaderPanel headerPanel;
    private Sidebar sidebar;
    private JPanel cardsPanel;
    private CardLayout cardLayout;

    private JPanel overviewPanel;
    private AccountManagementPanel accountPanel;
    private CustomerManagementPanel customerPanel;
    private PendingApprovalsPanel pendingPanel;
    private KycApprovalsPanel kycPanel;
    private AllTransactionsPanel transactionPanel;
    private AuditLogPanel auditPanel;
    private StaffManagementPanel staffPanel;

    private SummaryCard balanceCard;
    private SummaryCard customerCard;
    private SummaryCard accountCard;
    private SummaryCard transactionCard;
    private DefaultTableModel recentTableModel;

    public AdminDashboard(Admin admin, BankService bankService, AuthService authService) {
        this.admin = admin;
        this.bankService = bankService;
        this.authService = authService;

        setTitle("SmartBank - Administrator Control Center");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setMinimumSize(new Dimension(1100, 650));
        setLocationRelativeTo(null);

        initComponents();
        refreshOverviewData();
    }

    private void initComponents() {
        JPanel rootPanel = new JPanel(new BorderLayout());

        headerPanel = new HeaderPanel("Dashboard Overview", "Centralized bank monitoring and operational metrics", admin);
        rootPanel.add(headerPanel, BorderLayout.NORTH);

        sidebar = new Sidebar("ADMINISTRATOR", admin, this::switchCard, this::handleLogout);
        sidebar.addMenuItem("Overview", "OVERVIEW");
        sidebar.addMenuItem("Pending Approvals", "PENDING");
        sidebar.addMenuItem("KYC Verification", "KYC");
        sidebar.addMenuItem("Account Management", "ACCOUNTS");
        sidebar.addMenuItem("Customer Directory", "CUSTOMERS");
        sidebar.addMenuItem("All Transactions", "TRANSACTIONS");
        sidebar.addMenuItem("Audit Log", "AUDIT");
        sidebar.addMenuItem("Manage Staff", "STAFF");

        rootPanel.add(sidebar, BorderLayout.WEST);

        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);

        overviewPanel = createOverviewPanel();
        pendingPanel = new PendingApprovalsPanel(bankService.getAccountService(), admin, this::refreshOverviewData);
        kycPanel = new KycApprovalsPanel(bankService.getAccountService(), admin, this::refreshOverviewData);
        accountPanel = new AccountManagementPanel(bankService, authService, admin);
        customerPanel = new CustomerManagementPanel(bankService.getAccountService(), authService, admin);
        transactionPanel = new AllTransactionsPanel(bankService.getTransactionService());
        auditPanel = new AuditLogPanel(bankService.getAccountService().getAuditService());
        staffPanel = new StaffManagementPanel(authService.getStaffService(), admin);

        cardsPanel.add(overviewPanel, "OVERVIEW");
        cardsPanel.add(pendingPanel, "PENDING");
        cardsPanel.add(kycPanel, "KYC");
        cardsPanel.add(accountPanel, "ACCOUNTS");
        cardsPanel.add(customerPanel, "CUSTOMERS");
        cardsPanel.add(transactionPanel, "TRANSACTIONS");
        cardsPanel.add(auditPanel, "AUDIT");
        cardsPanel.add(staffPanel, "STAFF");

        rootPanel.add(cardsPanel, BorderLayout.CENTER);

        setContentPane(rootPanel);
    }

    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 20));
        panel.setBackground(new Color(248, 250, 252));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel cardsGrid = new JPanel(new GridLayout(1, 4, 16, 16));
        cardsGrid.setOpaque(false);

        balanceCard = new SummaryCard("TOTAL BANK BALANCE", "Tk 0.00", "Across all accounts", new Color(16, 185, 129));
        customerCard = new SummaryCard("TOTAL CUSTOMERS", "0", "Registered clients", new Color(37, 99, 235));
        accountCard = new SummaryCard("TOTAL ACCOUNTS", "0", "Active, frozen & closed", new Color(79, 70, 229));
        transactionCard = new SummaryCard("TOTAL TRANSACTIONS", "0", "Audited records", new Color(245, 158, 11));

        cardsGrid.add(balanceCard);
        cardsGrid.add(customerCard);
        cardsGrid.add(accountCard);
        cardsGrid.add(transactionCard);

        panel.add(cardsGrid, BorderLayout.NORTH);

        JPanel recentActivityPanel = new JPanel(new BorderLayout(0, 10));
        recentActivityPanel.setOpaque(false);

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);

        JLabel label = new JLabel("Recent Bank Activity");
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(new Color(15, 23, 42));

        JButton refreshBtn = new JButton("Refresh Overview");
        refreshBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        refreshBtn.setBackground(new Color(241, 245, 249));
        refreshBtn.setFocusPainted(false);
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshBtn.addActionListener(e -> refreshOverviewData());

        tableHeader.add(label, BorderLayout.WEST);
        tableHeader.add(refreshBtn, BorderLayout.EAST);

        String[] columnNames = {"Txn ID", "Account No", "Type", "Amount (Tk)", "Date & Time", "Description", "Status"};
        recentTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable recentTable = new JTable(recentTableModel);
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
        recentTable.getColumnModel().getColumn(2).setCellRenderer(center);
        recentTable.getColumnModel().getColumn(4).setCellRenderer(center);

        recentTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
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

        recentActivityPanel.add(tableHeader, BorderLayout.NORTH);
        recentActivityPanel.add(scrollPane, BorderLayout.CENTER);

        panel.add(recentActivityPanel, BorderLayout.CENTER);

        return panel;
    }

    // selected panel and refresh data
    private void switchCard(String key) {
        cardLayout.show(cardsPanel, key);
        if (sidebar != null) {
            sidebar.setActiveItem(key);
        }

        switch (key) {
            case "OVERVIEW":
                headerPanel.setTitle("Dashboard Overview");
                headerPanel.setSubtitle("Centralized bank monitoring and operational metrics");
                refreshOverviewData();
                break;
            case "PENDING":
                headerPanel.setTitle("Pending Approvals");
                headerPanel.setSubtitle("Verify customers who registered themselves before their account goes live");
                pendingPanel.loadData();
                break;
            case "KYC":
                headerPanel.setTitle("KYC Verification");
                headerPanel.setSubtitle("Review customer NID submissions and verify or reject them");
                kycPanel.loadData();
                break;
            case "ACCOUNTS":
                headerPanel.setTitle("Account Management");
                headerPanel.setSubtitle("Open new accounts, edit records, and manage status");
                accountPanel.loadAccountsData();
                break;
            case "CUSTOMERS":
                headerPanel.setTitle("Customer Directory");
                headerPanel.setSubtitle("Directory of all registered bank customers");
                customerPanel.loadCustomerData();
                break;
            case "TRANSACTIONS":
                headerPanel.setTitle("All Bank Transactions");
                headerPanel.setSubtitle("Audited ledger of all deposits, withdrawals, and transfers");
                transactionPanel.loadTransactionsData();
                break;
            case "AUDIT":
                headerPanel.setTitle("Audit Log");
                headerPanel.setSubtitle("Customer blocks, account freezes and closures, and who performed them");
                auditPanel.loadData();
                break;
            case "STAFF":
                headerPanel.setTitle("Manage Staff");
                headerPanel.setSubtitle("Add staff, edit details, reset passwords and control access");
                staffPanel.loadStaffData();
                break;
        }
    }

    private void refreshOverviewData() {
        balanceCard.setValue(String.format("Tk %.2f", bankService.getTotalBankBalance()));
        customerCard.setValue(String.valueOf(bankService.getTotalCustomers()));
        accountCard.setValue(String.valueOf(bankService.getTotalAccounts()));
        accountCard.setSubtitle(bankService.getTotalActiveAccounts() + " Active Accounts");

        List<Transaction> allTxns = bankService.getTransactionService().getAllTransactions();
        transactionCard.setValue(String.valueOf(allTxns.size()));

        recentTableModel.setRowCount(0);
        List<Transaction> recent = bankService.getTransactionService().getRecentTransactions(10);
        for (int i = 0; i < recent.size(); i++) {
            Transaction t = recent.get(i);
            recentTableModel.addRow(new Object[]{
                    t.getTransactionId(),
                    t.getAccountNumber(),
                    t.getType(),
                    String.format("%.2f", t.getAmount()),
                    t.getDateTime(),
                    t.getDescription(),
                    t.getStatus()
            });
        }
    }

    private void handleLogout() {
        dispose();
        LoginFrame loginFrame = new LoginFrame(bankService, authService);
        loginFrame.setVisible(true);
    }
}
