package gui.admin;

import gui.components.WrapLayout;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Account;
import model.AuditLog;
import model.Customer;
import model.User;
import service.AccountService;
import service.AuthService;
import service.BankService;
import util.InputValidator;

// admin create, edit, freeze and close accounts
public class AccountManagementPanel extends JPanel {
    private final BankService bankService;
    private final AccountService accountService;
    private final AuthService authService;
    private final User currentUser;

    private JTable accountsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton freezeBtn;
    private JButton blockBtn;

    public AccountManagementPanel(BankService bankService, AuthService authService, User currentUser) {
        this.bankService = bankService;
        this.accountService = bankService.getAccountService();
        this.authService = authService;
        this.currentUser = currentUser;

        setLayout(new BorderLayout(16, 16));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        initComponents();
        loadAccountsData();
    }

    private void initComponents() {
        JPanel topBar = new JPanel();
        topBar.setOpaque(false);
        topBar.setLayout(new BoxLayout(topBar, BoxLayout.Y_AXIS));

        JPanel searchPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 4));
        searchPanel.setOpaque(false);
        searchPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setPreferredSize(new Dimension(220, 36));

        JButton searchBtn = createButton("Search", new Color(37, 99, 235), Color.WHITE, e -> filterAccounts());
        JButton resetBtn = createButton("Reset", new Color(226, 232, 240), new Color(15, 23, 42), e -> {
            searchField.setText("");
            loadAccountsData();
        });

        JButton refreshBtn = createButton("Refresh", new Color(100, 116, 139), Color.WHITE, e -> loadAccountsData());

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(resetBtn);
        searchPanel.add(refreshBtn);

        JPanel actionBtnGroup = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 4));
        actionBtnGroup.setOpaque(false);
        actionBtnGroup.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton createAccountBtn = createButton("+ New Account", new Color(16, 185, 129), Color.WHITE, e -> showCreateAccountDialog());
        JButton updateCustomerBtn = createButton("Edit Customer", new Color(79, 70, 229), Color.WHITE, e -> handleEditSelectedCustomer());
        freezeBtn = createButton("Unfreeze", new Color(245, 158, 11), Color.WHITE, e -> handleToggleFreezeSelectedAccount());
        blockBtn = createButton("Unblock", new Color(124, 58, 237), Color.WHITE, e -> handleToggleBlockSelectedCustomer());
        freezeBtn.setText("Freeze");
        blockBtn.setText("Block");
        JButton closeAccountBtn = createButton("Close Account", new Color(239, 68, 68), Color.WHITE, e -> handleCloseSelectedAccount());

        actionBtnGroup.add(createAccountBtn);
        actionBtnGroup.add(updateCustomerBtn);
        actionBtnGroup.add(freezeBtn);
        actionBtnGroup.add(blockBtn);
        actionBtnGroup.add(closeAccountBtn);

        topBar.add(searchPanel);
        topBar.add(Box.createVerticalStrut(10));
        topBar.add(actionBtnGroup);
        add(topBar, BorderLayout.NORTH);

        String[] columnNames = {"Account No", "Customer Name", "Account Type", "Balance (Tk)", "Status", "Login Access", "Created Date"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        accountsTable = new JTable(tableModel);
        accountsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        accountsTable.setRowHeight(38);
        accountsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        accountsTable.setShowGrid(true);
        accountsTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = accountsTable.getSelectedRow();
            boolean frozen = row >= 0 && "FROZEN".equalsIgnoreCase(String.valueOf(tableModel.getValueAt(row, 4)));
            boolean blocked = row >= 0 && "BLOCKED".equalsIgnoreCase(String.valueOf(tableModel.getValueAt(row, 5)));
            freezeBtn.setText(frozen ? "Unfreeze" : "Freeze");
            blockBtn.setText(blocked ? "Unblock" : "Block");
        });
        accountsTable.setGridColor(new Color(241, 245, 249));
        accountsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        accountsTable.getTableHeader().setBackground(new Color(241, 245, 249));
        accountsTable.getTableHeader().setForeground(new Color(15, 23, 42));
        accountsTable.getTableHeader().setPreferredSize(new Dimension(0, 40));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        accountsTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        accountsTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        accountsTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if ("ACTIVE".equalsIgnoreCase(String.valueOf(value))) {
                    setForeground(new Color(22, 163, 74));
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if ("FROZEN".equalsIgnoreCase(String.valueOf(value))
                        || "PENDING".equalsIgnoreCase(String.valueOf(value))
                        || "KYC_REQUIRED".equalsIgnoreCase(String.valueOf(value))) {
                    setForeground(new Color(217, 119, 6));
                    setFont(getFont().deriveFont(Font.BOLD));
                } else {
                    setForeground(new Color(220, 38, 38));
                    setFont(getFont().deriveFont(Font.BOLD));
                }
                return c;
            }
        });

        accountsTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if ("BLOCKED".equalsIgnoreCase(String.valueOf(value))) {
                    setForeground(new Color(220, 38, 38));
                } else {
                    setForeground(new Color(22, 163, 74));
                }
                setFont(getFont().deriveFont(Font.BOLD));
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(accountsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        scrollPane.getViewport().setBackground(Color.WHITE);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void loadAccountsData() {
        tableModel.setRowCount(0);
        List<Account> aList = accountService.getAllAccounts();
        for (int i = 0; i < aList.size(); i++) {
            Account a = aList.get(i);
            addAccountRow(a);
        }
    }

    private void filterAccounts() {
        String query = searchField.getText().trim();
        tableModel.setRowCount(0);
        List<Account> aList = accountService.searchAccounts(query);
        for (int i = 0; i < aList.size(); i++) {
            Account a = aList.get(i);
            addAccountRow(a);
        }
    }

    private void addAccountRow(Account a) {
        Customer c = accountService.getCustomerById(a.getCustomerId());
        String customerName = c != null ? c.getFullName() : "N/A";
        String access = (c != null && c.isBlocked()) ? "BLOCKED" : "ALLOWED";
        tableModel.addRow(new Object[]{
                a.getAccountNumber(),
                customerName,
                a.getAccountType(),
                String.format("%.2f", a.getBalance()),
                a.getStatus(),
                access,
                a.getCreatedAt()
        });
    }

    private void showCreateAccountDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Create New Customer Account", true);
        dialog.setSize(480, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(16, 16));

        JPanel formPanel = new JPanel(new GridLayout(8, 2, 10, 14));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JTextField nameField = new JTextField();
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField addressField = new JTextField();
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Savings", "Current", "Student"});
        JTextField depositField = new JTextField("500.00");

        formPanel.add(new JLabel("Full Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Username:"));
        formPanel.add(usernameField);
        formPanel.add(new JLabel("Password (min 4 char):"));
        formPanel.add(passwordField);
        formPanel.add(new JLabel("Email Address:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Phone Number:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Address:"));
        formPanel.add(addressField);
        formPanel.add(new JLabel("Account Type:"));
        formPanel.add(typeCombo);
        formPanel.add(new JLabel("Initial Deposit (Tk):"));
        formPanel.add(depositField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton saveBtn = createButton("Create Account", new Color(16, 185, 129), Color.WHITE, e -> {
            try {
                String name = nameField.getText().trim();
                String username = usernameField.getText().trim();
                String password = new String(passwordField.getPassword());
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();
                String address = addressField.getText().trim();
                String accountType = (String) typeCombo.getSelectedItem();
                double initialDeposit = InputValidator.parseAmount(depositField.getText().trim());

                Customer customer = authService.registerCustomer(
                        name, email, phone, address, username, password, accountType, initialDeposit
                );

                accountService.getAuditService().record(currentUser, AuditLog.ACCOUNT_CREATED,
                        customer.getAccountNumber(), customer.getFullName(),
                        "Opened " + accountType + " account with initial deposit Tk " + String.format("%.2f", initialDeposit));

                JOptionPane.showMessageDialog(dialog,
                        "Account successfully created!\nAccount Number: " + customer.getAccountNumber() +
                                "\nAssigned Customer ID: " + customer.getUserId(),
                        "Account Created", JOptionPane.INFORMATION_MESSAGE);
                gui.components.PinDisplayDialog.show(dialog, "Customer Transaction PIN",
                        "Account Created - Customer PIN", customer.getInitialPin());
                dialog.dispose();
                loadAccountsData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Error Creating Account", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelBtn = createButton("Cancel", new Color(226, 232, 240), new Color(15, 23, 42), e -> dialog.dispose());

        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void handleEditSelectedCustomer() {
        int selectedRow = accountsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an account row to edit its customer.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String accountNumber = (String) tableModel.getValueAt(selectedRow, 0);
        Account account = accountService.getAccountByNumber(accountNumber);
        if (account == null) return;

        Customer customer = accountService.getCustomerById(account.getCustomerId());
        if (customer == null) {
            JOptionPane.showMessageDialog(this, "Customer profile not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Update Customer Details", true);
        dialog.setSize(440, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(16, 16));

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 14));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JTextField nameField = new JTextField(customer.getFullName());
        JTextField emailField = new JTextField(customer.getEmail());
        JTextField phoneField = new JTextField(customer.getPhone());
        JTextField addressField = new JTextField(customer.getAddress());

        formPanel.add(new JLabel("Full Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Email Address:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Phone Number:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Address:"));
        formPanel.add(addressField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton saveBtn = createButton("Save Changes", new Color(79, 70, 229), Color.WHITE, e -> {
            try {
                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();
                String address = addressField.getText().trim();

                if (!InputValidator.isNotEmpty(name)) throw new IllegalArgumentException("Name cannot be empty.");
                if (!InputValidator.isValidEmail(email)) throw new IllegalArgumentException("Invalid email format.");
                if (!InputValidator.isValidPhone(phone)) throw new IllegalArgumentException("Invalid phone number.");

                accountService.updateCustomer(customer.getUserId(), name, email, phone, address);
                accountService.getAuditService().record(currentUser, AuditLog.CUSTOMER_UPDATED,
                        customer.getAccountNumber(), name, "Customer profile details updated");
                JOptionPane.showMessageDialog(dialog, "Customer details updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadAccountsData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Update Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelBtn = createButton("Cancel", new Color(226, 232, 240), new Color(15, 23, 42), e -> dialog.dispose());

        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void handleToggleFreezeSelectedAccount() {
        int selectedRow = accountsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an account to freeze or unfreeze.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String accountNumber = (String) tableModel.getValueAt(selectedRow, 0);
        String status = (String) tableModel.getValueAt(selectedRow, 4);

        if ("CLOSED".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "A closed account cannot be frozen or unfrozen.", "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if ("PENDING".equalsIgnoreCase(status) || "REJECTED".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this,
                    "This account is " + status + ". Use the 'Pending Approvals' page to approve or reject it.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if ("KYC_REQUIRED".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this,
                    "This account is waiting for the customer to submit KYC.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        boolean freezing = !"FROZEN".equalsIgnoreCase(status);
        String action = freezing ? "FREEZE" : "UNFREEZE";

        JTextField reasonField = new JTextField();
        Object[] message = {
                "Are you sure you want to " + action + " Account: " + accountNumber + "?\n" +
                        (freezing
                                ? "While frozen, no deposits, withdrawals, or transfers will be allowed."
                                : "The account will become ACTIVE and fully operational again."),
                "Reason (optional):",
                reasonField
        };

        int confirm = JOptionPane.showConfirmDialog(
                this,
                message,
                "Confirm Account " + (freezing ? "Freeze" : "Unfreeze"),
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            String reason = reasonField.getText().trim();
            boolean done = freezing
                    ? accountService.freezeAccount(accountNumber, reason, currentUser)
                    : accountService.unfreezeAccount(accountNumber, reason, currentUser);
            if (done) {
                JOptionPane.showMessageDialog(this,
                        "Account " + accountNumber + (freezing ? " frozen" : " unfrozen") + " successfully.",
                        freezing ? "Account Frozen" : "Account Unfrozen", JOptionPane.INFORMATION_MESSAGE);
                loadAccountsData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update account status.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleCloseSelectedAccount() {
        int selectedRow = accountsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an account to close.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String accountNumber = (String) tableModel.getValueAt(selectedRow, 0);
        String status = (String) tableModel.getValueAt(selectedRow, 4);

        if ("CLOSED".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "This account is already closed.", "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JTextField reasonField = new JTextField();
        Object[] message = {
                "Are you sure you want to CLOSE Account: " + accountNumber + "?\n" +
                        "Once closed, no deposits, withdrawals, or transfers will be allowed.",
                "Reason (optional):",
                reasonField
        };

        int confirm = JOptionPane.showConfirmDialog(
                this,
                message,
                "Confirm Account Closure",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            boolean closed = accountService.closeAccount(accountNumber, reasonField.getText().trim(), currentUser);
            if (closed) {
                JOptionPane.showMessageDialog(this, "Account " + accountNumber + " closed successfully.", "Account Closed", JOptionPane.INFORMATION_MESSAGE);
                loadAccountsData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to close account.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleToggleBlockSelectedCustomer() {
        int selectedRow = accountsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an account row to block or unblock its customer.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String accountNumber = (String) tableModel.getValueAt(selectedRow, 0);
        Account account = accountService.getAccountByNumber(accountNumber);
        if (account == null) return;

        Customer customer = accountService.getCustomerById(account.getCustomerId());
        if (customer == null) {
            JOptionPane.showMessageDialog(this, "Customer profile not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean blocking = !customer.isBlocked();
        String action = blocking ? "BLOCK" : "UNBLOCK";

        JTextField reasonField = new JTextField();
        Object[] message = {
                "Are you sure you want to " + action + " customer " + customer.getFullName() + " (" + accountNumber + ")?\n" +
                        (blocking
                                ? "A blocked customer will not be able to log in to SmartBank."
                                : "The customer will be able to log in again."),
                "Reason (optional):",
                reasonField
        };

        int confirm = JOptionPane.showConfirmDialog(
                this,
                message,
                "Confirm Customer " + (blocking ? "Block" : "Unblock"),
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            boolean done = accountService.setCustomerBlocked(customer.getUserId(), blocking, reasonField.getText().trim(), currentUser);
            if (done) {
                JOptionPane.showMessageDialog(this,
                        "Customer " + customer.getFullName() + (blocking ? " blocked" : " unblocked") + " successfully.",
                        blocking ? "Customer Blocked" : "Customer Unblocked", JOptionPane.INFORMATION_MESSAGE);
                loadAccountsData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update customer access.", "Error", JOptionPane.ERROR_MESSAGE);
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
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 8, 36));
        btn.addActionListener(action);
        return btn;
    }
}
