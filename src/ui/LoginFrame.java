package ui;

import ui.components.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class LoginFrame extends JFrame {

    private JTextField userField;
    private JPasswordField passField;
    private JLabel errorLabel;

    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "gym123";

    public LoginFrame() {
        setTitle("GymMS — Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        setContentPane(buildContent());
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new GridLayout(1, 2)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Theme.BG_PANEL);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setOpaque(true);

        // ── Left branding panel ──────────────────────────────────────────────
        JPanel left = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, Theme.ACCENT_PRIMARY,
                        getWidth(), getHeight(), new Color(0x0F3460));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // decorative circles
                g2.setColor(new Color(255,255,255,15));
                g2.fillOval(-60, -60, 250, 250);
                g2.fillOval(getWidth()-120, getHeight()-120, 200, 200);
                g2.fillOval(getWidth()/2-80, getHeight()/2-80, 160, 160);

                g2.dispose();
            }
        };
        left.setLayout(new GridBagLayout());

        JPanel brandBox = new JPanel();
        brandBox.setOpaque(false);
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("🏋️");
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel appName = new JLabel("GymMS");
        appName.setFont(Theme.getBoldFont(38f));
        appName.setForeground(Color.WHITE);
        appName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("Gym Management System");
        tagline.setFont(Theme.getPlainFont(14f));
        tagline.setForeground(new Color(255,255,255,180));
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(160, 1));
        sep.setForeground(new Color(255,255,255,60));

        JLabel feat1 = makeFeatureLabel("✓  Member Management");
        JLabel feat2 = makeFeatureLabel("✓  Attendance Tracking");
        JLabel feat3 = makeFeatureLabel("✓  Payment Records");
        JLabel feat4 = makeFeatureLabel("✓  Equipment Inventory");

        brandBox.add(logo);
        brandBox.add(Box.createVerticalStrut(10));
        brandBox.add(appName);
        brandBox.add(Box.createVerticalStrut(4));
        brandBox.add(tagline);
        brandBox.add(Box.createVerticalStrut(24));
        brandBox.add(sep);
        brandBox.add(Box.createVerticalStrut(20));
        brandBox.add(feat1);
        brandBox.add(Box.createVerticalStrut(8));
        brandBox.add(feat2);
        brandBox.add(Box.createVerticalStrut(8));
        brandBox.add(feat3);
        brandBox.add(Box.createVerticalStrut(8));
        brandBox.add(feat4);

        left.add(brandBox);

        // ── Right login panel ─────────────────────────────────────────────────
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Theme.BG_DARK);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(0, 40, 0, 40));

        JLabel title = new JLabel("Welcome Back");
        title.setFont(Theme.getBoldFont(26f));
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Sign in to your admin account");
        sub.setFont(Theme.getPlainFont(13f));
        sub.setForeground(Theme.TEXT_SECONDARY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(title);
        form.add(Box.createVerticalStrut(4));
        form.add(sub);
        form.add(Box.createVerticalStrut(32));

        // Username
        form.add(makeFieldLabel("Username"));
        form.add(Box.createVerticalStrut(6));
        userField = makeTextField("admin");
        userField.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(userField);
        form.add(Box.createVerticalStrut(16));

        // Password
        form.add(makeFieldLabel("Password"));
        form.add(Box.createVerticalStrut(6));
        passField = new JPasswordField();
        styleTextField(passField);
        passField.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(passField);
        form.add(Box.createVerticalStrut(10));

        // Error label
        errorLabel = new JLabel(" ");
        errorLabel.setFont(Theme.getPlainFont(12f));
        errorLabel.setForeground(Theme.ACCENT_RED);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(errorLabel);
        form.add(Box.createVerticalStrut(20));

        // Login button
        JButton loginBtn = new JButton("Sign In") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isPressed() ? Theme.ACCENT_PRIMARY.darker() :
                          getModel().isRollover() ? Theme.ACCENT_PRIMARY.brighter() : Theme.ACCENT_PRIMARY;
                GradientPaint gp = new GradientPaint(0,0,c, getWidth(),0,c.darker());
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),10,10));
                g2.setFont(Theme.getBoldFont(14f));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        loginBtn.setOpaque(false);
        loginBtn.setContentAreaFilled(false);
        loginBtn.setBorderPainted(false);
        loginBtn.setFocusPainted(false);
        loginBtn.setPreferredSize(new Dimension(320, 44));
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        loginBtn.addActionListener(e -> attemptLogin());
        passField.addActionListener(e -> attemptLogin());

        form.add(loginBtn);
        form.add(Box.createVerticalStrut(20));

        JLabel hint = new JLabel("Default: admin / gym123");
        hint.setFont(Theme.getPlainFont(11f));
        hint.setForeground(Theme.TEXT_MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(hint);

        right.add(form);

        root.add(left);
        root.add(right);
        return root;
    }

    private JLabel makeFeatureLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.getPlainFont(13f));
        l.setForeground(new Color(255,255,255,200));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel makeFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.getBoldFont(12f));
        l.setForeground(Theme.TEXT_SECONDARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JTextField makeTextField(String placeholder) {
        JTextField tf = new JTextField(placeholder);
        styleTextField(tf);
        return tf;
    }

    private void styleTextField(JTextField tf) {
        tf.setBackground(new Color(0x2C3E50));
        tf.setForeground(Theme.TEXT_PRIMARY);
        tf.setCaretColor(Theme.ACCENT_PRIMARY);
        tf.setFont(Theme.getPlainFont(13f));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR, 1),
                new EmptyBorder(8, 12, 8, 12)));
        tf.setPreferredSize(new Dimension(320, 42));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
    }

    private void attemptLogin() {
        String u = userField.getText().trim();
        String p = new String(passField.getPassword());
        if (u.equals(ADMIN_USER) && p.equals(ADMIN_PASS)) {
            dispose();
            SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
        } else {
            errorLabel.setText("❌  Invalid username or password");
            passField.setText("");
            userField.selectAll();
        }
    }
}
