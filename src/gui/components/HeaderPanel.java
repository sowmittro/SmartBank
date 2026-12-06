package gui.components;

import model.User;
import util.DateUtil;

import javax.swing.*;
import java.awt.*;

public class HeaderPanel extends JPanel {
    private final JLabel titleLabel;
    private final JLabel subtitleLabel;

    public HeaderPanel(String title, String subtitle, User user) {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(18, 28, 18, 28)
        ));

        JPanel leftPanel = new JPanel();
        leftPanel.setOpaque(false);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));

        titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(15, 23, 42));

        subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(100, 116, 139));

        leftPanel.add(titleLabel);
        leftPanel.add(Box.createVerticalStrut(2));
        leftPanel.add(subtitleLabel);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setOpaque(false);

        if (user != null) {
            JPanel userBadge = new JPanel();
            userBadge.setLayout(new BoxLayout(userBadge, BoxLayout.Y_AXIS));
            userBadge.setOpaque(false);

            JLabel nameLabel = new JLabel(user.getFullName() != null ? user.getFullName() : user.getUsername());
            nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
            nameLabel.setForeground(new Color(15, 23, 42));
            nameLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

            JLabel roleBadge = new JLabel("  " + user.getRoleDisplayName() + "  ");
            roleBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
            roleBadge.setOpaque(true);
            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                roleBadge.setBackground(new Color(238, 242, 255));
                roleBadge.setForeground(new Color(67, 56, 202));
            } else {
                roleBadge.setBackground(new Color(240, 253, 244));
                roleBadge.setForeground(new Color(21, 128, 61));
            }
            roleBadge.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
            roleBadge.setAlignmentX(Component.RIGHT_ALIGNMENT);

            userBadge.add(nameLabel);
            userBadge.add(Box.createVerticalStrut(2));
            userBadge.add(roleBadge);

            rightPanel.add(userBadge);
        }
        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.EAST);
    }

    public void setTitle(String title) {
        titleLabel.setText(title);
    }

    public void setSubtitle(String subtitle) {
        subtitleLabel.setText(subtitle);
    }
}
