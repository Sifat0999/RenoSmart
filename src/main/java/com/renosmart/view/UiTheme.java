package com.renosmart.view;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class UiTheme {
    public static final Color PRIMARY_GREEN = new Color(31, 78, 61);
    public static final Color BUTTON_GREEN = new Color(152, 212, 178);
    public static final Color ACCENT_SAGE = new Color(214, 238, 224);
    public static final Color BG_LIGHT = new Color(246, 249, 247);
    public static final Color BORDER_COLOR = new Color(196, 211, 203);
    public static final Color TEXT_DARK = new Color(28, 38, 33);
    public static final Color DANGER_RED = new Color(185, 56, 44);
    public static final Color SUCCESS_GREEN = new Color(34, 120, 74);

    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBHEADER = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    public static JPanel createHeaderBar(String title, JButton rightAction) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(PRIMARY_GREEN);
        bar.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_HEADER);
        titleLabel.setForeground(Color.WHITE);
        bar.add(titleLabel, BorderLayout.WEST);

        if (rightAction != null) {
            bar.add(rightAction, BorderLayout.EAST);
        }
        return bar;
    }

    public static JButton createPrimaryButton(String text) {
        return styleGreenButton(text, ACCENT_SAGE);
    }

    public static JButton createSolidButton(String text) {
        return styleGreenButton(text, BUTTON_GREEN);
    }

    private static JButton styleGreenButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(bgColor);
        btn.setForeground(Color.BLACK);
        btn.setContentAreaFilled(false); // Prevents Windows L&F from painting a white skin over the green background
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(new LineBorder(PRIMARY_GREEN, 1), new EmptyBorder(8, 16, 8, 16)));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(new LineBorder(BORDER_COLOR, 1), new EmptyBorder(16, 18, 16, 18)));
        return card;
    }
}