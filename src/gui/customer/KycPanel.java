package gui.customer;

import model.Customer;
import service.AccountService;

import javax.swing.*;
import java.awt.*;

// submit nid number and see verification status
public class KycPanel extends JPanel {
    private final Customer customer;
    private final AccountService accountService;
    private final Runnable onSubmitted;

    private JLabel statusBadge;
    private JLabel messageLabel;
    private JLabel remarkLabel;
    private JLabel submittedLabel;
    private JTextField nidField;
    private JButton submitBtn;

    public KycPanel(Customer customer, AccountService accountService, Runnable onSubmitted) {
        this.customer = customer;
        this.accountService = accountService;
        this.onSubmitted = onSubmitted;

        setLayout(new BorderLayout());
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        initComponents();
        refresh();
    }

    private void initComponents() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                BorderFactory.createEmptyBorder(24, 28, 24, 28)));

        JLabel title = new JLabel("KYC Verification");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(15, 23, 42));

        statusBadge = new JLabel();
        statusBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusBadge.setOpaque(true);
        statusBadge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleRow.add(title);
        titleRow.add(statusBadge);

        messageLabel = new JLabel();
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        messageLabel.setForeground(new Color(71, 85, 105));
        messageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        remarkLabel = new JLabel();
        remarkLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        remarkLabel.setForeground(new Color(220, 38, 38));
        remarkLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        submittedLabel = new JLabel();
        submittedLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        submittedLabel.setForeground(new Color(100, 116, 139));
        submittedLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nidLabel = new JLabel("NID Number");
        nidLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nidLabel.setForeground(new Color(100, 116, 139));
        nidLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        nidField = new JTextField();
        nidField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        nidField.setMaximumSize(new Dimension(360, 38));
        nidField.setPreferredSize(new Dimension(360, 38));
        nidField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hint = new JLabel("10, 13 or 17 digit National ID number");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hint.setForeground(new Color(148, 163, 184));
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        submitBtn = new JButton("Submit KYC");
        submitBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        submitBtn.setBackground(new Color(37, 99, 235));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.setBorderPainted(false);
        submitBtn.setOpaque(true);
        submitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        submitBtn.setMaximumSize(new Dimension(160, 40));
        submitBtn.addActionListener(e -> handleSubmit());

        card.add(titleRow);
        card.add(Box.createVerticalStrut(10));
        card.add(messageLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(remarkLabel);
        card.add(Box.createVerticalStrut(20));
        card.add(nidLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(nidField);
        card.add(Box.createVerticalStrut(4));
        card.add(hint);
        card.add(Box.createVerticalStrut(16));
        card.add(submitBtn);
        card.add(Box.createVerticalStrut(16));
        card.add(submittedLabel);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(card, BorderLayout.NORTH);
        add(wrapper, BorderLayout.CENTER);
    }

    // customer current kyc status
    public void refresh() {
        String status = customer.getKycStatus();
        boolean canSubmit = Customer.KYC_NOT_SUBMITTED.equals(status) || Customer.KYC_REJECTED.equals(status);

        statusBadge.setText(statusText(status));
        if (Customer.KYC_VERIFIED.equals(status)) {
            statusBadge.setBackground(new Color(220, 252, 231));
            statusBadge.setForeground(new Color(22, 101, 52));
            messageLabel.setText("Your KYC has been verified by SmartBank.");
        } else if (Customer.KYC_PENDING.equals(status)) {
            statusBadge.setBackground(new Color(254, 243, 199));
            statusBadge.setForeground(new Color(146, 64, 14));
            messageLabel.setText("Your KYC is submitted and waiting for admin review. Your account is active.");
        } else if (Customer.KYC_REJECTED.equals(status)) {
            statusBadge.setBackground(new Color(254, 226, 226));
            statusBadge.setForeground(new Color(153, 27, 27));
            messageLabel.setText("Your KYC was rejected. Please submit the correct NID number again.");
        } else {
            statusBadge.setBackground(new Color(226, 232, 240));
            statusBadge.setForeground(new Color(51, 65, 85));
            messageLabel.setText("Submit your NID number to complete KYC and activate your account.");
        }

        String remark = customer.getKycRemark();
        if (Customer.KYC_REJECTED.equals(status) && remark != null && !remark.isEmpty()) {
            remarkLabel.setText("Reason: " + remark);
        } else {
            remarkLabel.setText(" ");
        }

        if (canSubmit) {
            nidField.setText("");
            nidField.setEnabled(true);
        } else {
            nidField.setText(maskNid(customer.getNidNumber()));
            nidField.setEnabled(false);
        }
        submitBtn.setVisible(canSubmit);

        String submitted = customer.getKycSubmittedAt();
        submittedLabel.setText(submitted != null && !Customer.KYC_NOT_SUBMITTED.equals(status)
                ? "Submitted on: " + submitted : " ");
    }

    private void handleSubmit() {
        String nid = nidField.getText().trim();
        if (nid.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your NID number.",
                    "Required Field", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Submit NID " + nid + " for KYC verification?",
                "Confirm KYC", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            accountService.submitKyc(customer, nid);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "KYC Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this,
                "KYC submitted. Your account is now active.\nSmartBank will review your KYC details.",
                "KYC Submitted", JOptionPane.INFORMATION_MESSAGE);
        refresh();
        if (onSubmitted != null) {
            onSubmitted.run();
        }
    }

    private String statusText(String status) {
        if (Customer.KYC_VERIFIED.equals(status)) return "VERIFIED";
        if (Customer.KYC_PENDING.equals(status)) return "UNDER REVIEW";
        if (Customer.KYC_REJECTED.equals(status)) return "REJECTED";
        return "NOT SUBMITTED";
    }

    // show only the last 4 digits to the customer
    private String maskNid(String nid) {
        if (nid == null || nid.length() <= 4) {
            return nid == null ? "" : nid;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nid.length() - 4; i++) {
            sb.append('*');
        }
        sb.append(nid.substring(nid.length() - 4));
        return sb.toString();
    }
}
