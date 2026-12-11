package gui.admin;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Account;
import model.Customer;
import model.User;
import service.AccountService;

// admin approve or reject new registration
public class PendingApprovalsPanel extends JPanel {
    private final AccountService accountService;
    private final User currentUser;
    private final Runnable onChanged;

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel countLabel;

    public PendingApprovalsPanel(AccountService accountService, User currentUser, Runnable onChanged) {
        this.accountService = accountService;
        this.currentUser = currentUser;
        this.onChanged = onChanged;

        setLayout(new BorderLayout(16, 16));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        initComponents();
        loadData();
    }

    private void initComponents() {
        JPanel topBar = new JPanel(new BorderLayout(12, 12));
        topBar.setOpaque(false);

        countLabel = new JLabel("0 requests waiting for verification");
        countLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        countLabel.setForeground(new Color(15, 23, 42));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(createButton("View Details", new Color(37, 99, 235), Color.WHITE, e -> handleViewDetails()));
        actions.add(createButton("Approve", new Color(16, 185, 129), Color.WHITE, e -> handleApprove()));
        actions.add(createButton("Reject", new Color(239, 68, 68), Color.WHITE, e -> handleReject()));
        actions.add(createButton("Refresh", new Color(100, 116, 139), Color.WHITE, e -> loadData()));

        topBar.add(countLabel, BorderLayout.WEST);
        topBar.add(actions, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        String[] columns = {"Account No", "Customer Name", "Username", "Account Type", "Phone", "Email", "Address", "Requested On"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(38);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(241, 245, 249));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.getTableHeader().setForeground(new Color(15, 23, 42));
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));

        int[] widths = {110, 140, 100, 100, 110, 200, 200, 150};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(center);
        table.getColumnModel().getColumn(3).setCellRenderer(center);
        table.getColumnModel().getColumn(7).setCellRenderer(center);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.rowAtPoint(e.getPoint()) >= 0) {
                    handleViewDetails();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        scroll.getViewport().setBackground(Color.WHITE);
        add(scroll, BorderLayout.CENTER);
    }

    public void loadData() {
        tableModel.setRowCount(0);
        List<Account> pending = accountService.getPendingAccounts();
        for (int i = 0; i < pending.size(); i++) {
            Account a = pending.get(i);
            Customer c = accountService.getCustomerById(a.getCustomerId());
            tableModel.addRow(new Object[]{
                    a.getAccountNumber(),
                    c != null ? c.getFullName() : "N/A",
                    c != null ? c.getUsername() : "-",
                    a.getAccountType(),
                    c != null ? c.getPhone() : "-",
                    c != null ? c.getEmail() : "-",
                    c != null ? c.getAddress() : "-",
                    a.getCreatedAt()
            });
        }
        countLabel.setText(pending.size() + " request(s) waiting for verification");
    }

    private String selectedAccountNumber(String actionName) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a request to " + actionName + ".",
                    "Selection Required", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return (String) tableModel.getValueAt(row, 0);
    }

    private void handleViewDetails() {
        String accountNumber = selectedAccountNumber("view");
        if (accountNumber == null) return;
        showDetailsDialog(accountNumber);
    }

    private void handleApprove() {
        String accountNumber = selectedAccountNumber("approve");
        if (accountNumber == null) return;
        approveAccount(accountNumber, (String) tableModel.getValueAt(table.getSelectedRow(), 1), this);
    }

    private void handleReject() {
        String accountNumber = selectedAccountNumber("reject");
        if (accountNumber == null) return;
        rejectAccount(accountNumber, (String) tableModel.getValueAt(table.getSelectedRow(), 1), this);
    }

    private boolean approveAccount(String accountNumber, String name, Component parent) {
        int confirm = JOptionPane.showConfirmDialog(parent,
                "Approve the account request of " + name + " (" + accountNumber + ")?\n"
                        + "The customer can sign in, then must submit KYC (NID) to activate the account.",
                "Approve Account", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return false;

        if (accountService.approveAccount(accountNumber, currentUser)) {
            JOptionPane.showMessageDialog(parent, "Account " + accountNumber + " approved. Waiting for the customer to submit KYC.",
                    "Account Approved", JOptionPane.INFORMATION_MESSAGE);
            loadData();
            if (onChanged != null) onChanged.run();
            return true;
        }
        JOptionPane.showMessageDialog(parent, "This request is no longer pending.",
                "Error", JOptionPane.ERROR_MESSAGE);
        loadData();
        return false;
    }

    private boolean rejectAccount(String accountNumber, String name, Component parent) {
        JTextField reasonField = new JTextField();
        Object[] message = {
                "Reject the account request of " + name + " (" + accountNumber + ")?",
                "Reason (optional):",
                reasonField
        };
        int confirm = JOptionPane.showConfirmDialog(parent, message, "Reject Account",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return false;

        if (accountService.rejectAccount(accountNumber, reasonField.getText().trim(), currentUser)) {
            JOptionPane.showMessageDialog(parent, "Account request " + accountNumber + " was rejected.",
                    "Account Rejected", JOptionPane.INFORMATION_MESSAGE);
            loadData();
            if (onChanged != null) onChanged.run();
            return true;
        }
        JOptionPane.showMessageDialog(parent, "This request is no longer pending.",
                "Error", JOptionPane.ERROR_MESSAGE);
        loadData();
        return false;
    }

    private void showDetailsDialog(String accountNumber) {
        Account account = accountService.getAccountByNumber(accountNumber);
        if (account == null) {
            JOptionPane.showMessageDialog(this, "Account not found.", "Error", JOptionPane.ERROR_MESSAGE);
            loadData();
            return;
        }
        Customer customer = accountService.getCustomerById(account.getCustomerId());
        String name = customer != null ? customer.getFullName() : "N/A";

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Account Request Details", true);
        dialog.setSize(520, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(16, 16));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nameLabel.setForeground(new Color(15, 23, 42));

        JLabel statusBadge = new JLabel("  " + account.getStatus() + "  ");
        statusBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusBadge.setOpaque(true);
        statusBadge.setBackground(new Color(254, 243, 199));
        statusBadge.setForeground(new Color(146, 64, 14));
        statusBadge.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(nameLabel);
        header.add(statusBadge);

        JPanel grid = new JPanel(new GridLayout(10, 2, 10, 10));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));

        addDetailItem(grid, "Customer ID:", customer != null ? customer.getUserId() : null);
        addDetailItem(grid, "Full Name:", name);
        addDetailItem(grid, "Username:", customer != null ? customer.getUsername() : null);
        addDetailItem(grid, "Account Number:", account.getAccountNumber());
        addDetailItem(grid, "Account Type:", account.getAccountType());
        addDetailItem(grid, "Account Status:", account.getStatus());
        addDetailItem(grid, "Phone Number:", customer != null ? customer.getPhone() : null);
        addDetailItem(grid, "Email Address:", customer != null ? customer.getEmail() : null);
        addDetailItem(grid, "Address:", customer != null ? customer.getAddress() : null);
        addDetailItem(grid, "Requested On:", account.getCreatedAt());

        content.add(header);
        content.add(Box.createVerticalStrut(18));
        content.add(grid);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.add(createButton("Approve", new Color(16, 185, 129), Color.WHITE, e -> {
            if (approveAccount(accountNumber, name, dialog)) dialog.dispose();
        }));
        btnPanel.add(createButton("Reject", new Color(239, 68, 68), Color.WHITE, e -> {
            if (rejectAccount(accountNumber, name, dialog)) dialog.dispose();
        }));
        btnPanel.add(createButton("Close", new Color(226, 232, 240), new Color(15, 23, 42), e -> dialog.dispose()));

        dialog.add(content, BorderLayout.CENTER);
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
