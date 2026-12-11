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

// admin review customer kyc(nid) submission
public class KycApprovalsPanel extends JPanel {
    private final AccountService accountService;
    private final User currentUser;
    private final Runnable onChanged;

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel countLabel;
    private JComboBox<String> statusFilter;

    public KycApprovalsPanel(AccountService accountService, User currentUser, Runnable onChanged) {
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

        countLabel = new JLabel("0 KYC request(s)");
        countLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        countLabel.setForeground(new Color(15, 23, 42));

        statusFilter = new JComboBox<>(new String[]{"PENDING", "VERIFIED", "REJECTED", "ALL"});
        statusFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        statusFilter.addActionListener(e -> loadData());

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        left.add(countLabel);
        left.add(statusFilter);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(createButton("View Details", new Color(37, 99, 235), Color.WHITE, e -> handleViewDetails()));
        actions.add(createButton("Approve KYC", new Color(16, 185, 129), Color.WHITE, e -> handleApprove()));
        actions.add(createButton("Reject KYC", new Color(239, 68, 68), Color.WHITE, e -> handleReject()));
        actions.add(createButton("Refresh", new Color(100, 116, 139), Color.WHITE, e -> loadData()));

        topBar.add(left, BorderLayout.WEST);
        topBar.add(actions, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        String[] columns = {"Customer ID", "Customer Name", "Account No", "NID Number", "KYC Status", "Submitted On"};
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

        int[] widths = {110, 170, 120, 170, 110, 160};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(center);
        table.getColumnModel().getColumn(2).setCellRenderer(center);
        table.getColumnModel().getColumn(3).setCellRenderer(center);
        table.getColumnModel().getColumn(5).setCellRenderer(center);
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                String v = String.valueOf(value);
                if (Customer.KYC_VERIFIED.equals(v)) {
                    setForeground(new Color(22, 163, 74));
                } else if (Customer.KYC_PENDING.equals(v)) {
                    setForeground(new Color(217, 119, 6));
                } else {
                    setForeground(new Color(220, 38, 38));
                }
                setFont(getFont().deriveFont(Font.BOLD));
                return c;
            }
        });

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
        String filter = (String) statusFilter.getSelectedItem();
        List<Customer> list = accountService.getCustomersByKycStatus(filter);
        for (int i = 0; i < list.size(); i++) {
            Customer c = list.get(i);
            tableModel.addRow(new Object[]{
                    c.getUserId(),
                    c.getFullName(),
                    c.getAccountNumber(),
                    c.getNidNumber(),
                    c.getKycStatus(),
                    c.getKycSubmittedAt()
            });
        }
        countLabel.setText(list.size() + " KYC request(s)");
    }

    private String selectedCustomerId(String actionName) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a KYC request to " + actionName + ".",
                    "Selection Required", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return (String) tableModel.getValueAt(row, 0);
    }

    private void handleViewDetails() {
        String customerId = selectedCustomerId("view");
        if (customerId == null) return;
        showDetailsDialog(customerId);
    }

    private void handleApprove() {
        String customerId = selectedCustomerId("approve");
        if (customerId == null) return;
        approveKyc(customerId, (String) tableModel.getValueAt(table.getSelectedRow(), 1), this);
    }

    private void handleReject() {
        String customerId = selectedCustomerId("reject");
        if (customerId == null) return;
        rejectKyc(customerId, (String) tableModel.getValueAt(table.getSelectedRow(), 1), this);
    }

    private boolean approveKyc(String customerId, String name, Component parent) {
        int confirm = JOptionPane.showConfirmDialog(parent,
                "Verify the KYC (NID) of " + name + "?",
                "Approve KYC", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return false;

        if (accountService.approveKyc(customerId, currentUser)) {
            JOptionPane.showMessageDialog(parent, "KYC of " + name + " is now VERIFIED.",
                    "KYC Approved", JOptionPane.INFORMATION_MESSAGE);
            loadData();
            if (onChanged != null) onChanged.run();
            return true;
        }
        JOptionPane.showMessageDialog(parent, "This KYC request is no longer pending.",
                "Error", JOptionPane.ERROR_MESSAGE);
        loadData();
        return false;
    }

    private boolean rejectKyc(String customerId, String name, Component parent) {
        JTextField reasonField = new JTextField();
        Object[] message = {
                "Reject the KYC of " + name + "?\nThe account will be locked until the customer submits KYC again.",
                "Reason:",
                reasonField
        };
        int confirm = JOptionPane.showConfirmDialog(parent, message, "Reject KYC",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return false;

        if (accountService.rejectKyc(customerId, reasonField.getText().trim(), currentUser)) {
            JOptionPane.showMessageDialog(parent, "KYC of " + name + " was rejected.",
                    "KYC Rejected", JOptionPane.INFORMATION_MESSAGE);
            loadData();
            if (onChanged != null) onChanged.run();
            return true;
        }
        JOptionPane.showMessageDialog(parent, "This KYC request is no longer pending.",
                "Error", JOptionPane.ERROR_MESSAGE);
        loadData();
        return false;
    }

    private void showDetailsDialog(String customerId) {
        Customer customer = accountService.getCustomerById(customerId);
        if (customer == null) {
            JOptionPane.showMessageDialog(this, "Customer not found.", "Error", JOptionPane.ERROR_MESSAGE);
            loadData();
            return;
        }
        Account account = accountService.getAccountByNumber(customer.getAccountNumber());
        String name = customer.getFullName();
        boolean pending = Customer.KYC_PENDING.equals(customer.getKycStatus());

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "KYC Details", true);
        dialog.setSize(520, 640);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(16, 16));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nameLabel.setForeground(new Color(15, 23, 42));

        JLabel statusBadge = new JLabel("  KYC " + customer.getKycStatus() + "  ");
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

        JPanel grid = new JPanel(new GridLayout(13, 2, 10, 10));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));

        addDetailItem(grid, "Customer ID:", customer.getUserId());
        addDetailItem(grid, "Full Name:", name);
        addDetailItem(grid, "Username:", customer.getUsername());
        addDetailItem(grid, "Phone Number:", customer.getPhone());
        addDetailItem(grid, "Email Address:", customer.getEmail());
        addDetailItem(grid, "Address:", customer.getAddress());
        addDetailItem(grid, "Account Number:", customer.getAccountNumber());
        addDetailItem(grid, "Account Status:", account != null ? account.getStatus() : null);
        addDetailItem(grid, "NID Number:", customer.getNidNumber());
        addDetailItem(grid, "KYC Status:", customer.getKycStatus());
        addDetailItem(grid, "Submitted On:", customer.getKycSubmittedAt());
        addDetailItem(grid, "Reviewed On:", customer.getKycReviewedAt());
        addDetailItem(grid, "Review Remark:", customer.getKycRemark());

        content.add(header);
        content.add(Box.createVerticalStrut(18));
        content.add(grid);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnPanel.setBackground(new Color(248, 250, 252));
        if (pending) {
            btnPanel.add(createButton("Approve KYC", new Color(16, 185, 129), Color.WHITE, e -> {
                if (approveKyc(customerId, name, dialog)) dialog.dispose();
            }));
            btnPanel.add(createButton("Reject KYC", new Color(239, 68, 68), Color.WHITE, e -> {
                if (rejectKyc(customerId, name, dialog)) dialog.dispose();
            }));
        }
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
