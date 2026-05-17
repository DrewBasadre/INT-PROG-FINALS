package likha.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

public final class Ui {
    private Ui() {
    }

    public static JLabel label(String text, int style, int size) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.BODY.deriveFont(style, size));
        label.setForeground(Theme.TEXT);
        return label;
    }

    public static JLabel centeredLabel(String text, int style, int size) {
        JLabel label = label(text, style, size);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    public static JButton primaryButton(String text) {
        return button(text, Theme.ACTION, Theme.TEXT);
    }

    public static JButton secondaryButton(String text) {
        return button(text, Theme.PRIMARY_LIGHT, Theme.TEXT);
    }

    public static JButton quietButton(String text) {
        return button(text, Theme.CARD_ALT, Theme.TEXT);
    }

    public static RoundedPanel card() {
        RoundedPanel panel = new RoundedPanel();
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));
        return panel;
    }

    public static JPanel pageHeader(String title, String subtitle, JButton leading, JButton trailing) {
        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setOpaque(false);
        if (leading != null) {
            header.add(leading, BorderLayout.WEST);
        }

        JPanel copy = new JPanel(new BorderLayout(0, 3));
        copy.setOpaque(false);
        JLabel titleLabel = label(title, java.awt.Font.BOLD, 22);
        titleLabel.setForeground(Theme.PRIMARY);
        copy.add(titleLabel, BorderLayout.NORTH);
        if (subtitle != null && !subtitle.isBlank()) {
            JLabel subtitleLabel = label(subtitle, java.awt.Font.PLAIN, 13);
            subtitleLabel.setForeground(Theme.MUTED);
            copy.add(subtitleLabel, BorderLayout.SOUTH);
        }
        header.add(copy, BorderLayout.CENTER);

        if (trailing != null) {
            header.add(trailing, BorderLayout.EAST);
        }
        return header;
    }

    public static JPanel cardHeader(String title, JButton action) {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JLabel titleLabel = label(title, java.awt.Font.BOLD, 18);
        header.add(titleLabel, BorderLayout.WEST);
        if (action != null) {
            header.add(action, BorderLayout.EAST);
        }
        return header;
    }

    public static JTextArea textArea(String text, boolean editable) {
        JTextArea area = new JTextArea(text);
        area.setEditable(editable);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(Theme.BODY);
        area.setForeground(Theme.TEXT);
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return area;
    }

    public static void styleField(JTextField field) {
        field.setFont(Theme.BODY);
        field.setForeground(Theme.TEXT);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.LINE, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }

    public static void styleCombo(JComboBox<?> comboBox) {
        comboBox.setFont(Theme.BODY);
        comboBox.setForeground(Theme.TEXT);
        comboBox.setBackground(Color.WHITE);
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(42);
        table.setFont(Theme.BODY);
        table.setForeground(Theme.TEXT);
        table.setGridColor(Theme.LINE);
        table.setSelectionBackground(Theme.ACTION_LIGHT);
        table.setSelectionForeground(Theme.TEXT);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(Theme.BODY_BOLD);
        table.getTableHeader().setForeground(Theme.PRIMARY_DARK);
        table.getTableHeader().setBackground(Theme.SURFACE);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column
            ) {
                Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                component.setFont(Theme.BODY);
                if (!isSelected) {
                    component.setBackground(row % 2 == 0 ? Color.WHITE : Theme.CARD_ALT);
                    component.setForeground(Theme.TEXT);
                }
                setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
                return component;
            }
        });
    }

    public static JPanel actionRow(Component... components) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        row.setOpaque(false);
        for (Component component : components) {
            row.add(component);
        }
        return row;
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "LIKHA Alert", JOptionPane.WARNING_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "LIKHA", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirm", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    private static JButton button(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFont(Theme.BODY_BOLD);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.LINE, 1),
                BorderFactory.createEmptyBorder(9, 14, 9, 14)
        ));
        button.setPreferredSize(new Dimension(Math.max(104, text.length() * 10 + 32), 40));
        button.getModel().addChangeListener(event -> {
            if (!button.isEnabled()) {
                button.setBackground(Theme.LINE);
                button.setForeground(Theme.MUTED);
            } else if (button.getModel().isPressed()) {
                button.setBackground(blend(background, Color.BLACK, 0.08f));
                button.setForeground(foreground);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.PRIMARY, 1),
                        BorderFactory.createEmptyBorder(10, 15, 8, 13)
                ));
            } else if (button.getModel().isRollover()) {
                button.setBackground(blend(background, Color.WHITE, 0.22f));
                button.setForeground(foreground);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.PRIMARY, 1),
                        BorderFactory.createEmptyBorder(9, 14, 9, 14)
                ));
            } else {
                button.setBackground(background);
                button.setForeground(foreground);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.LINE, 1),
                        BorderFactory.createEmptyBorder(9, 14, 9, 14)
                ));
            }
        });
        return button;
    }

    private static Color blend(Color base, Color target, float amount) {
        float keep = 1f - amount;
        int red = Math.round(base.getRed() * keep + target.getRed() * amount);
        int green = Math.round(base.getGreen() * keep + target.getGreen() * amount);
        int blue = Math.round(base.getBlue() * keep + target.getBlue() * amount);
        return new Color(red, green, blue);
    }
}
