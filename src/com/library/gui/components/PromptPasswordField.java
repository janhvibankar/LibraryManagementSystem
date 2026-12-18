package com.library.gui.components;

import javax.swing.*;
import java.awt.*;

public class PromptPasswordField extends JPasswordField {
    private String prompt;
    private Icon icon;

    public PromptPasswordField(String prompt, Icon icon) {
        this.prompt = prompt;
        this.icon = icon;
        setColumns(20); // Default size
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 63, 65), 1), // Dark border
                BorderFactory.createEmptyBorder(5, 5, 5, 5) // Internal padding
        ));
        setFont(new Font("Segoe UI", Font.PLAIN, 16));
        setForeground(Color.WHITE);
        setBackground(new Color(60, 63, 65)); // Dark background for input field
        setCaretColor(Color.WHITE); // White cursor
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (getPassword().length == 0 && !(FocusManager.getCurrentKeyboardFocusManager().getFocusOwner() == this)) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(150, 150, 150)); // Grayish color for prompt

            int xOffset = 10; // Space for icon
            if (icon != null) {
                icon.paintIcon(this, g2, 5, (getHeight() - icon.getIconHeight()) / 2);
                xOffset += icon.getIconWidth() + 5; // Adjust for icon width + padding
            }

            g2.drawString(prompt, xOffset, getHeight() / 2 + getFontMetrics(getFont()).getAscent() / 2 - 2);
            g2.dispose();
        } else {
            // If there's text or focus, just paint the icon
            if (icon != null) {
                icon.paintIcon(this, g, 5, (getHeight() - icon.getIconHeight()) / 2);
            }
        }
    }

    @Override
    public Insets getInsets() {
        // Adjust insets to make space for the icon
        if (icon != null) {
            return new Insets(5, icon.getIconWidth() + 15, 5, 5); // top, left, bottom, right
        }
        return super.getInsets();
    }
}