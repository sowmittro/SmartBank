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

// Customer transfer screen
public class TransferPanel extends JPanel {
    private final Customer customer;
    private final BankService bankService;
    private final AuthService authService;
    private final AccountService accountService;
    private final Runnable onDataChanged;

    private JLabel balanceValueLabel;
    private JTextField receiverField;
    private JLabel receiverLookupStatus;
    private JTextField amountField;
    private JTextField noteField;
    private PaymentMethodPanel methodPanel;
    private JPanel internalRecipientBox;

    public TransferPanel(Customer customer, BankService bankService, AuthService authService, Runnable onDataChanged) {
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

        JLabel titleLabel = new JLabel("Transfer Funds");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(15, 23, 42));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descLabel = new JLabel("Send money to a SmartBank account, a bKash / Nagad number, or a card.");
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
        JLabel accTitle = new JLabel("From Account");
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
        JLabel balTitle = new JLabel("Available Balance");
        balTitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        balTitle.setForeground(new Color(100, 116, 139));
        balanceValueLabel = new JLabel("Tk 0.00");
        balanceValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        balanceValueLabel.setForeground(new Color(37, 99, 235));
        balPanel.add(balTitle);
        balPanel.add(Box.createVerticalStrut(3));
        balPanel.add(balanceValueLabel);

        infoBox.add(accPanel);
        infoBox.add(balPanel);

        JLabel receiverLabel = new JLabel("Recipient Account Number:");
        receiverLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        receiverLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel receiverInputRow = new JPanel(new BorderLayout(8, 0));
        receiverInputRow.setOpaque(false);
        receiverInputRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        receiverInputRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        receiverInputRow.setPreferredSize(new Dimension(500, 40));

        receiverField = new JTextField();
        receiverField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JButton verifyBtn = new JButton("Verify");
        verifyBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        verifyBtn.setBackground(new Color(226, 232, 240));
        verifyBtn.setForeground(new Color(15, 23, 42));
        verifyBtn.setFocusPainted(false);
        verifyBtn.setBorderPainted(false);
        verifyBtn.setOpaque(true);
        verifyBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        verifyBtn.addActionListener(e -> verifyReceiverAccount());

        receiverInputRow.add(receiverField, BorderLayout.CENTER);
        receiverInputRow.add(verifyBtn, BorderLayout.EAST);

        receiverLookupStatus = new JLabel("Enter a 10-digit account number and click Verify");
        receiverLookupStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        receiverLookupStatus.setForeground(new Color(100, 116, 139));
        receiverLookupStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        internalRecipientBox = new JPanel();
        internalRecipientBox.setOpaque(false);
        internalRecipientBox.setLayout(new BoxLayout(internalRecipientBox, BoxLayout.Y_AXIS));
        internalRecipientBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        internalRecipientBox.add(receiverLabel);
        internalRecipientBox.add(Box.createVerticalStrut(6));
        internalRecipientBox.add(receiverInputRow);
        internalRecipientBox.add(Box.createVerticalStrut(5));
        internalRecipientBox.add(receiverLookupStatus);

        methodPanel = new PaymentMethodPanel(PaymentMethodPanel.Mode.TRANSFER_RECIPIENT, method -> {
            internalRecipientBox.setVisible(method == PaymentMethod.BANK);
            internalRecipientBox.revalidate();
            internalRecipientBox.repaint();
        });

        JLabel amountLabel = new JLabel("Transfer Amount (Tk):");
        amountLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        amountLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        amountField = new JTextField();
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        amountField.setAlignmentX(Component.LEFT_ALIGNMENT);
        amountField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        amountField.setPreferredSize(new Dimension(500, 40));

        JLabel noteLabel = new JLabel("Purpose / Note:");
        noteLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        noteLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        noteField = new JTextField();
        noteField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        noteField.setAlignmentX(Component.LEFT_ALIGNMENT);
        noteField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        noteField.setPreferredSize(new Dimension(500, 40));

        JButton submitBtn = new JButton("Confirm Transfer");
        submitBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        submitBtn.setBackground(new Color(37, 99, 235));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.setBorderPainted(false);
        submitBtn.setOpaque(true);
        submitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        submitBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        submitBtn.setPreferredSize(new Dimension(500, 46));
        submitBtn.addActionListener(e -> handleTransfer());

        cardPanel.add(titleLabel);
        cardPanel.add(Box.createVerticalStrut(6));
        cardPanel.add(descLabel);
        cardPanel.add(Box.createVerticalStrut(20));
        cardPanel.add(infoBox);
        cardPanel.add(Box.createVerticalStrut(22));
        cardPanel.add(methodPanel);
        cardPanel.add(Box.createVerticalStrut(14));
        cardPanel.add(internalRecipientBox);
        cardPanel.add(Box.createVerticalStrut(16));
        cardPanel.add(amountLabel);
        cardPanel.add(Box.createVerticalStrut(6));
        cardPanel.add(amountField);
        cardPanel.add(Box.createVerticalStrut(16));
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

    // receiver before sending
    private void verifyReceiverAccount() {
        String receiverAcc = receiverField.getText().trim();
        if (receiverAcc.isEmpty()) {
            receiverLookupStatus.setText("Please enter an account number.");
            receiverLookupStatus.setForeground(new Color(220, 38, 38));
            return;
        }
        if (receiverAcc.equalsIgnoreCase(customer.getAccountNumber())) {
            receiverLookupStatus.setText("You cannot transfer to your own account!");
            receiverLookupStatus.setForeground(new Color(220, 38, 38));
            return;
        }
        Account receiver = accountService.getAccountByNumber(receiverAcc);
        if (receiver == null) {
            receiverLookupStatus.setText("Account not found in SmartBank records.");
            receiverLookupStatus.setForeground(new Color(220, 38, 38));
            return;
        }
        if (!receiver.isActive()) {
            receiverLookupStatus.setText("This account is " + receiver.getStatus() + " and cannot receive transfers.");
            receiverLookupStatus.setForeground(new Color(220, 38, 38));
            return;
        }
        Customer targetCust = accountService.getCustomerById(receiver.getCustomerId());
        String name = targetCust != null ? targetCust.getFullName() : "Verified Account Holder";
        receiverLookupStatus.setText("Verified: " + name + " (" + receiver.getAccountType() + ")");
        receiverLookupStatus.setForeground(new Color(22, 163, 74));
    }

    private void handleExternalTransfer() {
        String amountStr = amountField.getText().trim();
        String note = noteField.getText().trim();

        if (!InputValidator.isPositiveAmount(amountStr)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid transfer amount greater than Tk 0.00", "Invalid Amount", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double amount = Double.parseDouble(amountStr);

        PaymentDetails recipient = methodPanel.buildDetails();
        try {
            recipient.validateAsRecipient();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Recipient Details", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Account senderAccount = accountService.getAccountByNumber(customer.getAccountNumber());
        if (senderAccount != null && amount > senderAccount.getBalance()) {
            JOptionPane.showMessageDialog(this,
                    String.format("Insufficient funds!\nAvailable Balance: Tk %.2f\nTransfer Amount: Tk %.2f",
                            senderAccount.getBalance(), amount),
                    "Insufficient Balance", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                String.format("Confirm Transfer:\n\nSend to: %s\nAmount: Tk %.2f\nNote: %s\n\nProceed?",
                        recipient.maskedReference(), amount, note.isEmpty() ? "N/A" : note),
                "Confirm Fund Transfer",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        if (!PinPrompt.verify(this, customer, authService)) {
            return;
        }

        try {
            bankService.transferExternal(customer.getAccountNumber(), amount, recipient, note);
            JOptionPane.showMessageDialog(this,
                    String.format("Successfully sent Tk %.2f to %s!", amount, recipient.maskedReference()),
                    "Transfer Successful", JOptionPane.INFORMATION_MESSAGE);
            methodPanel.clearFields();
            amountField.setText("");
            noteField.setText("");
            refreshBalance();
            if (onDataChanged != null) onDataChanged.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Transfer Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Validate, verify PIN, then transfer the money
    private void handleTransfer() {
        if (methodPanel.getSelectedMethod() != PaymentMethod.BANK) {
            handleExternalTransfer();
            return;
        }

        String receiverAcc = receiverField.getText().trim();
        String amountStr = amountField.getText().trim();
        String note = noteField.getText().trim();

        if (receiverAcc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter recipient account number.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (receiverAcc.equalsIgnoreCase(customer.getAccountNumber())) {
            JOptionPane.showMessageDialog(this, "Cannot transfer money to the same account.", "Invalid Transfer", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!InputValidator.isPositiveAmount(amountStr)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid transfer amount greater than Tk 0.00", "Invalid Amount", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double amount = Double.parseDouble(amountStr);
        Account senderAccount = accountService.getAccountByNumber(customer.getAccountNumber());
        if (senderAccount != null && amount > senderAccount.getBalance()) {
            JOptionPane.showMessageDialog(this,
                    String.format("Insufficient funds!\nAvailable Balance: Tk %.2f\nTransfer Amount: Tk %.2f",
                            senderAccount.getBalance(), amount),
                    "Insufficient Balance", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Account receiverAccount = accountService.getAccountByNumber(receiverAcc);
        if (receiverAccount == null) {
            JOptionPane.showMessageDialog(this, "Recipient account not found: " + receiverAcc, "Invalid Recipient", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!receiverAccount.isActive()) {
            JOptionPane.showMessageDialog(this, "Recipient account is " + receiverAccount.getBlockedReason() + ".", "Transfer Rejected", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Customer targetCust = accountService.getCustomerById(receiverAccount.getCustomerId());
        String receiverName = targetCust != null ? targetCust.getFullName() : receiverAcc;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                String.format("Confirm Transfer:\n\nRecipient: %s\nAccount: %s\nAmount: Tk %.2f\nNote: %s\n\nProceed?",
                        receiverName, receiverAcc, amount, note.isEmpty() ? "N/A" : note),
                "Confirm Fund Transfer",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (!PinPrompt.verify(this, customer, authService)) {
                return;
            }
            try {
                boolean ok = bankService.transfer(customer.getAccountNumber(), receiverAcc, amount, note);
                if (ok) {
                    JOptionPane.showMessageDialog(this,
                            String.format("Successfully transferred Tk %.2f to %s!", amount, receiverName),
                            "Transfer Successful", JOptionPane.INFORMATION_MESSAGE);
                    receiverField.setText("");
                    amountField.setText("");
                    noteField.setText("");
                    receiverLookupStatus.setText("Enter a 10-digit account number and click Verify");
                    receiverLookupStatus.setForeground(new Color(100, 116, 139));
                    refreshBalance();
                    if (onDataChanged != null) onDataChanged.run();
                } else {
                    JOptionPane.showMessageDialog(this, "Transfer operation failed.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Transfer Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
