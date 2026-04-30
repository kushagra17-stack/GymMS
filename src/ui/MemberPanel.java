package ui;

import data.DataManager;
import model.*;
import ui.components.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class MemberPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;
    private JComboBox<String> statusFilter;
    private List<Member> allMembers = new ArrayList<>();

    private static final String[] COLS = {"ID","Name","Email","Phone","Gender","Age","Plan","Status","Join Date","Expiry"};

    public MemberPanel() {
        setBackground(Theme.BG_PANEL);
        setLayout(new BorderLayout(0, 0));
        setBorder(new EmptyBorder(24,24,24,24));
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTable(),  BorderLayout.CENTER);
        loadData();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12,8));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0,0,16,0));

        JLabel title = new JLabel("Member Management");
        title.setFont(Theme.getBoldFont(18f));
        title.setForeground(Theme.TEXT_PRIMARY);
        header.add(title, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.setOpaque(false);

        searchField = new JTextField(18);
        styleField(searchField);
        searchField.putClientProperty("Placeholder","Search name / email...");
        searchField.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { filterTable(); }
        });

        statusFilter = new JComboBox<>(new String[]{"All Status","Active","Inactive","Expired"});
        styleCombo(statusFilter);
        statusFilter.addActionListener(e -> filterTable());

        JButton addBtn    = makeButton("➕  Add Member",    Theme.ACCENT_GREEN);
        JButton editBtn   = makeButton("✏️  Edit",          Theme.ACCENT_ORANGE);
        JButton deleteBtn = makeButton("🗑️  Delete",        Theme.ACCENT_RED);
        JButton refreshBtn= makeButton("🔄  Refresh",       Theme.ACCENT_CYAN);

        addBtn.addActionListener(e -> openAddDialog());
        editBtn.addActionListener(e -> openEditDialog());
        deleteBtn.addActionListener(e -> deleteMember());
        refreshBtn.addActionListener(e -> loadData());

        controls.add(searchField);
        controls.add(statusFilter);
        controls.add(Box.createHorizontalStrut(8));
        controls.add(addBtn);
        controls.add(editBtn);
        controls.add(deleteBtn);
        controls.add(refreshBtn);
        header.add(controls, BorderLayout.CENTER);
        return header;
    }

    private JScrollPane buildTable() {
        model = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setBackground(Theme.BG_CARD);
        table.setForeground(Theme.TEXT_PRIMARY);
        table.setFont(Theme.getTableFont());
        table.setRowHeight(32);
        table.setGridColor(Theme.BORDER_COLOR);
        table.setSelectionBackground(Theme.BG_HOVER);
        table.setSelectionForeground(Color.WHITE);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1,1));
        table.getTableHeader().setBackground(Theme.BG_SIDEBAR);
        table.getTableHeader().setForeground(Theme.TEXT_SECONDARY);
        table.getTableHeader().setFont(Theme.getHeaderFont());
        table.getTableHeader().setPreferredSize(new Dimension(0,36));

        // Status column renderer
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t,v,sel,foc,r,c);
                String s = v == null ? "" : v.toString();
                if ("Active".equals(s)) setForeground(Theme.ACCENT_GREEN);
                else if ("Expired".equals(s)) setForeground(Theme.ACCENT_RED);
                else setForeground(Theme.ACCENT_ORANGE);
                setBackground(sel ? Theme.BG_HOVER : Theme.BG_CARD);
                setBorder(new EmptyBorder(0,8,0,0));
                return this;
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBackground(Theme.BG_CARD);
        sp.getViewport().setBackground(Theme.BG_CARD);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR,1));
        return sp;
    }

    private void loadData() {
        allMembers = DataManager.loadMembers();
        filterTable();
    }

    private void filterTable() {
        String search = searchField.getText().toLowerCase().trim();
        String statusSel = (String) statusFilter.getSelectedItem();
        model.setRowCount(0);
        for (Member m : allMembers) {
            boolean matchSearch = m.getName().toLowerCase().contains(search) ||
                                  m.getEmail().toLowerCase().contains(search);
            boolean matchStatus = "All Status".equals(statusSel) || m.getStatus().equals(statusSel);
            if (matchSearch && matchStatus) {
                model.addRow(new Object[]{m.getId(), m.getName(), m.getEmail(), m.getPhone(),
                        m.getGender(), m.getAge(), m.getPlanName(), m.getStatus(),
                        m.getJoinDate(), m.getExpiryDate()});
            }
        }
    }

    private void openAddDialog() {
        MemberDialog dlg = new MemberDialog((JFrame) SwingUtilities.getWindowAncestor(this), null);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            Member m = dlg.getMember();
            m.setId(DataManager.nextMemberId());
            allMembers.add(m);
            DataManager.saveMembers(allMembers);
            filterTable();
        }
    }

    private void openEditDialog() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this,"Select a member to edit."); return; }
        int id = (int) model.getValueAt(row, 0);
        Member existing = allMembers.stream().filter(m -> m.getId() == id).findFirst().orElse(null);
        if (existing == null) return;
        MemberDialog dlg = new MemberDialog((JFrame) SwingUtilities.getWindowAncestor(this), existing);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            Member updated = dlg.getMember();
            updated.setId(id);
            allMembers.replaceAll(m -> m.getId() == id ? updated : m);
            DataManager.saveMembers(allMembers);
            filterTable();
        }
    }

    private void deleteMember() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this,"Select a member to delete."); return; }
        int id = (int) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);
        int c = JOptionPane.showConfirmDialog(this, "Delete member: " + name + "?","Confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (c == JOptionPane.YES_OPTION) {
            allMembers.removeIf(m -> m.getId() == id);
            DataManager.saveMembers(allMembers);
            filterTable();
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────
    private JButton makeButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFont(Theme.getBoldFont(12f));
        b.setBorder(BorderFactory.createEmptyBorder(7,14,7,14));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        return b;
    }

    private void styleField(JTextField f) {
        f.setBackground(Theme.BG_CARD);
        f.setForeground(Theme.TEXT_PRIMARY);
        f.setCaretColor(Theme.ACCENT_PRIMARY);
        f.setFont(Theme.getPlainFont(13f));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR,1),
                new EmptyBorder(6,10,6,10)));
    }

    private void styleCombo(JComboBox<?> cb) {
        cb.setBackground(Theme.BG_CARD);
        cb.setForeground(Theme.TEXT_PRIMARY);
        cb.setFont(Theme.getPlainFont(12f));
    }

    // ─── Add/Edit Dialog ─────────────────────────────────────────────────────
    static class MemberDialog extends JDialog {
        private boolean confirmed = false;
        private Member result;

        private JTextField nameF, emailF, phoneF, ageF, addressF;
        private JComboBox<String> genderC, planC, statusC;

        MemberDialog(JFrame parent, Member existing) {
            super(parent, existing == null ? "Add Member" : "Edit Member", true);
            setSize(480, 480);
            setLocationRelativeTo(parent);
            setLayout(new BorderLayout());
            getContentPane().setBackground(Theme.BG_PANEL);

            JPanel form = new JPanel(new GridBagLayout());
            form.setBackground(Theme.BG_PANEL);
            form.setBorder(new EmptyBorder(20,24,10,24));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(6,4,6,4);

            List<Plan> plans = DataManager.loadPlans();
            String[] planNames = plans.stream().map(Plan::getName).toArray(String[]::new);

            nameF    = field(); emailF = field(); phoneF = field(); ageF = field(); addressF = field();
            genderC  = combo("Male","Female","Other");
            planC    = new JComboBox<>(planNames);
            statusC  = combo("Active","Inactive","Expired");
            styleCombo(genderC); styleCombo(planC); styleCombo(statusC);

            if (existing != null) {
                nameF.setText(existing.getName()); emailF.setText(existing.getEmail());
                phoneF.setText(existing.getPhone()); ageF.setText(String.valueOf(existing.getAge()));
                addressF.setText(existing.getAddress());
                genderC.setSelectedItem(existing.getGender());
                planC.setSelectedItem(existing.getPlanName());
                statusC.setSelectedItem(existing.getStatus());
            }

            int row = 0;
            addRow(form, gbc, row++, "Full Name",  nameF);
            addRow(form, gbc, row++, "Email",      emailF);
            addRow(form, gbc, row++, "Phone",      phoneF);
            addRow(form, gbc, row++, "Gender",     genderC);
            addRow(form, gbc, row++, "Age",        ageF);
            addRow(form, gbc, row++, "Plan",       planC);
            addRow(form, gbc, row++, "Status",     statusC);
            addRow(form, gbc, row++, "Address",    addressF);

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            btns.setBackground(Theme.BG_PANEL);
            JButton ok = mkBtn("Save", Theme.ACCENT_GREEN);
            JButton cancel = mkBtn("Cancel", Theme.ACCENT_RED);
            ok.addActionListener(e -> onSave());
            cancel.addActionListener(e -> dispose());
            btns.add(cancel); btns.add(ok);

            add(form, BorderLayout.CENTER);
            add(btns, BorderLayout.SOUTH);
        }

        private void onSave() {
            try {
                result = new Member();
                result.setName(nameF.getText().trim());
                result.setEmail(emailF.getText().trim());
                result.setPhone(phoneF.getText().trim());
                result.setGender((String)genderC.getSelectedItem());
                result.setAge(Integer.parseInt(ageF.getText().trim()));
                result.setPlanName((String)planC.getSelectedItem());
                result.setStatus((String)statusC.getSelectedItem());
                result.setAddress(addressF.getText().trim());
                result.setJoinDate(LocalDate.now());
                // Calculate expiry based on plan duration
                List<Plan> plans = DataManager.loadPlans();
                String sel = (String)planC.getSelectedItem();
                int months = plans.stream().filter(p->p.getName().equals(sel))
                        .mapToInt(Plan::getDurationMonths).findFirst().orElse(1);
                result.setExpiryDate(LocalDate.now().plusMonths(months));
                confirmed = true;
                dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,"Please enter a valid age.");
            }
        }

        boolean isConfirmed() { return confirmed; }
        Member getMember() { return result; }

        private JTextField field() {
            JTextField f = new JTextField();
            f.setBackground(Theme.BG_CARD);
            f.setForeground(Theme.TEXT_PRIMARY);
            f.setCaretColor(Theme.ACCENT_PRIMARY);
            f.setFont(Theme.getPlainFont(13f));
            f.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.BORDER_COLOR,1), new EmptyBorder(5,8,5,8)));
            return f;
        }

        private JComboBox<String> combo(String... items) { return new JComboBox<>(items); }

        private void addRow(JPanel p, GridBagConstraints g, int row, String lbl, JComponent comp) {
            g.gridx=0; g.gridy=row; g.weightx=0.3;
            JLabel l = new JLabel(lbl); l.setForeground(Theme.TEXT_SECONDARY); l.setFont(Theme.getPlainFont(12f));
            p.add(l,g);
            g.gridx=1; g.weightx=0.7; p.add(comp,g);
        }

        private void styleCombo(JComboBox<?> cb) {
            cb.setBackground(Theme.BG_CARD); cb.setForeground(Theme.TEXT_PRIMARY); cb.setFont(Theme.getPlainFont(12f));
        }

        private JButton mkBtn(String t, Color c) {
            JButton b = new JButton(t); b.setBackground(c); b.setForeground(Color.WHITE);
            b.setFont(Theme.getBoldFont(12f)); b.setBorder(new EmptyBorder(7,18,7,18));
            b.setFocusPainted(false); b.setOpaque(true); return b;
        }
    }
}
