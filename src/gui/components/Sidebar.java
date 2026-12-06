package gui.components;

import model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

// left navigation menu
public class Sidebar extends JPanel {
    private static final Color BG_COLOR = new Color(15, 23, 42);
    private static final Color ACTIVE_COLOR = new Color(37, 99, 235);
    private static final Color HOVER_COLOR = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(148, 163, 184);
    private static final Color TEXT_ACTIVE = Color.WHITE;

    private final JPanel menuContainer;
    private final List<NavButton> menuButtons = new ArrayList<>();
    private final Map<String, NavButton> buttonMap = new HashMap<>();
    private final Consumer<String> onNavigate;
    private NavButton activeButton = null;

    public Sidebar(String roleTitle, User user, Consumer<String> onNavigate, Runnable onLogout) {
        this.onNavigate = onNavigate;
        setPreferredSize(new Dimension(240, 700));
        setBackground(BG_COLOR);
        setLayout(new BorderLayout());

        JPanel brandPanel = new JPanel();
        brandPanel.setOpaque(false);
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setBorder(BorderFactory.createEmptyBorder(28, 24, 24, 24));

        JLabel brandTitle = new JLabel("SMARTBANK");
        brandTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        brandTitle.setForeground(Color.WHITE);

        JLabel brandSub = new JLabel(roleTitle.toUpperCase());
        brandSub.setFont(new Font("Segoe UI", Font.BOLD, 10));
        brandSub.setForeground(new Color(56, 189, 248));

        brandPanel.add(brandTitle);
        brandPanel.add(Box.createVerticalStrut(4));
        brandPanel.add(brandSub);

        add(brandPanel, BorderLayout.NORTH);

        menuContainer = new JPanel();
        menuContainer.setOpaque(false);
        menuContainer.setLayout(new BoxLayout(menuContainer, BoxLayout.Y_AXIS));
        menuContainer.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JScrollPane scrollPane = new JScrollPane(menuContainer);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 24, 16));

        if (user != null) {
            JLabel userLbl = new JLabel(user.getFullName() != null ? user.getFullName() : user.getUsername());
            userLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            userLbl.setForeground(Color.WHITE);

            JLabel handleLbl = new JLabel("@" + user.getUsername());
            handleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            handleLbl.setForeground(TEXT_MUTED);

            bottomPanel.add(userLbl);
            bottomPanel.add(Box.createVerticalStrut(2));
            bottomPanel.add(handleLbl);
            bottomPanel.add(Box.createVerticalStrut(12));
        }

        JButton logoutBtn = new JButton("Logout") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(239, 68, 68));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setFont(getFont());
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        logoutBtn.setPreferredSize(new Dimension(200, 40));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setOpaque(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to log out?",
                    "Confirm Logout",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (confirm == JOptionPane.YES_OPTION && onLogout != null) {
                onLogout.run();
            }
        });

        bottomPanel.add(logoutBtn);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void addMenuItem(String label, String key) {
        NavButton btn = new NavButton(label);
        btn.addActionListener(e -> {
            setActiveButton(btn);
            if (onNavigate != null) {
                onNavigate.accept(key);
            }
        });

        menuButtons.add(btn);
        buttonMap.put(key, btn);
        menuContainer.add(btn);
        menuContainer.add(Box.createVerticalStrut(6));

        if (activeButton == null) {
            setActiveButton(btn);
        }
    }

    public void setActiveItem(String key) {
        NavButton btn = buttonMap.get(key);
        if (btn != null) {
            setActiveButton(btn);
        }
    }

    private void setActiveButton(NavButton btn) {
        if (activeButton != null) {
            activeButton.setActive(false);
        }
        activeButton = btn;
        if (activeButton != null) {
            activeButton.setActive(true);
        }
    }

    private static class NavButton extends JButton {
        private boolean active = false;

        public NavButton(String text) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setPreferredSize(new Dimension(208, 42));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        }

        public void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (active) {
                g2.setColor(ACTIVE_COLOR);
                g2.fillRoundRect(0, 0, w, h, 8, 8);
                g2.setColor(TEXT_ACTIVE);
            } else if (getModel().isRollover()) {
                g2.setColor(HOVER_COLOR);
                g2.fillRoundRect(0, 0, w, h, 8, 8);
                g2.setColor(Color.WHITE);
            } else {
                g2.setColor(BG_COLOR);
                g2.fillRect(0, 0, w, h);
                g2.setColor(TEXT_MUTED);
            }

            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int textX = 16;
            int textY = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), textX, textY);

            g2.dispose();
        }
    }
}
