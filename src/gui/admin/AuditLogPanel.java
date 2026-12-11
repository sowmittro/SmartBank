package gui.admin;

import gui.components.WrapLayout;

import model.AuditLog;
import service.AuditService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

// admin view audit log
public class AuditLogPanel extends JPanel {
    private final AuditService auditService;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField filterField;
    private JComboBox<String> actionCombo;
    private final List<AuditLog> displayed = new ArrayList<>();

    public AuditLogPanel(AuditService auditService) {
        this.auditService = auditService;

        setLayout(new BorderLayout(16, 16));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        initComponents();
        loadData();
    }

    private void initComponents() {
        JPanel topBar = new JPanel();
        topBar.setOpaque(false);
        topBar.setLayout(new BoxLayout(topBar, BoxLayout.Y_AXIS));

        JPanel row = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 4));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel("Filter:");
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));

        filterField = new JTextField(16);
        filterField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterField.setPreferredSize(new Dimension(180, 36));

        String[] actions = new String[AuditLog.ALL_ACTIONS.length + 1];
        actions[0] = "All Actions";
        System.arraycopy(AuditLog.ALL_ACTIONS, 0, actions, 1, AuditLog.ALL_ACTIONS.length);
        actionCombo = new JComboBox<>(actions);
        actionCombo.setPreferredSize(new Dimension(190, 36));
        actionCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        row.add(label);
        row.add(filterField);
        row.add(actionCombo);
        row.add(createButton("Apply Filter", new Color(37, 99, 235), Color.WHITE, e -> applyFilter()));
        row.add(createButton("Reset", new Color(226, 232, 240), new Color(15, 23, 42), e -> {
            filterField.setText("");
            actionCombo.setSelectedIndex(0);
            loadData();
        }));

        JPanel row2 = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 4));
        row2.setOpaque(false);
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);
        row2.add(createButton("View Details", new Color(79, 70, 229), Color.WHITE, e -> showDetails()));
        row2.add(createButton("Refresh", new Color(100, 116, 139), Color.WHITE, e -> loadData()));

        topBar.add(row);
        topBar.add(Box.createVerticalStrut(10));
        topBar.add(row2);
        add(topBar, BorderLayout.NORTH);

        String[] columns = {"Date & Time", "Action", "Account No", "Customer / Staff", "Performed By", "Role", "Details"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(38);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(true);
        table.setGridColor(new Color(241, 245, 249));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.getTableHeader().setForeground(new Color(15, 23, 42));
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));

        int[] widths = {140, 150, 100, 130, 130, 60, 220};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(center);
        table.getColumnModel().getColumn(2).setCellRenderer(center);
        table.getColumnModel().getColumn(5).setCellRenderer(center);

        table.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, value, sel, focus, r, c);
                String v = String.valueOf(value);
                setFont(getFont().deriveFont(Font.BOLD));
                if (v.contains("BLOCKED") || v.contains("CLOSED") || v.contains("DEACTIVATED")) {
                    setForeground(new Color(220, 38, 38));
                } else if (v.contains("FROZEN") && !v.contains("UNFROZEN")) {
                    setForeground(new Color(217, 119, 6));
                } else if (v.contains("UNFROZEN") || v.contains("UNBLOCKED") || v.contains("ACTIVATED")) {
                    setForeground(new Color(22, 163, 74));
                } else {
                    setForeground(new Color(15, 23, 42));
                }
                return comp;
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    showDetails();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void loadData() {
        show(auditService.getAll(), "", null);
    }

    private void applyFilter() {
        String q = filterField.getText().trim().toLowerCase();
        String action = (String) actionCombo.getSelectedItem();
        show(auditService.getAll(), q, "All Actions".equals(action) ? null : action);
    }

    private void show(List<AuditLog> logs, String query, String action) {
        tableModel.setRowCount(0);
        displayed.clear();
        for (int i = 0; i < logs.size(); i++) {
            AuditLog l = logs.get(i);
            if (action != null && !action.equals(l.getAction())) continue;
            if (!query.isEmpty() && !matches(l, query)) continue;
            displayed.add(l);
            tableModel.addRow(new Object[]{
                    l.getDateTime(),
                    l.getAction(),
                    l.getAccountNumber(),
                    l.getTargetName(),
                    l.getPerformedByName(),
                    l.getPerformedByRole(),
                    l.getDetails()
            });
        }
    }

    private boolean matches(AuditLog l, String q) {
        return contains(l.getAccountNumber(), q) || contains(l.getTargetName(), q)
                || contains(l.getPerformedByName(), q) || contains(l.getPerformedById(), q)
                || contains(l.getDetails(), q) || contains(l.getLogId(), q);
    }

    private boolean contains(String s, String q) {
        return s != null && s.toLowerCase().contains(q);
    }

    private void showDetails() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= displayed.size()) {
            JOptionPane.showMessageDialog(this, "Please select an audit entry to view its details.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        AuditLog l = displayed.get(row);

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Audit Entry Details", true);
        dialog.setSize(500, 470);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(12, 12));

        JPanel grid = new JPanel(new GridLayout(7, 2, 10, 12));
        grid.setBorder(BorderFactory.createEmptyBorder(20, 24, 8, 24));
        addRow(grid, "Log ID:", l.getLogId());
        addRow(grid, "Date & Time:", l.getDateTime());
        addRow(grid, "Action:", l.getAction());
        addRow(grid, "Account No:", l.getAccountNumber());
        addRow(grid, "Customer / Staff:", l.getTargetName());
        addRow(grid, "Performed By:", l.getPerformedByName() + " (" + l.getPerformedById() + ")");
        addRow(grid, "Role:", l.getPerformedByRole());

        JTextArea details = new JTextArea(l.getDetails() != null ? l.getDetails() : "-");
        details.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setEditable(false);
        details.setBackground(new Color(248, 250, 252));
        JScrollPane detailsScroll = new JScrollPane(details);
        detailsScroll.setBorder(BorderFactory.createTitledBorder("Reason / Details"));
        detailsScroll.setPreferredSize(new Dimension(0, 90));

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.add(grid, BorderLayout.CENTER);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));
        wrap.add(detailsScroll, BorderLayout.CENTER);
        center.add(wrap, BorderLayout.SOUTH);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.add(createButton("Close", new Color(226, 232, 240), new Color(15, 23, 42), e -> dialog.dispose()));

        dialog.add(center, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void addRow(JPanel grid, String label, String value) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(new Color(100, 116, 139));
        JLabel v = new JLabel(value != null ? value : "-");
        v.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        grid.add(l);
        grid.add(v);
    }

    private JButton createButton(String text, Color bg, Color fg, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 16, 36));
        btn.addActionListener(action);
        return btn;
    }
}
