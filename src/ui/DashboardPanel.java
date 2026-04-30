package ui;

import data.DataManager;
import model.*;
import ui.components.*;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardPanel extends JPanel {

    private StatCard membersCard, activeCard, equipCard, revenueCard;

    public DashboardPanel() {
        setBackground(Theme.BG_PANEL);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24,24,24,24));

        // Title
        JLabel title = new JLabel("Overview");
        title.setFont(Theme.getBoldFont(22f));
        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel date = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")));
        date.setFont(Theme.getPlainFont(13f));
        date.setForeground(Theme.TEXT_SECONDARY);

        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setOpaque(false);
        titleBar.add(title, BorderLayout.WEST);
        titleBar.add(date,  BorderLayout.EAST);
        titleBar.setBorder(BorderFactory.createEmptyBorder(0,0,20,0));
        add(titleBar, BorderLayout.NORTH);

        // Center scroll area
        JScrollPane scroll = new JScrollPane(buildCenter());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        // Stat cards row
        JPanel cardsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        cardsRow.setOpaque(false);
        cardsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        membersCard = new StatCard("👥","Total Members",  "0","All time",          Theme.ACCENT_CYAN);
        activeCard  = new StatCard("✅","Active Members", "0","Currently enrolled", Theme.ACCENT_GREEN);
        equipCard   = new StatCard("🏋️","Equipment Items","0","In inventory",      Theme.ACCENT_ORANGE);
        revenueCard = new StatCard("💰","Total Revenue",  "₹0","All payments",     Theme.ACCENT_PRIMARY);

        cardsRow.add(membersCard);
        cardsRow.add(activeCard);
        cardsRow.add(equipCard);
        cardsRow.add(revenueCard);
        center.add(cardsRow);
        center.add(Box.createVerticalStrut(24));

        // Two-column lower section
        JPanel lower = new JPanel(new GridLayout(1, 2, 16, 0));
        lower.setOpaque(false);
        lower.add(buildRecentMembers());
        lower.add(buildRecentPayments());
        center.add(lower);
        return center;
    }

    private JPanel buildRecentMembers() {
        return buildListCard("👥  Recent Members", new String[]{"Name","Plan","Status"}, true);
    }

    private JPanel buildRecentPayments() {
        return buildListCard("💰  Recent Payments", new String[]{"Member","Amount","Date"}, false);
    }

    private JPanel buildListCard(String heading, String[] cols, boolean isMembers) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Theme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(16,16,16,16)));

        JLabel h = new JLabel(heading);
        h.setFont(Theme.getBoldFont(14f));
        h.setForeground(Theme.TEXT_PRIMARY);
        h.setBorder(BorderFactory.createEmptyBorder(0,0,12,0));
        card.add(h, BorderLayout.NORTH);

        String[][] data;
        if (isMembers) {
            List<Member> members = DataManager.loadMembers();
            int n = Math.min(members.size(), 5);
            data = new String[n][3];
            for (int i = 0; i < n; i++) {
                Member m = members.get(members.size()-1-i);
                data[i][0] = m.getName();
                data[i][1] = m.getPlanName();
                data[i][2] = m.getStatus();
            }
        } else {
            List<Payment> payments = DataManager.loadPayments();
            int n = Math.min(payments.size(), 5);
            data = new String[n][3];
            for (int i = 0; i < n; i++) {
                Payment p = payments.get(payments.size()-1-i);
                data[i][0] = p.getMemberName();
                data[i][1] = "₹" + (int)p.getAmount();
                data[i][2] = p.getPaymentDate().toString();
            }
        }

        JTable table = new JTable(data, cols);
        styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private void styleTable(JTable t) {
        t.setBackground(Theme.BG_CARD);
        t.setForeground(Theme.TEXT_PRIMARY);
        t.setFont(Theme.getTableFont());
        t.setRowHeight(30);
        t.setGridColor(Theme.BORDER_COLOR);
        t.getTableHeader().setBackground(Theme.BG_SIDEBAR);
        t.getTableHeader().setForeground(Theme.TEXT_SECONDARY);
        t.getTableHeader().setFont(Theme.getHeaderFont());
        t.setSelectionBackground(Theme.BG_HOVER);
        t.setShowGrid(true);
        t.setIntercellSpacing(new Dimension(1,1));
    }

    public void refresh() {
        List<Member> members = DataManager.loadMembers();
        long active = members.stream().filter(m -> "Active".equals(m.getStatus())).count();
        List<Equipment> eq = DataManager.loadEquipment();
        int totalEquip = eq.stream().mapToInt(Equipment::getQuantity).sum();
        double revenue = DataManager.loadPayments().stream().mapToDouble(Payment::getAmount).sum();

        membersCard.setValue(String.valueOf(members.size()));
        activeCard.setValue(String.valueOf(active));
        equipCard.setValue(String.valueOf(totalEquip));
        revenueCard.setValue("₹" + (int)revenue);
        repaint();
    }
}
