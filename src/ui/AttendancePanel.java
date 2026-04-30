package ui;

import data.DataManager;
import model.Attendance;
import model.Member;
import ui.components.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AttendancePanel extends JPanel {

    private JTable todayTable, historyTable;
    private DefaultTableModel todayModel, historyModel;
    private JTextField memberIdField;
    private List<Attendance> allAttendance = new ArrayList<>();

    private static final String[] COLS = {"ID","Member ID","Member Name","Date","Check-In","Check-Out"};

    public AttendancePanel() {
        setBackground(Theme.BG_PANEL);
        setLayout(new BorderLayout(0,16));
        setBorder(new EmptyBorder(24,24,24,24));
        add(buildCheckInPanel(), BorderLayout.NORTH);
        add(buildTablesPanel(),  BorderLayout.CENTER);
        loadData();
    }

    private JPanel buildCheckInPanel() {
        JPanel card = new JPanel(new FlowLayout(FlowLayout.LEFT,12,10));
        card.setBackground(Theme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR,1),
                new EmptyBorder(10,16,10,16)));

        JLabel lbl = new JLabel("🔑  Quick Check-In:");
        lbl.setFont(Theme.getBoldFont(14f)); lbl.setForeground(Theme.TEXT_PRIMARY);

        JLabel idLbl = new JLabel("Member ID:");
        idLbl.setFont(Theme.getPlainFont(13f)); idLbl.setForeground(Theme.TEXT_SECONDARY);

        memberIdField = new JTextField(8);
        memberIdField.setBackground(new Color(0x2C3E50)); memberIdField.setForeground(Theme.TEXT_PRIMARY);
        memberIdField.setCaretColor(Theme.ACCENT_PRIMARY); memberIdField.setFont(Theme.getPlainFont(13f));
        memberIdField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR,1), new EmptyBorder(6,10,6,10)));

        JButton checkInBtn  = mkBtn("✅  Check In",  Theme.ACCENT_GREEN);
        JButton checkOutBtn = mkBtn("🚪  Check Out", Theme.ACCENT_ORANGE);
        JButton refreshBtn  = mkBtn("🔄  Refresh",   Theme.ACCENT_CYAN);

        checkInBtn.addActionListener(e  -> doCheckIn());
        checkOutBtn.addActionListener(e -> doCheckOut());
        refreshBtn.addActionListener(e  -> loadData());
        memberIdField.addActionListener(e -> doCheckIn());

        card.add(lbl); card.add(idLbl); card.add(memberIdField);
        card.add(checkInBtn); card.add(checkOutBtn); card.add(refreshBtn);

        JLabel hint = new JLabel("  Today: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        hint.setFont(Theme.getPlainFont(12f)); hint.setForeground(Theme.ACCENT_CYAN);
        card.add(hint);
        return card;
    }

    private JPanel buildTablesPanel() {
        JPanel split = new JPanel(new GridLayout(1,2,16,0));
        split.setOpaque(false);
        split.add(buildTableCard("📅  Today's Attendance", true));
        split.add(buildTableCard("📋  All Attendance History", false));
        return split;
    }

    private JPanel buildTableCard(String heading, boolean isToday) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Theme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR,1),
                new EmptyBorder(12,12,12,12)));

        JLabel h = new JLabel(heading);
        h.setFont(Theme.getBoldFont(14f)); h.setForeground(Theme.TEXT_PRIMARY);
        h.setBorder(new EmptyBorder(0,0,10,0));
        card.add(h, BorderLayout.NORTH);

        DefaultTableModel mdl = new DefaultTableModel(COLS, 0){
            @Override public boolean isCellEditable(int r,int c){return false;}
        };
        JTable tbl = new JTable(mdl);
        styleTable(tbl);
        JScrollPane sp = new JScrollPane(tbl);
        sp.setBorder(null); sp.setOpaque(false); sp.getViewport().setOpaque(false);
        card.add(sp, BorderLayout.CENTER);

        if(isToday){ todayTable=tbl; todayModel=mdl; }
        else       { historyTable=tbl; historyModel=mdl; }
        return card;
    }

    private void loadData() {
        allAttendance = DataManager.loadAttendance();
        LocalDate today = LocalDate.now();
        todayModel.setRowCount(0);
        historyModel.setRowCount(0);
        for(Attendance a : allAttendance){
            Object[] row = {a.getId(),a.getMemberId(),a.getMemberName(),a.getDate(),a.getCheckInTime(),a.getCheckOutTime()};
            historyModel.addRow(row);
            if(a.getDate().equals(today)) todayModel.addRow(row);
        }
    }

    private void doCheckIn() {
        String idStr = memberIdField.getText().trim();
        if(idStr.isEmpty()){JOptionPane.showMessageDialog(this,"Enter Member ID.");return;}
        int memberId;
        try{ memberId=Integer.parseInt(idStr); } catch(Exception ex){JOptionPane.showMessageDialog(this,"Invalid ID.");return;}

        List<Member> members = DataManager.loadMembers();
        Member member = members.stream().filter(m->m.getId()==memberId).findFirst().orElse(null);
        if(member==null){JOptionPane.showMessageDialog(this,"Member ID "+memberId+" not found.","Error",JOptionPane.ERROR_MESSAGE);return;}
        if(!"Active".equals(member.getStatus())){JOptionPane.showMessageDialog(this,"Member is not active.","Warning",JOptionPane.WARNING_MESSAGE);return;}

        // Check already checked in today
        LocalDate today = LocalDate.now();
        boolean alreadyIn = allAttendance.stream()
                .anyMatch(a->a.getMemberId()==memberId && a.getDate().equals(today) && "-".equals(a.getCheckOutTime()));
        if(alreadyIn){JOptionPane.showMessageDialog(this,member.getName()+" is already checked in today.");return;}

        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        Attendance att = new Attendance(DataManager.nextAttendanceId(), memberId, member.getName(), today, time, "-");
        allAttendance.add(att);
        DataManager.saveAttendance(allAttendance);
        loadData();
        memberIdField.setText("");
        JOptionPane.showMessageDialog(this,"✅  "+member.getName()+" checked in at "+time);
    }

    private void doCheckOut() {
        String idStr = memberIdField.getText().trim();
        if(idStr.isEmpty()){JOptionPane.showMessageDialog(this,"Enter Member ID.");return;}
        int memberId;
        try{ memberId=Integer.parseInt(idStr); } catch(Exception ex){JOptionPane.showMessageDialog(this,"Invalid ID.");return;}

        LocalDate today = LocalDate.now();
        Attendance att = allAttendance.stream()
                .filter(a->a.getMemberId()==memberId && a.getDate().equals(today) && "-".equals(a.getCheckOutTime()))
                .findFirst().orElse(null);
        if(att==null){JOptionPane.showMessageDialog(this,"No active check-in found for this member today.");return;}

        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        att.setCheckOutTime(time);
        DataManager.saveAttendance(allAttendance);
        loadData();
        memberIdField.setText("");
        JOptionPane.showMessageDialog(this,"🚪  "+att.getMemberName()+" checked out at "+time);
    }

    private void styleTable(JTable t){
        t.setBackground(Theme.BG_CARD); t.setForeground(Theme.TEXT_PRIMARY);
        t.setFont(Theme.getTableFont()); t.setRowHeight(30);
        t.setGridColor(Theme.BORDER_COLOR); t.setSelectionBackground(Theme.BG_HOVER);
        t.setSelectionForeground(Color.WHITE); t.setShowGrid(true);
        t.getTableHeader().setBackground(Theme.BG_SIDEBAR);
        t.getTableHeader().setForeground(Theme.TEXT_SECONDARY);
        t.getTableHeader().setFont(Theme.getHeaderFont());
        t.getTableHeader().setPreferredSize(new Dimension(0,34));
    }

    private JButton mkBtn(String t,Color c){ JButton b=new JButton(t); b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFont(Theme.getBoldFont(12f)); b.setBorder(new EmptyBorder(7,14,7,14));
        b.setFocusPainted(false); b.setOpaque(true); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b; }
}
