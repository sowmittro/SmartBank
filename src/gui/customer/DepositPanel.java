package gui.customer;

import gui.components.PaymentMethodPanel;
import model.Account;
import gui.components.PinPrompt;
import model.Customer;
import model.PaymentDetails;
import model.PaymentMethod;
import service.AccountService;
import service.AuthService;
import service.BankService;
import util.InputValidator;

import javax.swing.*;
import java.awt.*;

// customer deposit
public class DepositPanel extends JPanel {
    private final Customer customer;
    private final BankService bankService;
    private final AuthService authService;
    private final AccountService accountService;
    private final Runnable onDataChanged;

    private JLabel balanceValueLabel;
    private JTextField amountField;
    private JTextField noteField;
    private PaymentMethodPanel methodPanel;

    public DepositPanel(Customer customer, BankService bankService, AuthService authService, Runnable onDataChanged) {
        this.customer = customer;
        this.bankService = bankService;
        this.authService = authService;
        this.accountService = bankService.getAccountService();
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout());
        setBackground(new Color(248, 250, 252));

        initComponents();
        refreshBalance();
    }

    private void initComponents() {
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setBackground(new Color(248, 250, 252));

        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                BorderFactory.createEmptyBorder(32, 40, 32, 40)
        ));

        JLabel titleLabel = new JLabel("Deposit Money");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(15, 23, 42));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descLabel = new JLabel("Add money to your SmartBank account directly, or via bKash, Nagad or a card.");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descLabel.setForeground(new Color(100, 116, 139));
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel infoBox = new JPanel(new GridLayout(1, 2, 20, 0));
        infoBox.setBackground(new Color(241, 245, 249));
        infoBox.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        infoBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        infoBox.setPreferredSize(new Dimension(500, 72));

        JPanel accPanel = new JPanel();
        accPanel.setOpaque(false);
        accPanel.setLayout(new BoxLayout(accPanel, BoxLayout.Y_AXIS));
        JLabel accTitle = new JLabel("Account Number");
        accTitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        accTitle.setForeground(new Color(100, 116, 139));
        JLabel accValue = new JLabel(customer.getAccountNumber());
        accValue.setFont(new Font("Segoe UI", Font.BOLD, 14));
        accValue.setForeground(new Color(15, 23, 42));
        accPanel.add(accTitle);
        accPanel.add(Box.createVerticalStrut(3));
        accPanel.add(accValue);

        JPanel balPanel = new JPanel();
        balPanel.setOpaque(false);
        balPanel.setLayout(new BoxLayout(balPanel, BoxLayout.Y_AXIS));
        JLabel balTitle = new JLabel("Current Balance");
        balTitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        balTitle.setForeground(new Color(100, 116, 139));
        balanceValueLabel = new JLabel("Tk 0.00");
        balanceValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        balanceValueLabel.setForeground(new Color(22, 163, 74));
        balPanel.add(balTitle);
        balPanel.add(Box.createVerticalStrut(3));
        balPanel.add(balanceValueLabel);

        infoBox.add(accPanel);
        infoBox.add(balPanel);

        JLabel amountLabel = new JLabel("Deposit Amount (Tk):");
        amountLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        amountLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        amountField = new JTextField();
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        amountField.setAlignmentX(Component.LEFT_ALIGNMENT);
        amountField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        amountField.setPreferredSize(new Dimension(500, 40));

        JPanel chipsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        chipsPanel.setOpaque(false);
        chipsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        chipsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        chipsPanel.add(new JLabel("Quick Add:"));
        chipsPanel.add(createQuickButton("+ Tk 100", 100));
        chipsPanel.add(createQuickButton("+ Tk 500", 500));
        chipsPanel.add(createQuickButton("+ Tk 1,000", 1000));
        chipsPanel.add(createQuickButton("+ Tk 5,000", 5000));

        methodPanel = new PaymentMethodPanel(PaymentMethodPanel.Mode.DEPOSIT_SOURCE, null);

        JLabel noteLabel = new JLabel("Description / Note (Optional):");
        noteLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        noteLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        noteField = new JTextField();
        noteField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        noteField.setAlignmentX(Component.LEFT_ALIGNMENT);
        noteField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        noteField.setPreferredSize(new Dimension(500, 40));

        JButton submitBtn = new JButton("Confirm Deposit");
        submitBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        submitBtn.setBackground(new Color(16, 185, 129));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.setBorderPainted(false);
        submitBtn.setOpaque(true);
        submitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        submitBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        submitBtn.setPreferredSize(new Dimension(500, 46));
        submitBtn.addActionListener(e -> handleDeposit());

        cardPanel.add(titleLabel);
        cardPanel.add(Box.createVerticalStrut(6));
        cardPanel.add(descLabel);
        cardPanel.add(Box.createVerticalStrut(20));
        cardPanel.add(infoBox);
        cardPanel.add(Box.createVerticalStrut(22));
        cardPanel.add(amountLabel);
        cardPanel.add(Box.createVerticalStrut(6));
        cardPanel.add(amountField);
        cardPanel.add(Box.createVerticalStrut(8));
        cardPanel.add(chipsPanel);
        cardPanel.add(Box.createVerticalStrut(14));
        cardPanel.add(methodPanel);
        cardPanel.add(Box.createVerticalStrut(14));
        cardPanel.add(noteLabel);
        cardPanel.add(Box.createVerticalStrut(6));
        cardPanel.add(noteField);
        cardPanel.add(Box.createVerticalStrut(26));
        cardPanel.add(submitBtn);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(30, 30, 30, 30);
        outerPanel.add(cardPanel, gbc);

        JScrollPane scroll = new JScrollPane(outerPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(248, 250, 252));
        add(scroll, BorderLayout.CENTER);
    }

    public void refreshBalance() {
        Account account = accountService.getAccountByNumber(customer.getAccountNumber());
        if (account != null) {
            balanceValueLabel.setText(String.format("Tk %.2f", account.getBalance()));
        }
    }

    private void handleDeposit() {
        String amountStr = amountField.getText().trim();
        String note = noteField.getText().trim();

        if (!InputValidator.isPositiveAmount(amountStr)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid deposit amount greater than Tk 0.00", "Invalid Amount", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double amount = Double.parseDouble(amountStr);

        PaymentDetails source = methodPanel.buildDetails();
        try {
            source.validateAsSource();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Payment Details", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String viaText = source.getMethod() == PaymentMethod.BANK ? "" : "\nPaid via: " + source.maskedReference();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                String.format("Confirm deposit of Tk %.2f into Account %s?%s", amount, customer.getAccountNumber(), viaText),
                "Confirm Deposit",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (!PinPrompt.verify(this, customer, authService)) {
                return;
            }
            try {
                boolean ok = bankService.depositVia(customer.getAccountNumber(), amount, source, note);
                if (ok) {
                    JOptionPane.showMessageDialog(this, String.format("Successfully deposited Tk %.2f!", amount), "Deposit Complete", JOptionPane.INFORMATION_MESSAGE);
                    amountField.setText("");
                    noteField.setText("");
                    methodPanel.clearFields();
                    refreshBalance();
                    if (onDataChanged != null) onDataChanged.run();
                } else {
                    JOptionPane.showMessageDialog(this, "Deposit operation failed.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Deposit Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JButton createQuickButton(String text, double val) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setBackground(new Color(226, 232, 240));
        btn.setForeground(new Color(15, 23, 42));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            try {
                double current = amountField.getText().isEmpty() ? 0 : Double.parseDouble(amountField.getText().trim());
                amountField.setText(String.format("%.2f", current + val));
            } catch (Exception ignored) {
                amountField.setText(String.format("%.2f", val));
            }
        });
        return btn;
    }
}
