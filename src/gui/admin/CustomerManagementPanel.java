package gui.admin;

import gui.components.WrapLayout;

import model.Account;
import model.Customer;
import gui.components.PinDisplayDialog;
import model.User;
import service.AccountService;
import service.AuthService;
import util.InputValidator;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

// admin panel customer directory and credential reset
public class CustomerManagementPanel extends JPanel {
    private final AccountService accountService;
    private final AuthService authService;
    private final User currentUser;
    private JTable customerTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public CustomerManagementPanel(AccountService accountService) {
        this(accountService, null, null);
    }

    public CustomerManagementPanel(AccountService accountService, AuthService authService, User currentUser) {
        this.accountService = accountService;
        this.authService = authService;
        this.currentUser = currentUser;

        setLayout(new BorderLayout(16, 16));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        initComponents();
        loadCustomerData();
    }

    private void initComponents() {
        JPanel topBar = new JPanel();
        topBar.setOpaque(false);
        topBar.setLayout(new BoxLayout(topBar, BoxLayout.Y_AXIS));

        JPanel searchPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 4));
        searchPanel.setOpaque(false);
        searchPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel searchLabel = new JLabel("Search Customer:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setPreferredSize(new Dimension(200, 36));

        JButton searchBtn = createButton("Search", new Color(37, 99, 235), Color.WHITE, e -> filterCustomers());
        JButton resetBtn = createButton("Reset", new Color(226, 232, 240), new Color(15, 23, 42), e -> {
            searchField.setText("");
            loadCustomerData();
        });

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(resetBtn);

        JPanel actionGroup = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 4));
        actionGroup.setOpaque(false);
        actionGroup.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton viewDetailsBtn = createButton("View Details", new Color(16, 185, 129), Color.WHITE, e -> handleViewSelectedCustomerDetails());
        JButton editBtn = createButton("Edit Customer", new Color(79, 70, 229), Color.WHITE, e -> handleEditCustomer());
        JButton refreshBtn = createButton("Refresh", new Color(100, 116, 139), Color.WHITE, e -> loadCustomerData());

        actionGroup.add(viewDetailsBtn);
        actionGroup.add(editBtn);
        if (canResetCredentials()) {
            actionGroup.add(createButton("Reset PIN", new Color(245, 158, 11), Color.WHITE, e -> handleResetPin()));
            actionGroup.add(createButton("Reset Password", new Color(239, 68, 68), Color.WHITE, e -> handleResetPassword()));
        }
        actionGroup.add(refreshBtn);

        topBar.add(searchPanel);
        topBar.add(Box.createVerticalStrut(6));
        topBar.add(actionGroup);
        add(topBar, BorderLayout.NORTH);

        String[] columnNames = {"Customer ID", "Full Name", "Username", "Account Number", "Phone", "Action"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        customerTable = new JTable(tableModel);
        customerTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        customerTable.setRowHeight(38);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customerTable.setShowGrid(true);
        customerTable.setGridColor(new Color(241, 245, 249));
        customerTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        customerTable.getTableHeader().setBackground(new Color(241, 245, 249));
        customerTable.getTableHeader().setForeground(new Color(15, 23, 42));
        customerTable.getTableHeader().setPreferredSize(new Dimension(0, 40));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        customerTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        customerTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        customerTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        customerTable.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);

        customerTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                label.setForeground(new Color(37, 99, 235));
                label.setText("<html><u>View Details</u></html>");
                return label;
            }
        });

        customerTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = customerTable.rowAtPoint(e.getPoint());
                int col = customerTable.columnAtPoint(e.getPoint());
                if (row >= 0) {
                    if (col == 5 || e.getClickCount() == 2) {
                        String customerId = (String) tableModel.getValueAt(row, 0);
                        Customer customer = accountService.getCustomerById(customerId);
                        if (customer != null) {
                            showCustomerDetailsDialog(customer);
                        }
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(customerTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        scrollPane.getViewport().setBackground(Color.WHITE);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void loadCustomerData() {
        tableModel.setRowCount(0);
        List<Customer> customers = accountService.getAllCustomers();
        for (int i = 0; i < customers.size(); i++) {
            Customer c = customers.get(i);
            tableModel.addRow(new Object[]{
                    c.getUserId(),
                    c.getFullName(),
                    c.getUsername(),
                    c.getAccountNumber(),
                    c.getPhone(),
                    "View Details"
            });
        }
    }

    private void filterCustomers() {
        String q = searchField.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        List<Customer> customers = accountService.getAllCustomers();
        for (int i = 0; i < customers.size(); i++) {
            Customer c = customers.get(i);
            if (c.getFullName().toLowerCase().contains(q) ||
                c.getUsername().toLowerCase().contains(q) ||
                (c.getUserId() != null && c.getUserId().toLowerCase().contains(q)) ||
                (c.getAccountNumber() != null && c.getAccountNumber().toLowerCase().contains(q)) ||
                (c.getPhone() != null && c.getPhone().toLowerCase().contains(q)) ||
                (c.getEmail() != null && c.getEmail().toLowerCase().contains(q)) ||
                (c.getAddress() != null && c.getAddress().toLowerCase().contains(q))) {
                tableModel.addRow(new Object[]{
                        c.getUserId(),
                        c.getFullName(),
                        c.getUsername(),
                        c.getAccountNumber(),
                        c.getPhone(),
                        "View Details"
                });
            }
        }
    }

    private void handleViewSelectedCustomerDetails() {
        int selectedRow = customerTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a customer row to view details.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String customerId = (String) tableModel.getValueAt(selectedRow, 0);
        Customer customer = accountService.getCustomerById(customerId);
        if (customer != null) {
            showCustomerDetailsDialog(customer);
        }
    }

    private void showCustomerDetailsDialog(Customer customer) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Customer Profile & Details", true);
        dialog.setSize(640, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(16, 16));

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JLabel nameLabel = new JLabel(customer.getFullName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nameLabel.setForeground(new Color(15, 23, 42));

        JLabel idBadge = new JLabel("  Customer ID: " + customer.getUserId() + "  ");
        idBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        idBadge.setOpaque(true);
        idBadge.setBackground(new Color(238, 242, 255));
        idBadge.setForeground(new Color(67, 56, 202));
        idBadge.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));

        JPanel headerBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        headerBox.setOpaque(false);
        headerBox.add(nameLabel);
        headerBox.add(idBadge);

        Account account = accountService.getAccountByNumber(customer.getAccountNumber());
        String balanceStr = account != null ? String.format("Tk %.2f", account.getBalance()) : "N/A";
        String accType = account != null ? account.getAccountType() : "N/A";
        String status = account != null ? account.getStatus() : "ACTIVE";
        String created = account != null ? account.getCreatedAt() : "-";

        JPanel detailsGrid = new JPanel(new GridLayout(8, 2, 10, 10));
        detailsGrid.setOpaque(false);
        detailsGrid.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        addDetailItem(detailsGrid, "Username:", customer.getUsername());
        addDetailItem(detailsGrid, "Account Number:", customer.getAccountNumber());
        addDetailItem(detailsGrid, "Account Type:", accType);
        addDetailItem(detailsGrid, "Account Balance:", balanceStr);
        addDetailItem(detailsGrid, "Account Status:", status);
        addDetailItem(detailsGrid, "Phone Number:", customer.getPhone());
        addDetailItem(detailsGrid, "Email:", customer.getEmail());
        addDetailItem(detailsGrid, "Address:", customer.getAddress());

        contentPanel.add(headerBox);
        contentPanel.add(Box.createVerticalStrut(18));
        contentPanel.add(detailsGrid);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnPanel.setBackground(new Color(248, 250, 252));

        JButton editFromDetailsBtn = createButton("Edit Customer", new Color(79, 70, 229), Color.WHITE, e -> {
            dialog.dispose();
            showEditCustomerDialog(customer);
        });

        JButton closeBtn = createButton("Close", new Color(226, 232, 240), new Color(15, 23, 42), e -> dialog.dispose());

        if (canResetCredentials()) {
            btnPanel.add(createButton("Reset PIN", new Color(245, 158, 11), Color.WHITE, e -> resetPinFor(customer, dialog)));
            btnPanel.add(createButton("Reset Password", new Color(239, 68, 68), Color.WHITE, e -> resetPasswordFor(customer, dialog)));
        }
        btnPanel.add(editFromDetailsBtn);
        btnPanel.add(closeBtn);

        dialog.add(contentPanel, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void addDetailItem(JPanel panel, String label, String value) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(100, 116, 139));

        JLabel val = new JLabel(value != null && !value.isEmpty() ? value : "-");
        val.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        val.setForeground(new Color(15, 23, 42));

        panel.add(lbl);
        panel.add(val);
    }

    private void handleEditCustomer() {
        int selectedRow = customerTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a customer row to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String customerId = (String) tableModel.getValueAt(selectedRow, 0);
        Customer customer = accountService.getCustomerById(customerId);
        if (customer != null) {
            showEditCustomerDialog(customer);
        }
    }

    private void showEditCustomerDialog(Customer customer) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Update Customer Information", true);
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
                JOptionPane.showMessageDialog(dialog, "Customer details updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadCustomerData();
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

    private boolean canResetCredentials() {
        return authService != null && currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getRole());
    }

    private Customer selectedCustomer(String actionName) {
        int row = customerTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a customer row to " + actionName + ".",
                    "Selection Required", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return accountService.getCustomerById((String) tableModel.getValueAt(row, 0));
    }

    private void handleResetPin() {
        Customer customer = selectedCustomer("reset the PIN");
        if (customer != null) resetPinFor(customer, this);
    }

    private void handleResetPassword() {
        Customer customer = selectedCustomer("reset the password");
        if (customer != null) resetPasswordFor(customer, this);
    }

    private void resetPinFor(Customer customer, Component parent) {
        int confirm = JOptionPane.showConfirmDialog(parent,
                "Reset the transaction PIN of " + customer.getFullName() + " (" + customer.getUserId() + ")?\n"
                        + "A new random 4-digit PIN will be generated and the old PIN will stop working.",
                "Reset PIN", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            String newPin = authService.adminResetCustomerPin(currentUser, customer.getUserId());
            PinDisplayDialog.show(parent, "PIN Reset", "New PIN for " + customer.getFullName(), newPin);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Reset PIN Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetPasswordFor(Customer customer, Component parent) {
        JPasswordField newField = new JPasswordField();
        JPasswordField confirmField = new JPasswordField();
        Object[] message = {
                "Set a new login password for " + customer.getFullName() + " (" + customer.getUsername() + ")",
                "New password (min 4 characters):", newField,
                "Confirm new password:", confirmField
        };
        int option = JOptionPane.showConfirmDialog(parent, message, "Reset Password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) return;

        String newPwd = new String(newField.getPassword());
        String confirmPwd = new String(confirmField.getPassword());
        try {
            if (!InputValidator.isValidPassword(newPwd)) {
                throw new IllegalArgumentException("Password must be at least 4 characters long.");
            }
            if (!newPwd.equals(confirmPwd)) {
                throw new IllegalArgumentException("Passwords do not match.");
            }
            authService.adminResetCustomerPassword(currentUser, customer.getUserId(), newPwd);
            JOptionPane.showMessageDialog(parent,
                    "Password of " + customer.getFullName() + " has been reset.\nTell the customer the new password and ask them to change it from My Profile.",
                    "Password Reset", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Reset Password Error", JOptionPane.ERROR_MESSAGE);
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
