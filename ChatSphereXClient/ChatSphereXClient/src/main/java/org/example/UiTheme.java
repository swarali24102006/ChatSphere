package org.example;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;

/** Shared colours and styling for all windows. */
final class UiTheme
{
    static final Color PRIMARY = new Color(37, 99, 235);
    static final Color BACKGROUND = new Color(243, 244, 246);
    static final Color TEXT = new Color(17, 24, 39);
    static final Color MUTED = new Color(107, 114, 128);
    static final Color BORDER = new Color(209, 213, 219);

    static final Font TITLE = new Font("SansSerif", Font.BOLD, 20);
    static final Font BOLD = new Font("SansSerif", Font.BOLD, 13);
    static final Font PLAIN = new Font("SansSerif", Font.PLAIN, 13);

    private UiTheme() {}

    static void primaryButton(JButton button)
    {
        style(button, PRIMARY, Color.WHITE, PRIMARY);
    }

    static void secondaryButton(JButton button)
    {
        style(button, Color.WHITE, PRIMARY, BORDER);
    }

    private static void style(JButton button, Color background, Color foreground, Color border)
    {
        button.setUI(new BasicButtonUI());
        button.setOpaque(true);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(BOLD);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
    }

    static void field(JTextField field)
    {
        field.setFont(PLAIN);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
    }

    /** A centred title followed by label/field pairs and a row of buttons. */
    static JPanel form(String title, String[] labels, JTextField[] fields, JButton... buttons)
    {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = GridBagConstraints.RELATIVE;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel heading = new JLabel(title, SwingConstants.CENTER);
        heading.setFont(TITLE);
        heading.setForeground(TEXT);
        c.insets = new Insets(0, 0, 16, 0);
        panel.add(heading, c);

        for (int i = 0; i < labels.length; i++)
        {
            JLabel label = new JLabel(labels[i]);
            label.setFont(BOLD);
            label.setForeground(TEXT);
            c.insets = new Insets(6, 0, 4, 0);
            panel.add(label, c);

            field(fields[i]);
            c.insets = new Insets(0, 0, 4, 0);
            panel.add(fields[i], c);
        }

        JPanel row = new JPanel(new GridLayout(1, 0, 10, 0));
        row.setOpaque(false);
        for (JButton button : buttons)
        {
            row.add(button);
        }
        c.insets = new Insets(18, 0, 0, 0);
        panel.add(row, c);

        return panel;
    }
}
