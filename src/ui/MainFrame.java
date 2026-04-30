package ui;

import ui.components.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentArea;
    private SidebarButton[] navButtons;
    private String[] panelNames = {"dashboard","members","plans","equipment","attendance","payments","reports"};

    public MainFrame() {
        setTitle("GymMS — Gym Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 750);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG_DARK);

        add(buildSidebar(), BorderLayout.WEST);
        add(buildTopBar(),  BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);

        selectNav(0);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER_COLOR));

        JPanel logoArea = new JPanel();
        logoArea.setOpaque(false);
        logoArea.setLayout(new BoxLayout(logoArea, BoxLayout.Y_AXIS));
        logoArea.setBorder(BorderFactory.createEmptyBorder(24, 20, 20, 20));

        JLabel logoIcon = new JLabel("🏋️");
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
        logoIcon.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel logoText = new JLabel("GymMS");
        logoText.setFont(Theme.getBoldFont(20f));
        logoText.setForeground(Color.WHITE);
        logoText.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel logoSub = new JLabel("Management System");
        logoSub.setFont(Theme.getPlainFont(10f));
        logoSub.setForeground(Theme.TEXT_MUTED);
        logoSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        logoArea.add(logoIcon);
        logoArea.add(Box.createVerticalStrut(4));
        logoArea.add(logoText);
        logoArea.add(logoSub);
        sidebar.add(logoArea);
        sidebar.add(makeDivider());
        sidebar.add(sectionLabel("MAIN MENU"));

        String[][] navItems = {
            {"📊","Dashboard"}, {"👥","Members"}, {"💳","Membership Plans"},
            {"🏋️","Equipment"}, {"📅","Attendance"}, {"💰","Payments"}, {"📋","Reports"}
        };

        navButtons = new SidebarButton[navItems.length];
        for (int i = 0; i < navItems.length; i++) {
            final int idx = i;
            SidebarButton btn = new SidebarButton(navItems[i][0], navItems[i][1]);
            btn.addActionListener(e -> selectNav(idx));
            navButtons[i] = btn;
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(2));
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(makeDivider());

        SidebarButton logoutBtn = new SidebarButton("🚪", "Logout");
        logoutBtn.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?",
                    "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) { dispose(); new LoginFrame().setVisible(true); }
        });
        sidebar.add(logoutBtn);
        sidebar.add(Box.createVerticalStrut(16));
        return sidebar;
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.BG_DARK);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(10,20,10,20)));
        bar.setPreferredSize(new Dimension(0, 54));

        JLabel title = new JLabel("Dashboard");
        title.setFont(Theme.getBoldFont(18f));
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setName("topBarTitle");
        bar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        JLabel dot = new JLabel("●");
        dot.setForeground(Theme.ACCENT_GREEN);
        JLabel admin = new JLabel("👤  Admin");
        admin.setFont(Theme.getPlainFont(13f));
        admin.setForeground(Theme.TEXT_SECONDARY);
        right.add(dot); right.add(admin);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildContent() {
        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(Theme.BG_PANEL);
        contentArea.add(new DashboardPanel(),  "dashboard");
        contentArea.add(new MemberPanel(),     "members");
        contentArea.add(new PlanPanel(),       "plans");
        contentArea.add(new EquipmentPanel(),  "equipment");
        contentArea.add(new AttendancePanel(), "attendance");
        contentArea.add(new PaymentPanel(),    "payments");
        contentArea.add(new ReportPanel(),     "reports");
        return contentArea;
    }

    private void selectNav(int idx) {
        for (int i = 0; i < navButtons.length; i++) navButtons[i].setSelected(i == idx);
        cardLayout.show(contentArea, panelNames[idx]);
        updateTopBarTitle(idx);
    }

    private void updateTopBarTitle(int idx) {
        String[] titles = {"Dashboard","Member Management","Membership Plans",
                "Equipment Inventory","Attendance","Payment Records","Reports"};
        JPanel bar = (JPanel)((BorderLayout)getContentPane().getLayout()).getLayoutComponent(BorderLayout.NORTH);
        for (Component c : bar.getComponents()) {
            if (c instanceof JLabel && "topBarTitle".equals(c.getName())) {
                ((JLabel)c).setText(titles[idx]); break;
            }
        }
    }

    private JSeparator makeDivider() {
        JSeparator s = new JSeparator();
        s.setForeground(Theme.BORDER_COLOR);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.getBoldFont(10f));
        l.setForeground(Theme.TEXT_MUTED);
        l.setBorder(BorderFactory.createEmptyBorder(14,20,6,0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
}
