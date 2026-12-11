package gui.admin;

import gui.components.WrapLayout;

import model.Staff;
import model.User;
import service.StaffService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// admin add, edit and disable staff
public class StaffManagementPanel extends JPanel {
    private static final String[] DESIGNATIONS = {
            "Bank Officer", "Teller", "Customer Service Officer", "Account Officer", "Branch Manager"
    };

    private final StaffService staffService;
    private final User currentUser;
    private JTable table;
    private DefaultTableModel tableModel;

    public StaffManagementPanel(StaffService staffService, User currentUser) {
        this.staffService = staffService;
        this.currentUser = currentUser;

        setLayout(new BorderLayout(16, 16));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        initComponents();
        loadStaffData();
    }

    private void initComponents() {
        JPanel actions = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 4));
        actions.setOpaque(false);
        actions.add(createButton("+ Add Staff", new Color(16, 185, 129), Color.WHITE, e -> showAddDialog()));
        actions.add(createButton("Edit Staff", new Color(79, 70, 229), Color.WHITE, e -> showEditDialog()));
        actions.add(createButton("Reset Password", new Color(245, 158, 11), Color.WHITE, e -> handleResetPassword()));
        actions.add(createButton("Activate / Deactivate", new Color(239, 68, 68), Color.WHITE, e -> handleToggleActive()));
        actions.add(createButton("Refresh", new Color(100, 116, 139), Color.WHITE, e -> loadStaffData()));
        add(actions, BorderLayout.NORTH);

        String[] columns = {"Staff ID", "Full Name", "Username", "Designation", "Email", "Phone", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(38);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(true);
        table.setGridColor(new Color(241, 245, 249));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.getTableHeader().setForeground(new Color(15, 23, 42));
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(center);
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, value, sel, focus, r, c);
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(getFont().deriveFont(Font.BOLD));
                setForeground("ACTIVE".equalsIgnoreCase(String.valueOf(value))
                        ? new Color(22, 163, 74) : new Color(220, 38, 38));
                return comp;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void loadStaffData() {
        tableModel.setRowCount(0);
        java.util.List<Staff> sList = staffService.getAllStaff();
        for (int i = 0; i < sList.size(); i++) {
            Staff s = sList.get(i);
            tableModel.addRow(new Object[]{
                    s.getUserId(),
                    s.getFullName(),
                    s.getUsername(),
                    s.getDesignation(),
                    s.getEmail(),
                    s.getPhone(),
                    s.isBlocked() ? "INACTIVE" : "ACTIVE"
            });
        }
    }

    private Staff getSelectedStaff(String message) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, message, "Selection Required", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        Staff staff = staffService.getStaffById((String) tableModel.getValueAt(row, 0));
        if (staff == null) {
            JOptionPane.showMessageDialog(this, "Staff record not found.", "Error", JOptionPane.ERROR_MESSAGE);
        }
        return staff;
    }

    private void showAddDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Staff", true);
        dialog.setSize(460, 440);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(16, 16));

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 14));
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JTextField nameField = new JTextField();
        JComboBox<String> designationCombo = new JComboBox<>(DESIGNATIONS);
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();

        form.add(new JLabel("Full Name:"));
        form.add(nameField);
        form.add(new JLabel("Designation:"));
        form.add(designationCombo);
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password (min 4 chars):"));
        form.add(passwordField);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton saveBtn = createButton("Create Staff", new Color(16, 185, 129), Color.WHITE, e -> {
            try {
                Staff staff = staffService.createStaff(currentUser,
                        nameField.getText().trim(),
                        emailField.getText().trim(),
                        phoneField.getText().trim(),
                        (String) designationCombo.getSelectedItem(),
                        usernameField.getText().trim(),
                        new String(passwordField.getPassword()));
                JOptionPane.showMessageDialog(dialog,
                        "Staff created successfully!\nStaff ID: " + staff.getUserId() + "\nUsername: " + staff.getUsername(),
                        "Staff Created", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadStaffData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Error Creating Staff", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnPanel.add(createButton("Cancel", new Color(226, 232, 240), new Color(15, 23, 42), e -> dialog.dispose()));
        btnPanel.add(saveBtn);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showEditDialog() {
        Staff staff = getSelectedStaff("Please select a staff member to edit.");
        if (staff == null) return;

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Staff", true);
        dialog.setSize(460, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(16, 16));

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 14));
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JTextField nameField = new JTextField(staff.getFullName());
        JComboBox<String> designationCombo = new JComboBox<>(DESIGNATIONS);
        designationCombo.setEditable(true);
        designationCombo.setSelectedItem(staff.getDesignation());
        JTextField emailField = new JTextField(staff.getEmail());
        JTextField phoneField = new JTextField(staff.getPhone());

        form.add(new JLabel("Full Name:"));
        form.add(nameField);
        form.add(new JLabel("Designation:"));
        form.add(designationCombo);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton saveBtn = createButton("Save Changes", new Color(79, 70, 229), Color.WHITE, e -> {
            try {
                staffService.updateStaff(currentUser, staff.getUserId(),
                        nameField.getText().trim(),
                        emailField.getText().trim(),
                        phoneField.getText().trim(),
                        String.valueOf(designationCombo.getSelectedItem()));
                JOptionPane.showMessageDialog(dialog, "Staff details updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadStaffData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Update Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnPanel.add(createButton("Cancel", new Color(226, 232, 240), new Color(15, 23, 42), e -> dialog.dispose()));
        btnPanel.add(saveBtn);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void handleResetPassword() {
        Staff staff = getSelectedStaff("Please select a staff member to reset the password.");
        if (staff == null) return;

        JPasswordField passwordField = new JPasswordField();
        Object[] message = {"New password for " + staff.getFullName() + " (min 4 chars):", passwordField};
        int confirm = JOptionPane.showConfirmDialog(this, message, "Reset Staff Password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (confirm != JOptionPane.OK_OPTION) return;

        try {
            staffService.resetPassword(currentUser, staff.getUserId(), new String(passwordField.getPassword()));
            JOptionPane.showMessageDialog(this, "Password reset successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Reset Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleToggleActive() {
        Staff staff = getSelectedStaff("Please select a staff member to activate or deactivate.");
        if (staff == null) return;

        boolean activating = staff.isBlocked();
        JTextField reasonField = new JTextField();
        Object[] message = {
                "Are you sure you want to " + (activating ? "ACTIVATE " : "DEACTIVATE ") + staff.getFullName() + "?\n" +
                        (activating ? "The staff member will be able to log in again."
                                    : "A deactivated staff member cannot log in."),
                "Reason (optional):",
                reasonField
        };
        int confirm = JOptionPane.showConfirmDialog(this, message,
                activating ? "Confirm Activation" : "Confirm Deactivation",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        boolean done = staffService.setStaffActive(currentUser, staff.getUserId(), activating, reasonField.getText().trim());
        if (done) {
            loadStaffData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update staff status.", "Error", JOptionPane.ERROR_MESSAGE);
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
