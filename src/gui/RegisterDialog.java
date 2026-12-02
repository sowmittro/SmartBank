package gui;

import gui.components.PinDisplayDialog;
import model.Customer;
import service.AuthService;

import javax.swing.*;
import java.awt.*;

// Self registration, pending until admin approval
public class RegisterDialog extends JDialog {
    private final AuthService authService;

    private JTextField nameField;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField addressField;
    private JComboBox<String> typeCombo;

    public RegisterDialog(Frame parent, AuthService authService) {
        super(parent, "Create New SmartBank Account", true);
        this.authService = authService;

        setSize(500, 640);
        setResizable(false);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        initComponents();
    }

    private void initComponents() {
        JPanel header = new JPanel();
        header.setBackground(new Color(15, 23, 42));
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(20, 28, 18, 28));

        JLabel title = new JLabel("Open an Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Your request will be verified by a bank admin before activation.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(148, 163, 184));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);
        add(header, BorderLayout.NORTH);

        nameField = new JTextField();
        usernameField = new JTextField();
        passwordField = new JPasswordField();
        confirmField = new JPasswordField();
        emailField = new JTextField();
        phoneField = new JTextField();
        addressField = new JTextField();
        typeCombo = new JComboBox<>(new String[]{"Savings", "Current", "Fixed Deposit"});

        JPanel form = new JPanel(new GridLayout(8, 2, 10, 14));
        form.setBorder(BorderFactory.createEmptyBorder(22, 28, 10, 28));
        form.setBackground(Color.WHITE);

        addRow(form, "Full Name:", nameField);
        addRow(form, "Username:", usernameField);
        addRow(form, "Password (min 4 chars):", passwordField);
        addRow(form, "Confirm Password:", confirmField);
        addRow(form, "Email Address:", emailField);
        addRow(form, "Phone Number:", phoneField);
        addRow(form, "Residential Address:", addressField);
        addRow(form, "Account Type:", typeCombo);

        add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnPanel.setBackground(new Color(248, 250, 252));

        JButton cancelBtn = createButton("Cancel", new Color(226, 232, 240), new Color(15, 23, 42));
        cancelBtn.addActionListener(e -> dispose());

        JButton submitBtn = createButton("Submit Request", new Color(16, 185, 129), Color.WHITE);
        submitBtn.addActionListener(e -> handleSubmit());

        btnPanel.add(cancelBtn);
        btnPanel.add(submitBtn);
        add(btnPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(submitBtn);
    }

    private void addRow(JPanel panel, String label, JComponent field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(71, 85, 105));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(lbl);
        panel.add(field);
    }

    private void handleSubmit() {
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Password and confirmation do not match.",
                    "Password Mismatch", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Customer customer = authService.registerPendingCustomer(
                    nameField.getText().trim(),
                    emailField.getText().trim(),
                    phoneField.getText().trim(),
                    addressField.getText().trim(),
                    usernameField.getText().trim(),
                    password,
                    (String) typeCombo.getSelectedItem()
            );

            PinDisplayDialog.show(this, "Your Transaction PIN", "Account Created - Your PIN", customer.getInitialPin());

            JOptionPane.showMessageDialog(this,
                    "Your account request has been submitted!\n\n"
                            + "Account Number: " + customer.getAccountNumber() + "\n"
                            + "Customer ID: " + customer.getUserId() + "\n\n"
                            + "Status: PENDING VERIFICATION\n"
                            + "Keep your 4-digit PIN safe - it is required for every transaction.\n"
                            + "You can sign in after a SmartBank admin approves your account.",
                    "Request Submitted", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 16, 36));
        return btn;
    }
}
