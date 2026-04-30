package ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class StatCard extends JPanel {
    private String title;
    private String value;
    private String subtitle;
    private Color accentColor;
    private String icon;

    public StatCard(String icon, String title, String value, String subtitle, Color accentColor) {
        this.icon = icon;
        this.title = title;
        this.value = value;
        this.subtitle = subtitle;
        this.accentColor = accentColor;
        setOpaque(false);
        setPreferredSize(new Dimension(200, 110));
    }

    public void setValue(String v) { this.value = v; repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();

        // Card background
        g2.setColor(Theme.BG_CARD);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 16, 16));

        // Left accent bar
        g2.setColor(accentColor);
        g2.fill(new RoundRectangle2D.Float(0, 0, 5, h, 5, 5));

        // Top-right glow circle
        g2.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 30));
        g2.fillOval(w - 70, -20, 90, 90);

        // Icon
        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        g2.setColor(accentColor);
        g2.drawString(icon, 18, 42);

        // Value
        g2.setFont(Theme.getBoldFont(26f));
        g2.setColor(Theme.TEXT_PRIMARY);
        g2.drawString(value, 18, 74);

        // Title
        g2.setFont(Theme.getPlainFont(12f));
        g2.setColor(Theme.TEXT_SECONDARY);
        g2.drawString(title, 18, 92);

        // Subtitle
        if (subtitle != null && !subtitle.isEmpty()) {
            g2.setFont(Theme.getPlainFont(10f));
            g2.setColor(accentColor);
            g2.drawString(subtitle, 18, 106);
        }

        // Border
        g2.setColor(Theme.BORDER_COLOR);
        g2.setStroke(new BasicStroke(1f));
        g2.draw(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 16, 16));

        g2.dispose();
    }
}
