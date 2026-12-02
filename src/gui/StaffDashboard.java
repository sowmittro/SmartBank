package gui;

import gui.admin.AccountManagementPanel;
import gui.admin.AllTransactionsPanel;
import gui.admin.CustomerManagementPanel;
import gui.components.HeaderPanel;
import gui.components.Sidebar;
import gui.components.SummaryCard;
import model.Account;
import model.AuditLog;
import model.Customer;
import model.Staff;
import service.AccountService;
import service.AuthService;
import service.BankService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

// window for staff
public class StaffDashboard extends JFrame {
    private final Staff staff;
    private final BankService bankService;
    private final AuthService authService;
    private final AccountService accountService;

    private HeaderPanel headerPanel;
    private Sidebar sidebar;
    private JPanel cardsPanel;
    private CardLayout cardLayout;

    private AccountManagementPanel accountPanel;
    private CustomerManagementPanel customerPanel;
    private AllTransactionsPanel transactionPanel;

    private SummaryCard customerCard;
    private SummaryCard accountCard;
    private SummaryCard frozenCard;
    private SummaryCard blockedCard;
    private DefaultTableModel myActionsModel;

    public StaffDashboard(Staff staff, BankService bankService, AuthService authService) {
        this.staff = staff;
        this.bankService = bankService;
        this.authService = authService;
        this.accountService = bankService.getAccountService();

        setTitle("SmartBank - Staff Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setMinimumSize(new Dimension(1100, 650));
        setLocationRelativeTo(null);

        initComponents();
        refreshOverviewData();
    }

    private void initComponents() {
        JPanel rootPanel = new JPanel(new BorderLayout());

        headerPanel = new HeaderPanel("Staff Overview", "Your branch operations at a glance", staff);
        rootPanel.add(headerPanel, BorderLayout.NORTH);

        sidebar = new Sidebar("BANK STAFF", staff, this::switchCard, this::handleLogout);
        sidebar.addMenuItem("Overview", "OVERVIEW");
        sidebar.addMenuItem("Account Management", "ACCOUNTS");
        sidebar.addMenuItem("Customer Directory", "CUSTOMERS");
        sidebar.addMenuItem("All Transactions", "TRANSACTIONS");
        rootPanel.add(sidebar, BorderLayout.WEST);

        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);

        accountPanel = new AccountManagementPanel(bankService, authService, staff);
        customerPanel = new CustomerManagementPanel(accountService);
        transactionPanel = new AllTransactionsPanel(bankService.getTransactionService());

        cardsPanel.add(createOverviewPanel(), "OVERVIEW");
        cardsPanel.add(accountPanel, "ACCOUNTS");
        cardsPanel.add(customerPanel, "CUSTOMERS");
        cardsPanel.add(transactionPanel, "TRANSACTIONS");

        rootPanel.add(cardsPanel, BorderLayout.CENTER);
        setContentPane(rootPanel);
    }

    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 20));
        panel.setBackground(new Color(248, 250, 252));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel cardsGrid = new JPanel(new GridLayout(1, 4, 16, 16));
        cardsGrid.setOpaque(false);

        customerCard = new SummaryCard("TOTAL CUSTOMERS", "0", "Registered clients", new Color(37, 99, 235));
        accountCard = new SummaryCard("TOTAL ACCOUNTS", "0", "Active accounts", new Color(16, 185, 129));
        frozenCard = new SummaryCard("FROZEN ACCOUNTS", "0", "Transactions blocked", new Color(245, 158, 11));
        blockedCard = new SummaryCard("BLOCKED CUSTOMERS", "0", "Login blocked", new Color(239, 68, 68));

        cardsGrid.add(customerCard);
        cardsGrid.add(accountCard);
        cardsGrid.add(frozenCard);
        cardsGrid.add(blockedCard);
        panel.add(cardsGrid, BorderLayout.NORTH);

        JPanel section = new JPanel(new BorderLayout(0, 10));
        section.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel label = new JLabel("My Recent Actions");
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(new Color(15, 23, 42));

        JButton refreshBtn = new JButton("Refresh Overview");
        refreshBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        refreshBtn.setBackground(new Color(241, 245, 249));
        refreshBtn.setFocusPainted(false);
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshBtn.addActionListener(e -> refreshOverviewData());

        header.add(label, BorderLayout.WEST);
        header.add(refreshBtn, BorderLayout.EAST);

        String[] columns = {"Date & Time", "Action", "Account No", "Customer", "Details"};
        myActionsModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable table = new JTable(myActionsModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(36);
        table.setShowGrid(true);
        table.setGridColor(new Color(241, 245, 249));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(center);
        table.getColumnModel().getColumn(2).setCellRenderer(center);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        scrollPane.getViewport().setBackground(Color.WHITE);

        section.add(header, BorderLayout.NORTH);
        section.add(scrollPane, BorderLayout.CENTER);
        panel.add(section, BorderLayout.CENTER);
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
                headerPanel.setTitle("Staff Overview");
                headerPanel.setSubtitle("Your branch operations at a glance");
                refreshOverviewData();
                break;
            case "ACCOUNTS":
                headerPanel.setTitle("Account Management");
                headerPanel.setSubtitle("Open accounts, edit customers, freeze, block or close");
                accountPanel.loadAccountsData();
                break;
            case "CUSTOMERS":
                headerPanel.setTitle("Customer Directory");
                headerPanel.setSubtitle("Directory of all registered bank customers");
                customerPanel.loadCustomerData();
                break;
            case "TRANSACTIONS":
                headerPanel.setTitle("All Bank Transactions");
                headerPanel.setSubtitle("Ledger of all deposits, withdrawals, and transfers");
                transactionPanel.loadTransactionsData();
                break;
        }
    }

    private void refreshOverviewData() {
        List<Account> accounts = accountService.getAllAccounts();
        int active = 0;
        int frozen = 0;
        for (int i = 0; i < accounts.size(); i++) {
            Account a = accounts.get(i);
            if (a.isActive()) active++;
            if (a.isFrozen()) frozen++;
        }
        int blocked = 0;
        List<Customer> customers = accountService.getAllCustomers();
        for (int i = 0; i < customers.size(); i++) {
            Customer c = customers.get(i);
            if (c.isBlocked()) blocked++;
        }

        customerCard.setValue(String.valueOf(customers.size()));
        accountCard.setValue(String.valueOf(accounts.size()));
        accountCard.setSubtitle(active + " Active Accounts");
        frozenCard.setValue(String.valueOf(frozen));
        blockedCard.setValue(String.valueOf(blocked));

        myActionsModel.setRowCount(0);
        List<AuditLog> lList = accountService.getAuditService().getByUser(staff.getUserId(), 10);
        for (int i = 0; i < lList.size(); i++) {
            AuditLog l = lList.get(i);
            myActionsModel.addRow(new Object[]{
                    l.getDateTime(), l.getAction(), l.getAccountNumber(), l.getTargetName(), l.getDetails()
            });
        }
    }

    private void handleLogout() {
        dispose();
        LoginFrame loginFrame = new LoginFrame(bankService, authService);
        loginFrame.setVisible(true);
    }
}
