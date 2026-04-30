package ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class SidebarButton extends JButton {
    private boolean selected = false;
    private String icon;
    private Color hoverBg = Theme.BG_HOVER;

    public SidebarButton(String icon, String label) {
        super(label);
        this.icon = icon;
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setForeground(Theme.TEXT_SECONDARY);
        setFont(Theme.getPlainFont(13f));
        setHorizontalAlignment(SwingConstants.LEFT);
        setIconTextGap(10);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(200, 44));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { repaint(); }
            @Override public void mouseExited(MouseEvent e)  { repaint(); }
        });
    }

    public void setSelected(boolean s) {
        this.selected = s;
        setForeground(s ? Color.WHITE : Theme.TEXT_SECONDARY);
        repaint();
    }

    public boolean isNavSelected() { return selected; }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();

        if (selected) {
            // Gradient fill for selected
            GradientPaint gp = new GradientPaint(0, 0, Theme.ACCENT_PRIMARY,
                    w, 0, new Color(0xE94560).darker());
            g2.setPaint(gp);
            g2.fill(new RoundRectangle2D.Float(8, 4, w - 16, h - 8, 10, 10));
        } else if (getModel().isRollover()) {
            g2.setColor(hoverBg);
            g2.fill(new RoundRectangle2D.Float(8, 4, w - 16, h - 8, 10, 10));
        }

        // Icon (emoji)
        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        g2.setColor(selected ? Color.WHITE : Theme.TEXT_SECONDARY);
        g2.drawString(icon, 20, h / 2 + 6);

        // Label
        g2.setFont(selected ? Theme.getBoldFont(13f) : Theme.getPlainFont(13f));
        g2.setColor(selected ? Color.WHITE : Theme.TEXT_SECONDARY);
        g2.drawString(getText(), 48, h / 2 + 5);

        g2.dispose();
    }
}
