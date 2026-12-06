package gui.components;

import java.awt.*;
import javax.swing.*;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import model.Customer;
import service.AuthService;
import util.PinUtil;

public final class PinPrompt {
    private static final int MAX_ATTEMPTS = 3;

    private PinPrompt() {
    }

    public static boolean verify(Component parent, Customer customer, AuthService authService) {
        if (!authService.hasPin(customer.getUserId())) {
            JOptionPane.showMessageDialog(parent,
                    "You do not have a transaction PIN yet.\n"
                            + "Open My Profile and use \"Forgot PIN?\" to generate one.",
                    "PIN Required", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            String pin = askPin(parent, attempt == 1 ? null
                    : "Incorrect PIN. Attempt " + attempt + " of " + MAX_ATTEMPTS + ".");
            if (pin == null) {
                return false;
            }
            if (authService.verifyPin(customer.getUserId(), pin)) {
                return true;
            }
        }
        JOptionPane.showMessageDialog(parent,
                "Too many incorrect PIN attempts. The transaction was cancelled.\n"
                        + "If you forgot your PIN, use \"Forgot PIN?\" in My Profile.",
                "Transaction Cancelled", JOptionPane.ERROR_MESSAGE);
        return false;
    }

    private static String askPin(Component parent, String errorText) {
        JPasswordField field = new JPasswordField(8);
        field.setFont(new Font("Segoe UI", Font.BOLD, 22));
        field.setHorizontalAlignment(SwingConstants.CENTER);
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DigitsOnlyFilter(PinUtil.PIN_LENGTH));
        field.addAncestorListener(new AncestorListener() {
            @Override public void ancestorAdded(AncestorEvent e) {
                SwingUtilities.invokeLater(field::requestFocusInWindow);
            }
            @Override public void ancestorRemoved(AncestorEvent e) { }
            @Override public void ancestorMoved(AncestorEvent e) { }
        });

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel label = new JLabel("Enter your 4-digit transaction PIN to authorize:");
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(label);
        if (errorText != null) {
            panel.add(Box.createVerticalStrut(6));
            JLabel err = new JLabel(errorText);
            err.setForeground(new Color(220, 38, 38));
            err.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(err);
        }
        panel.add(Box.createVerticalStrut(10));
        panel.add(field);

        int result = JOptionPane.showConfirmDialog(parent, panel, "Transaction PIN",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return null;
        }
        return new String(field.getPassword());
    }

    private static class DigitsOnlyFilter extends DocumentFilter {
        private final int maxLength;

        DigitsOnlyFilter(int maxLength) {
            this.maxLength = maxLength;
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            if (text == null) {
                super.replace(fb, offset, length, text, attrs);
                return;
            }
            String digits = text.replaceAll("[^0-9]", "");
            int room = maxLength - (fb.getDocument().getLength() - length);
            if (room <= 0) return;
            if (digits.length() > room) digits = digits.substring(0, room);
            super.replace(fb, offset, length, digits, attrs);
        }

        @Override
        public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
                throws BadLocationException {
            replace(fb, offset, 0, text, attr);
        }
    }
}
