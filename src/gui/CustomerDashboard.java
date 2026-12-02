package gui;

import gui.components.HeaderPanel;
import gui.components.Sidebar;
import gui.customer.*;
import model.Customer;
import service.AuthService;
import service.BankService;

import javax.swing.*;
import java.awt.*;

// window for customers
public class CustomerDashboard extends JFrame {
    private final Customer customer;
    private final BankService bankService;
    private final AuthService authService;

    private HeaderPanel headerPanel;
    private Sidebar sidebar;
    private JPanel cardsPanel;
    private CardLayout cardLayout;

    private DashboardPanel dashboardPanel;
    private DepositPanel depositPanel;
    private WithdrawPanel withdrawPanel;
    private TransferPanel transferPanel;
    private TransactionHistoryPanel historyPanel;
    private ProfilePanel profilePanel;
    private KycPanel kycPanel;

    public CustomerDashboard(Customer customer, BankService bankService, AuthService authService) {
        this.customer = customer;
        this.bankService = bankService;
        this.authService = authService;

        setTitle("SmartBank - Customer Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setMinimumSize(new Dimension(980, 650));
        setLocationRelativeTo(null);

        initComponents();

        // KYC pending: customer must submit NID before using the account
        if (isKycLocked()) {
            switchCard("KYC");
        }
    }

    private void initComponents() {
        JPanel rootPanel = new JPanel(new BorderLayout());

        headerPanel = new HeaderPanel(
                "Welcome back, " + customer.getFullName(),
                "Account No: " + customer.getAccountNumber() + " | " + customer.getEmail(),
                customer
        );
        rootPanel.add(headerPanel, BorderLayout.NORTH);

        sidebar = new Sidebar("CUSTOMER PORTAL", customer, this::switchCard, this::handleLogout);
        sidebar.addMenuItem("Overview", "OVERVIEW");
        sidebar.addMenuItem("Deposit Money", "DEPOSIT");
        sidebar.addMenuItem("Withdraw Money", "WITHDRAW");
        sidebar.addMenuItem("Transfer Funds", "TRANSFER");
        sidebar.addMenuItem("Transaction History", "HISTORY");
        sidebar.addMenuItem("KYC Verification", "KYC");
        sidebar.addMenuItem("My Profile", "PROFILE");

        rootPanel.add(sidebar, BorderLayout.WEST);

        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);

        Runnable refreshAll = this::refreshAllCustomerViews;

        dashboardPanel = new DashboardPanel(customer, bankService, this::switchCard);
        depositPanel = new DepositPanel(customer, bankService, authService, refreshAll);
        withdrawPanel = new WithdrawPanel(customer, bankService, authService, refreshAll);
        transferPanel = new TransferPanel(customer, bankService, authService, refreshAll);
        historyPanel = new TransactionHistoryPanel(customer, bankService.getTransactionService());
        profilePanel = new ProfilePanel(customer, bankService.getAccountService(), authService, this::onProfileUpdated);
        kycPanel = new KycPanel(customer, bankService.getAccountService(), this::onKycSubmitted);

        cardsPanel.add(dashboardPanel, "OVERVIEW");
        cardsPanel.add(depositPanel, "DEPOSIT");
        cardsPanel.add(withdrawPanel, "WITHDRAW");
        cardsPanel.add(transferPanel, "TRANSFER");
        cardsPanel.add(historyPanel, "HISTORY");
        cardsPanel.add(kycPanel, "KYC");
        cardsPanel.add(profilePanel, "PROFILE");

        rootPanel.add(cardsPanel, BorderLayout.CENTER);

        setContentPane(rootPanel);
    }

    // selected panel and refresh data
    private void switchCard(String key) {
        if (isKycLocked() && !"KYC".equals(key)) {
            JOptionPane.showMessageDialog(this,
                    "Please submit your NID number for KYC to activate your account.",
                    "KYC Required", JOptionPane.INFORMATION_MESSAGE);
            key = "KYC";
        }
        cardLayout.show(cardsPanel, key);
        if (sidebar != null) {
            sidebar.setActiveItem(key);
        }

        switch (key) {
            case "OVERVIEW":
                headerPanel.setTitle("Welcome back, " + customer.getFullName());
                headerPanel.setSubtitle("Account No: " + customer.getAccountNumber() + " | " + customer.getEmail());
                dashboardPanel.refreshData();
                break;
            case "DEPOSIT":
                headerPanel.setTitle("Deposit Funds");
                headerPanel.setSubtitle("Direct electronic deposit into your active checking or savings balance");
                depositPanel.refreshBalance();
                break;
            case "WITHDRAW":
                headerPanel.setTitle("Withdraw Funds");
                headerPanel.setSubtitle("Request cash withdrawal from available account balance");
                withdrawPanel.refreshBalance();
                break;
            case "TRANSFER":
                headerPanel.setTitle("Transfer Money");
                headerPanel.setSubtitle("Send funds directly to other verified SmartBank accounts");
                transferPanel.refreshBalance();
                break;
            case "HISTORY":
                headerPanel.setTitle("Account Statement");
                headerPanel.setSubtitle("Detailed chronological statement of all account activities");
                historyPanel.loadHistoryData();
                break;
            case "KYC":
                headerPanel.setTitle("KYC Verification");
                headerPanel.setSubtitle("Submit your NID number to verify your identity");
                kycPanel.refresh();
                break;
            case "PROFILE":
                headerPanel.setTitle("Profile & Security");
                headerPanel.setSubtitle("Manage contact information and account security password");
                break;
        }
    }

    private void refreshAllCustomerViews() {
        dashboardPanel.refreshData();
        depositPanel.refreshBalance();
        withdrawPanel.refreshBalance();
        transferPanel.refreshBalance();
        historyPanel.loadHistoryData();
    }

    // account waits for KYC when the admin approved it but no NID was submitted yet
    private boolean isKycLocked() {
        model.Account account = bankService.getAccountService().getAccountByNumber(customer.getAccountNumber());
        return account != null && account.isKycRequired();
    }

    private void onKycSubmitted() {
        refreshAllCustomerViews();
        switchCard("OVERVIEW");
    }

    private void onProfileUpdated() {
        headerPanel.setTitle("Welcome back, " + customer.getFullName());
        headerPanel.setSubtitle("Account No: " + customer.getAccountNumber() + " | " + customer.getEmail());
    }

    private void handleLogout() {
        dispose();
        LoginFrame loginFrame = new LoginFrame(bankService, authService);
        loginFrame.setVisible(true);
    }
}
