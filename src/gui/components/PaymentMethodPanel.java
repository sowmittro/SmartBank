package gui.components;

import model.PaymentDetails;
import model.PaymentMethod;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class PaymentMethodPanel extends JPanel {
    public enum Mode { DEPOSIT_SOURCE, TRANSFER_RECIPIENT }

    private static final Color BKASH_COLOR = new Color(226, 19, 110);
    private static final Color NAGAD_COLOR = new Color(237, 28, 36);
    private static final Color CARD_COLOR = new Color(37, 99, 235);
    private static final Color BANK_COLOR = new Color(15, 23, 42);

    private final Mode mode;
    private final CardLayout detailsLayout = new CardLayout();
    private final JPanel detailsPanel;
    private final Consumer<PaymentMethod> onMethodChanged;

    private PaymentMethod selected = PaymentMethod.BANK;

    private JLabel walletNumberLabel;
    private JTextField walletNumberField;
    private JPanel walletPinRow;
    private JPasswordField walletPinField;

    private JTextField cardNumberField;
    private JTextField cardHolderField;
    private JPanel cardExpiryCvvRow;
    private JTextField cardExpiryField;
    private JPasswordField cardCvvField;

    private final JLabel bankHint = new JLabel();

    public PaymentMethodPanel(Mode mode, Consumer<PaymentMethod> onMethodChanged) {
        this.mode = mode;
        this.onMethodChanged = onMethodChanged;

        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel(mode == Mode.DEPOSIT_SOURCE ? "Deposit Method:" : "Send To:");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(title);
        add(Box.createVerticalStrut(8));
        add(buildMethodButtons());
        add(Box.createVerticalStrut(10));

        detailsPanel = new JPanel(detailsLayout) {
            @Override
            public Dimension getPreferredSize() {
                Component[] cArray = getComponents();
                for (int i = 0; i < cArray.length; i++) {
                    Component c = cArray[i];
                    if (c.isVisible()) return c.getPreferredSize();
                }
                return super.getPreferredSize();
            }

            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        detailsPanel.setOpaque(false);
        detailsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailsPanel.add(buildBankCard(), "BANK");
        detailsPanel.add(buildWalletCard(), "WALLET");
        detailsPanel.add(buildCardCard(), "CARD");
        add(detailsPanel);

        showDetailsFor(PaymentMethod.BANK);
    }

    private JPanel buildMethodButtons() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        ButtonGroup group = new ButtonGroup();
        String bankText = mode == Mode.DEPOSIT_SOURCE ? "Cash / Direct" : "SmartBank Account";

        addMethodButton(row, group, bankText, PaymentMethod.BANK, BANK_COLOR, true);
        addMethodButton(row, group, "bKash", PaymentMethod.BKASH, BKASH_COLOR, false);
        addMethodButton(row, group, "Nagad", PaymentMethod.NAGAD, NAGAD_COLOR, false);
        addMethodButton(row, group, "Card", PaymentMethod.CARD, CARD_COLOR, false);
        return row;
    }

    private void addMethodButton(JPanel row, ButtonGroup group, String text, PaymentMethod method,
                                 Color accent, boolean selectedByDefault) {
        MethodToggle btn = new MethodToggle(text, accent);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(text.length() > 10 ? 160 : 86, 36));
        btn.setForeground(selectedByDefault ? Color.WHITE : new Color(51, 65, 85));
        btn.addItemListener(e -> btn.setForeground(btn.isSelected() ? Color.WHITE : new Color(51, 65, 85)));
        btn.addActionListener(e -> selectMethod(method));
        group.add(btn);
        row.add(btn);
        if (selectedByDefault) {
            btn.setSelected(true);
        }
    }

    private static class MethodToggle extends JToggleButton {
        private final Color accent;

        MethodToggle(String text, Color accent) {
            super(text);
            this.accent = accent;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean on = isSelected();
            g2.setColor(on ? accent : new Color(241, 245, 249));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.setColor(on ? accent : new Color(203, 213, 225));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private JPanel buildBankCard() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        bankHint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        bankHint.setForeground(new Color(100, 116, 139));
        bankHint.setText(mode == Mode.DEPOSIT_SOURCE
                ? "Add money directly to your SmartBank account."
                : "Send money to another SmartBank account number.");
        p.add(bankHint);
        return p;
    }

    private JPanel buildWalletCard() {
        JPanel p = verticalPanel();

        walletNumberLabel = new JLabel("bKash Number:");
        walletNumberField = new JTextField();
        p.add(labeledRow(walletNumberLabel, walletNumberField, "e.g. 01712345678"));

        JLabel pinLabel = new JLabel("Wallet PIN (not stored):");
        walletPinField = new JPasswordField();
        walletPinRow = labeledRow(pinLabel, walletPinField, null);
        p.add(Box.createVerticalStrut(10));
        p.add(walletPinRow);
        return p;
    }

    private JPanel buildCardCard() {
        JPanel p = verticalPanel();

        cardNumberField = new JTextField();
        p.add(labeledRow(new JLabel(mode == Mode.DEPOSIT_SOURCE ? "Card Number:" : "Recipient Card Number:"),
                cardNumberField, "16-digit debit / credit card number"));
        p.add(Box.createVerticalStrut(10));

        cardHolderField = new JTextField();
        p.add(labeledRow(new JLabel(mode == Mode.DEPOSIT_SOURCE ? "Cardholder Name:" : "Recipient Name:"),
                cardHolderField, null));

        cardExpiryCvvRow = new JPanel(new GridLayout(1, 2, 12, 0));
        cardExpiryCvvRow.setOpaque(false);
        cardExpiryCvvRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardExpiryField = new JTextField();
        cardCvvField = new JPasswordField();
        cardExpiryCvvRow.add(labeledRow(new JLabel("Expiry (MM/YY):"), cardExpiryField, null));
        cardExpiryCvvRow.add(labeledRow(new JLabel("CVV (not stored):"), cardCvvField, null));
        p.add(Box.createVerticalStrut(10));
        p.add(cardExpiryCvvRow);
        return p;
    }

    private JPanel verticalPanel() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private JPanel labeledRow(JLabel label, JTextField field, String placeholderHint) {
        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(new Color(71, 85, 105));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setPreferredSize(new Dimension(200, 38));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        if (placeholderHint != null) {
            field.setToolTipText(placeholderHint);
            label.setText(label.getText().replace(":", " (" + placeholderHint + "):"));
        }

        row.add(label);
        row.add(Box.createVerticalStrut(4));
        row.add(field);
        return row;
    }

    private void selectMethod(PaymentMethod method) {
        this.selected = method;
        showDetailsFor(method);
        if (onMethodChanged != null) {
            onMethodChanged.accept(method);
        }
    }

    private void showDetailsFor(PaymentMethod method) {
        boolean deposit = mode == Mode.DEPOSIT_SOURCE;
        switch (method) {
            case BKASH:
            case NAGAD:
                String name = method.getLabel();
                walletNumberLabel.setText(name + " Number (e.g. 01712345678):");
                walletPinRow.setVisible(deposit);
                detailsLayout.show(detailsPanel, "WALLET");
                break;
            case CARD:
                cardExpiryCvvRow.setVisible(deposit);
                detailsLayout.show(detailsPanel, "CARD");
                break;
            default:
                detailsLayout.show(detailsPanel, "BANK");
                break;
        }
        detailsPanel.revalidate();
        detailsPanel.repaint();
    }

    public PaymentMethod getSelectedMethod() {
        return selected;
    }

    public PaymentDetails buildDetails() {
        if (mode == Mode.DEPOSIT_SOURCE) {
            switch (selected) {
                case BKASH:
                case NAGAD:
                    return PaymentDetails.walletSource(selected, walletNumberField.getText(),
                            new String(walletPinField.getPassword()));
                case CARD:
                    return PaymentDetails.cardSource(cardNumberField.getText(), cardHolderField.getText(),
                            cardExpiryField.getText(), new String(cardCvvField.getPassword()));
                default:
                    return PaymentDetails.bank();
            }
        }
        switch (selected) {
            case BKASH:
            case NAGAD:
                return PaymentDetails.walletRecipient(selected, walletNumberField.getText());
            case CARD:
                return PaymentDetails.cardRecipient(cardNumberField.getText(), cardHolderField.getText());
            default:
                return null;
        }
    }

    public void clearFields() {
        walletNumberField.setText("");
        walletPinField.setText("");
        cardNumberField.setText("");
        cardHolderField.setText("");
        cardExpiryField.setText("");
        cardCvvField.setText("");
    }
}
