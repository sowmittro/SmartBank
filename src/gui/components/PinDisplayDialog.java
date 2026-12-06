package gui.components;

import javax.swing.*;
import java.awt.*;

// show a new generated pin
public class PinDisplayDialog extends JDialog {

    private PinDisplayDialog(Component parent, String windowTitle, String heading, String pin) {
        super(parent == null ? null : SwingUtilities.getWindowAncestor(parent), windowTitle,
                ModalityType.APPLICATION_MODAL);
        setSize(420, 360);
        setResizable(false);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JPanel header = new JPanel();
        header.setBackground(new Color(15, 23, 42));
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(18, 26, 16, 26));
        JLabel title = new JLabel(heading);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = new JLabel("This PIN is required for every transaction.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(148, 163, 184));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setBackground(Color.WHITE);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(24, 26, 10, 26));

        JLabel yourPin = new JLabel("Your 4-digit PIN");
        yourPin.setFont(new Font("Segoe UI", Font.BOLD, 12));
        yourPin.setForeground(new Color(100, 116, 139));
        yourPin.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel digits = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        digits.setOpaque(false);
        char[] cArray = pin.toCharArray();
        for (int i = 0; i < cArray.length; i++) {
            char c = cArray[i];
            JLabel d = new JLabel(String.valueOf(c), SwingConstants.CENTER);
            d.setFont(new Font("Segoe UI", Font.BOLD, 34));
            d.setForeground(new Color(37, 99, 235));
            d.setOpaque(true);
            d.setBackground(new Color(239, 246, 255));
            d.setBorder(BorderFactory.createLineBorder(new Color(191, 219, 254), 1, true));
            d.setPreferredSize(new Dimension(60, 72));
            digits.add(d);
        }
        digits.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel warn = new JLabel("<html><div style='text-align:center;width:330px'>"
                + "Memorize it and do not share it with anyone. It is shown only once and is stored "
                + "encrypted. If you forget it, use <b>My Profile &rarr; Forgot PIN</b> to get a new one."
                + "</div></html>");
        warn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        warn.setForeground(new Color(71, 85, 105));
        warn.setAlignmentX(Component.CENTER_ALIGNMENT);

        body.add(yourPin);
        body.add(Box.createVerticalStrut(12));
        body.add(digits);
        body.add(Box.createVerticalStrut(20));
        body.add(warn);
        add(body, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        btnPanel.setBackground(new Color(248, 250, 252));
        JButton ok = new JButton("I have noted my PIN");
        ok.setFont(new Font("Segoe UI", Font.BOLD, 13));
        ok.setBackground(new Color(16, 185, 129));
        ok.setForeground(Color.WHITE);
        ok.setFocusPainted(false);
        ok.setBorderPainted(false);
        ok.setOpaque(true);
        ok.setCursor(new Cursor(Cursor.HAND_CURSOR));
        ok.setPreferredSize(new Dimension(200, 38));
        ok.addActionListener(e -> dispose());
        btnPanel.add(ok);
        add(btnPanel, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(ok);
    }

    public static void show(Component parent, String windowTitle, String heading, String pin) {
        new PinDisplayDialog(parent, windowTitle, heading, pin).setVisible(true);
    }
}
