package gui.customer;

import gui.components.PinDisplayDialog;
import java.awt.*;
import javax.swing.*;
import model.Account;
import model.Customer;
import service.AccountService;
import service.AuthService;
import util.InputValidator;

// customer profile, password and pin setting
public class ProfilePanel extends JPanel {
    private final Customer customer;
    private final AccountService accountService;
    private final AuthService authService;
    private final Runnable onProfileUpdated;

    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField addressField;

    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;

    public ProfilePanel(Customer customer, AccountService accountService, AuthService authService, Runnable onProfileUpdated) {
        this.customer = customer;
        this.accountService = accountService;
        this.authService = authService;
        this.onProfileUpdated = onProfileUpdated;

        setLayout(new BorderLayout());
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        initComponents();
    }

    private void initComponents() {
        JPanel mainGrid = new JPanel(new GridLayout(1, 2, 24, 0));
        mainGrid.setOpaque(false);

        JPanel leftCard = new JPanel();
        leftCard.setLayout(new BoxLayout(leftCard, BoxLayout.Y_AXIS));
        leftCard.setBackground(Color.WHITE);
        leftCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                BorderFactory.createEmptyBorder(24, 28, 24, 28)
        ));

        JLabel leftTitle = new JLabel("Personal Information");
        leftTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        leftTitle.setForeground(new Color(15, 23, 42));

        JLabel leftSubtitle = new JLabel("View and modify your registered contact details.");
        leftSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        leftSubtitle.setForeground(new Color(100, 116, 139));

        Account account = accountService.getAccountByNumber(customer.getAccountNumber());
        String accType = account != null ? account.getAccountType() : "Savings";
        String status = account != null ? account.getStatus() : "ACTIVE";

        JPanel metaBox = new JPanel(new GridLayout(2, 2, 20, 14));
        metaBox.setBackground(new Color(241, 245, 249));
        metaBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));
        metaBox.setPreferredSize(new Dimension(Integer.MAX_VALUE, 115));
        metaBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));

        metaBox.add(createMetaItem("Customer ID", customer.getUserId(), new Color(15, 23, 42)));
        metaBox.add(createMetaItem("Account Number", customer.getAccountNumber(), new Color(15, 23, 42)));
        metaBox.add(createMetaItem("Account Type", accType, new Color(15, 23, 42)));
        metaBox.add(createMetaItem("Account Status", status, "ACTIVE".equalsIgnoreCase(status) ? new Color(22, 163, 74) : new Color(220, 38, 38)));

        nameField = new JTextField(customer.getFullName());
        emailField = new JTextField(customer.getEmail());
        phoneField = new JTextField(customer.getPhone());
        addressField = new JTextField(customer.getAddress());

        JButton updateInfoBtn = new JButton("Save Profile Changes");
        updateInfoBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        updateInfoBtn.setBackground(new Color(37, 99, 235));
        updateInfoBtn.setForeground(Color.WHITE);
        updateInfoBtn.setFocusPainted(false);
        updateInfoBtn.setBorderPainted(false);
        updateInfoBtn.setOpaque(true);
        updateInfoBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        updateInfoBtn.setPreferredSize(new Dimension(Integer.MAX_VALUE, 38));
        updateInfoBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        updateInfoBtn.addActionListener(e -> handleUpdateProfile());

        leftCard.add(leftTitle);
        leftCard.add(Box.createVerticalStrut(4));
        leftCard.add(leftSubtitle);
        leftCard.add(Box.createVerticalStrut(14));
        leftCard.add(metaBox);
        leftCard.add(Box.createVerticalStrut(16));
        leftCard.add(createFieldRow("Full Name:", nameField));
        leftCard.add(Box.createVerticalStrut(10));
        leftCard.add(createFieldRow("Email Address:", emailField));
        leftCard.add(Box.createVerticalStrut(10));
        leftCard.add(createFieldRow("Phone Number:", phoneField));
        leftCard.add(Box.createVerticalStrut(10));
        leftCard.add(createFieldRow("Address:", addressField));
        leftCard.add(Box.createVerticalStrut(20));
        leftCard.add(updateInfoBtn);

        JPanel rightCard = new JPanel();
        rightCard.setLayout(new BoxLayout(rightCard, BoxLayout.Y_AXIS));
        rightCard.setBackground(Color.WHITE);
        rightCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                BorderFactory.createEmptyBorder(24, 28, 24, 28)
        ));

        JLabel rightTitle = new JLabel("Security & Password");
        rightTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        rightTitle.setForeground(new Color(15, 23, 42));

        JLabel rightSubtitle = new JLabel("Update your password using secure PBKDF2 encryption.");
        rightSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        rightSubtitle.setForeground(new Color(100, 116, 139));

        currentPasswordField = new JPasswordField();
        newPasswordField = new JPasswordField();
        confirmPasswordField = new JPasswordField();

        JButton changePwdBtn = new JButton("Update Password");
        changePwdBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        changePwdBtn.setBackground(new Color(79, 70, 229));
        changePwdBtn.setForeground(Color.WHITE);
        changePwdBtn.setFocusPainted(false);
        changePwdBtn.setBorderPainted(false);
        changePwdBtn.setOpaque(true);
        changePwdBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        changePwdBtn.setPreferredSize(new Dimension(Integer.MAX_VALUE, 38));
        changePwdBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        changePwdBtn.addActionListener(e -> handleChangePassword());

        rightCard.add(rightTitle);
        rightCard.add(Box.createVerticalStrut(4));
        rightCard.add(rightSubtitle);
        rightCard.add(Box.createVerticalStrut(24));
        rightCard.add(createFieldRow("Current Password:", currentPasswordField));
        rightCard.add(Box.createVerticalStrut(14));
        rightCard.add(createFieldRow("New Password (min 4 char):", newPasswordField));
        rightCard.add(Box.createVerticalStrut(14));
        rightCard.add(createFieldRow("Confirm New Password:", confirmPasswordField));
        rightCard.add(Box.createVerticalStrut(24));
        rightCard.add(changePwdBtn);

        JSeparator pinSeparator = new JSeparator();
        pinSeparator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));

        JLabel pinTitle = new JLabel("Transaction PIN");
        pinTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        pinTitle.setForeground(new Color(15, 23, 42));

        JLabel pinSubtitle = new JLabel("A 4-digit PIN is required for every transaction.");
        pinSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        pinSubtitle.setForeground(new Color(100, 116, 139));

        JButton forgotPinBtn = new JButton("Forgot PIN?");
        forgotPinBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        forgotPinBtn.setBackground(new Color(245, 158, 11));
        forgotPinBtn.setForeground(Color.WHITE);
        forgotPinBtn.setFocusPainted(false);
        forgotPinBtn.setBorderPainted(false);
        forgotPinBtn.setOpaque(true);
        forgotPinBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotPinBtn.setPreferredSize(new Dimension(Integer.MAX_VALUE, 38));
        forgotPinBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        forgotPinBtn.addActionListener(e -> handleForgotPin());

        rightCard.add(Box.createVerticalStrut(22));
        rightCard.add(pinSeparator);
        rightCard.add(Box.createVerticalStrut(16));
        rightCard.add(pinTitle);
        rightCard.add(Box.createVerticalStrut(4));
        rightCard.add(pinSubtitle);
        rightCard.add(Box.createVerticalStrut(14));
        rightCard.add(forgotPinBtn);
        rightCard.add(Box.createVerticalGlue());

        mainGrid.add(leftCard);
        mainGrid.add(rightCard);

        add(mainGrid, BorderLayout.CENTER);
    }

    private JPanel createMetaItem(String title, String value, Color valueColor) {
        JPanel item = new JPanel();
        item.setOpaque(false);
        item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLbl.setForeground(new Color(100, 116, 139));

        JLabel valLbl = new JLabel(value != null && !value.isEmpty() ? value : "-");
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        valLbl.setForeground(valueColor != null ? valueColor : new Color(15, 23, 42));

        item.add(titleLbl);
        item.add(Box.createVerticalStrut(4));
        item.add(valLbl);
        return item;
    }

    private JPanel createFieldRow(String labelText, JComponent field) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(71, 85, 105));

        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        row.add(label);
        row.add(Box.createVerticalStrut(4));
        row.add(field);
        return row;
    }

    private void handleUpdateProfile() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();

        if (!InputValidator.isNotEmpty(name)) {
            JOptionPane.showMessageDialog(this, "Full name cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!InputValidator.isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!InputValidator.isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid phone number (11 digits).", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            boolean ok = accountService.updateCustomer(customer.getUserId(), name, email, phone, address);
            if (ok) {
                customer.setFullName(name);
                customer.setEmail(email);
                customer.setPhone(phone);
                customer.setAddress(address);
                JOptionPane.showMessageDialog(this, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                if (onProfileUpdated != null) onProfileUpdated.run();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update profile.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleForgotPin() {
        JPasswordField pwdField = new JPasswordField(18);
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(new JLabel("<html>Enter your account password to confirm it is you.<br>"
                + "A new 4-digit PIN will replace your old one.</html>"), BorderLayout.NORTH);
        panel.add(pwdField, BorderLayout.CENTER);
        pwdField.addAncestorListener(new javax.swing.event.AncestorListener() {
            @Override public void ancestorAdded(javax.swing.event.AncestorEvent e) {
                SwingUtilities.invokeLater(pwdField::requestFocusInWindow);
            }
            @Override public void ancestorRemoved(javax.swing.event.AncestorEvent e) { }
            @Override public void ancestorMoved(javax.swing.event.AncestorEvent e) { }
        });

        int result = JOptionPane.showConfirmDialog(this, panel, "Forgot PIN",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String newPin = authService.resetPin(customer.getUserId(), new String(pwdField.getPassword()));
            PinDisplayDialog.show(this, "Your New Transaction PIN", "New PIN Generated", newPin);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Forgot PIN", JOptionPane.ERROR_MESSAGE);
        }
    }

    // require the current password
    private void handleChangePassword() {
        String currentPwd = new String(currentPasswordField.getPassword());
        String newPwd = new String(newPasswordField.getPassword());
        String confirmPwd = new String(confirmPasswordField.getPassword());

        if (currentPwd.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your current password.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!InputValidator.isValidPassword(newPwd)) {
            JOptionPane.showMessageDialog(this, "New password must be at least 4 characters long.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!newPwd.equals(confirmPwd)) {
            JOptionPane.showMessageDialog(this, "New password and confirmation password do not match.", "Password Mismatch", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            boolean ok = authService.changePassword(customer.getUserId(), currentPwd, newPwd);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Password changed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                currentPasswordField.setText("");
                newPasswordField.setText("");
                confirmPasswordField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to change password.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Authentication Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
