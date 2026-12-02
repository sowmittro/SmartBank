package gui;

import model.Admin;
import model.Customer;
import model.Staff;
import model.User;
import service.AuthService;
import service.BankService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

// Login window open the dashboard for the user role
public class LoginFrame extends JFrame {
    private final BankService bankService;
    private final AuthService authService;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginBtn;
    private JButton registerBtn;
    private JButton forgotBtn;

    public LoginFrame(BankService bankService, AuthService authService) {
        this.bankService = bankService;
        this.authService = authService;

        setTitle("SmartBank");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 580);
        setResizable(false);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(new Color(248, 250, 252));

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(15, 23, 42));
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(36, 32, 32, 32));

        JLabel brandIcon = new JLabel("SMARTBANK");
        brandIcon.setFont(new Font("Segoe UI", Font.BOLD, 26));
        brandIcon.setForeground(Color.WHITE);
        brandIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel brandSubtitle = new JLabel("Banking Management System");
        brandSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        brandSubtitle.setForeground(new Color(148, 163, 184));
        brandSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(brandIcon);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(brandSubtitle);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel formContainer = new JPanel();
        formContainer.setOpaque(false);
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setBorder(BorderFactory.createEmptyBorder(28, 40, 24, 40));

        JLabel userLabel = new JLabel("Username or Account ID:");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        userLabel.setForeground(new Color(71, 85, 105));
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField = new JTextField();
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        passLabel.setForeground(new Color(71, 85, 105));
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        KeyAdapter enterListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleLogin();
                }
            }
        };
        usernameField.addKeyListener(enterListener);
        passwordField.addKeyListener(enterListener);

        loginBtn = new JButton("Sign In to Account");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setBackground(new Color(37, 99, 235));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setBorderPainted(false);
        loginBtn.setOpaque(true);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginBtn.setPreferredSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.addActionListener(e -> handleLogin());

        forgotBtn = new JButton("Forgot Password?");
        forgotBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        forgotBtn.setForeground(new Color(37, 99, 235));
        forgotBtn.setContentAreaFilled(false);
        forgotBtn.setBorderPainted(false);
        forgotBtn.setFocusPainted(false);
        forgotBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        forgotBtn.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Please contact your branch or call 1234 or 01234567890 for any inquiries.",
                "Forgot Password",
                JOptionPane.INFORMATION_MESSAGE));

        registerBtn = new JButton("Create New Account");
        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        registerBtn.setBackground(Color.WHITE);
        registerBtn.setForeground(new Color(37, 99, 235));
        registerBtn.setFocusPainted(false);
        registerBtn.setOpaque(true);
        registerBtn.setBorder(BorderFactory.createLineBorder(new Color(37, 99, 235), 1, true));
        registerBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerBtn.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        registerBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerBtn.addActionListener(e -> new RegisterDialog(this, authService).setVisible(true));

        formContainer.add(userLabel);
        formContainer.add(Box.createVerticalStrut(6));
        formContainer.add(usernameField);
        formContainer.add(Box.createVerticalStrut(14));
        formContainer.add(passLabel);
        formContainer.add(Box.createVerticalStrut(6));
        formContainer.add(passwordField);
        formContainer.add(Box.createVerticalStrut(20));
        formContainer.add(loginBtn);
        formContainer.add(Box.createVerticalStrut(6));
        formContainer.add(forgotBtn);
        formContainer.add(Box.createVerticalStrut(14));
        formContainer.add(registerBtn);

        mainPanel.add(formContainer, BorderLayout.CENTER);

        setContentPane(mainPanel);
    }

    // Validate input, authenticate, then open the right dashboard
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both username and password.",
                    "Required Fields",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        User user;
        try {
            user = authService.login(username, password);
        } catch (IllegalStateException blockedEx) {
            JOptionPane.showMessageDialog(this,
                    blockedEx.getMessage(),
                    "Login Not Allowed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (user == null) {
            JOptionPane.showMessageDialog(this,
                    "Invalid username or password. Please try again.",
                    "Authentication Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        dispose();

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            AdminDashboard adminDash = new AdminDashboard((Admin) user, bankService, authService);
            adminDash.setVisible(true);
        } else if ("STAFF".equalsIgnoreCase(user.getRole())) {
            StaffDashboard staffDash = new StaffDashboard((Staff) user, bankService, authService);
            staffDash.setVisible(true);
        } else if ("CUSTOMER".equalsIgnoreCase(user.getRole())) {
            CustomerDashboard custDash = new CustomerDashboard((Customer) user, bankService, authService);
            custDash.setVisible(true);
        }
    }
}
