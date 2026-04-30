package ui;

import data.DataManager;
import model.Member;
import model.Payment;
import ui.components.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PaymentPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;
    private JComboBox<String> statusFilter;
    private List<Payment> allPayments = new ArrayList<>();
    private static final String[] COLS = {"ID","Member","Plan","Amount (₹)","Date","Method","Status"};

    public PaymentPanel() {
        setBackground(Theme.BG_PANEL);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24,24,24,24));
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTable(),  BorderLayout.CENTER);
        loadData();
    }

    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout(0,12));
        h.setOpaque(false); h.setBorder(new EmptyBorder(0,0,16,0));
        JLabel title = new JLabel("Payment Records");
        title.setFont(Theme.getBoldFont(18f)); title.setForeground(Theme.TEXT_PRIMARY);
        h.add(title, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));
        controls.setOpaque(false);

        searchField = new JTextField(16); styleField(searchField);
        searchField.addKeyListener(new java.awt.event.KeyAdapter(){
            @Override public void keyReleased(java.awt.event.KeyEvent e){ filterTable(); }
        });

        statusFilter = new JComboBox<>(new String[]{"All Status","Paid","Pending","Overdue"});
        styleCombo(statusFilter);
        statusFilter.addActionListener(e -> filterTable());

        JButton addBtn    = mkBtn("➕  Add Payment",  Theme.ACCENT_GREEN);
        JButton deleteBtn = mkBtn("🗑️  Delete",       Theme.ACCENT_RED);
        JButton refreshBtn= mkBtn("🔄  Refresh",      Theme.ACCENT_CYAN);

        addBtn.addActionListener(e -> openAddDialog());
        deleteBtn.addActionListener(e -> deletePayment());
        refreshBtn.addActionListener(e -> loadData());

        controls.add(searchField); controls.add(statusFilter);
        controls.add(Box.createHorizontalStrut(8));
        controls.add(addBtn); controls.add(deleteBtn); controls.add(refreshBtn);

        // Total revenue label
        JLabel revLabel = new JLabel();
        revLabel.setFont(Theme.getBoldFont(13f));
        revLabel.setForeground(Theme.ACCENT_GOLD);
        revLabel.setName("revLabel");
        controls.add(Box.createHorizontalStrut(20));
        controls.add(revLabel);

        h.add(controls, BorderLayout.CENTER);
        return h;
    }

    private JScrollPane buildTable() {
        model = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r,int c){return false;}
        };
        table = new JTable(model);
        table.setBackground(Theme.BG_CARD); table.setForeground(Theme.TEXT_PRIMARY);
        table.setFont(Theme.getTableFont()); table.setRowHeight(32);
        table.setGridColor(Theme.BORDER_COLOR); table.setSelectionBackground(Theme.BG_HOVER);
        table.setSelectionForeground(Color.WHITE); table.setShowGrid(true);
        table.getTableHeader().setBackground(Theme.BG_SIDEBAR);
        table.getTableHeader().setForeground(Theme.TEXT_SECONDARY);
        table.getTableHeader().setFont(Theme.getHeaderFont());
        table.getTableHeader().setPreferredSize(new Dimension(0,36));

        // Status column renderer
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c){
                super.getTableCellRendererComponent(t,v,sel,foc,r,c);
                String s = v==null?"":v.toString();
                if("Paid".equals(s))    setForeground(Theme.ACCENT_GREEN);
                else if("Pending".equals(s)) setForeground(Theme.ACCENT_ORANGE);
                else                    setForeground(Theme.ACCENT_RED);
                setBackground(sel?Theme.BG_HOVER:Theme.BG_CARD);
                setBorder(new EmptyBorder(0,8,0,0)); return this;
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBackground(Theme.BG_CARD); sp.getViewport().setBackground(Theme.BG_CARD);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR,1));
        return sp;
    }

    private void loadData() {
        allPayments = DataManager.loadPayments();
        filterTable();
    }

    private void filterTable() {
        String s = searchField.getText().toLowerCase().trim();
        String sel = (String)statusFilter.getSelectedItem();
        model.setRowCount(0);
        double total = 0;
        for(Payment p : allPayments){
            boolean ms = p.getMemberName().toLowerCase().contains(s)||p.getPlanName().toLowerCase().contains(s);
            boolean mst= "All Status".equals(sel)||p.getStatus().equals(sel);
            if(ms&&mst){
                model.addRow(new Object[]{p.getId(),p.getMemberName(),p.getPlanName(),
                    String.format("%.0f",p.getAmount()),p.getPaymentDate(),p.getMethod(),p.getStatus()});
                total+=p.getAmount();
            }
        }
        // Update total label
        final double finalTotal = total;
        SwingUtilities.invokeLater(() -> {
            Container h = (Container)((BorderLayout)getLayout()).getLayoutComponent(BorderLayout.NORTH);
            if(h instanceof JPanel){
                for(Component c : ((JPanel)h).getComponents()){
                    if(c instanceof JPanel){
                        for(Component cc : ((JPanel)c).getComponents()){
                            if(cc instanceof JLabel && "revLabel".equals(cc.getName())){
                                ((JLabel)cc).setText("💰  Total: ₹"+(int)finalTotal);
                            }
                        }
                    }
                }
            }
        });
    }

    private void openAddDialog() {
        PayDialog dlg = new PayDialog((JFrame)SwingUtilities.getWindowAncestor(this));
        dlg.setVisible(true);
        if(dlg.confirmed){
            Payment p = dlg.getPayment();
            p.setId(DataManager.nextPaymentId());
            allPayments.add(p);
            DataManager.savePayments(allPayments);
            filterTable();
        }
    }

    private void deletePayment() {
        int row = table.getSelectedRow();
        if(row<0){JOptionPane.showMessageDialog(this,"Select a payment to delete.");return;}
        int id = Integer.parseInt(model.getValueAt(row,0).toString());
        if(JOptionPane.showConfirmDialog(this,"Delete this payment record?","Confirm",
                JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            allPayments.removeIf(p->p.getId()==id);
            DataManager.savePayments(allPayments); filterTable();
        }
    }

    private JButton mkBtn(String t,Color c){ JButton b=new JButton(t); b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFont(Theme.getBoldFont(12f)); b.setBorder(new EmptyBorder(7,14,7,14));
        b.setFocusPainted(false); b.setOpaque(true); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b; }
    private void styleField(JTextField f){ f.setBackground(Theme.BG_CARD); f.setForeground(Theme.TEXT_PRIMARY);
        f.setCaretColor(Theme.ACCENT_PRIMARY); f.setFont(Theme.getPlainFont(13f));
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR,1),new EmptyBorder(6,10,6,10))); }
    private void styleCombo(JComboBox<?> cb){ cb.setBackground(Theme.BG_CARD); cb.setForeground(Theme.TEXT_PRIMARY); cb.setFont(Theme.getPlainFont(12f)); }

    static class PayDialog extends JDialog {
        boolean confirmed = false;
        private JComboBox<String> memberC, planC, methodC, statusC;
        private JTextField amountF;

        PayDialog(JFrame parent){
            super(parent,"Add Payment",true);
            setSize(420,340); setLocationRelativeTo(parent);
            getContentPane().setBackground(Theme.BG_PANEL); setLayout(new BorderLayout());

            JPanel form=new JPanel(new GridBagLayout()); form.setBackground(Theme.BG_PANEL); form.setBorder(new EmptyBorder(20,24,10,24));
            GridBagConstraints g=new GridBagConstraints(); g.fill=GridBagConstraints.HORIZONTAL; g.insets=new Insets(8,4,8,4);

            List<Member> members = DataManager.loadMembers();
            String[] mNames = members.stream().map(m->m.getId()+": "+m.getName()).toArray(String[]::new);
            List<model.Plan> gymPlans = DataManager.loadPlans();
            String[] pNames = gymPlans.stream().map(p -> p.getName()).toArray(String[]::new);

            memberC = new JComboBox<>(mNames); styleC(memberC);
            planC   = new JComboBox<>(pNames); styleC(planC);
            methodC = new JComboBox<>(new String[]{"Cash","Card","UPI","Net Banking"}); styleC(methodC);
            statusC = new JComboBox<>(new String[]{"Paid","Pending","Overdue"}); styleC(statusC);
            amountF = field();

            // Auto-fill amount on plan select
            planC.addActionListener(e -> {
                String sel = (String)planC.getSelectedItem();
                gymPlans.stream().filter(p->p.getName().equals(sel)).findFirst()
                        .ifPresent(p->amountF.setText(String.valueOf((int)p.getPrice())));
            });
            if(gymPlans.size()>0) amountF.setText(String.valueOf((int)gymPlans.get(0).getPrice()));

            addRow(form,g,0,"Member",memberC); addRow(form,g,1,"Plan",planC);
            addRow(form,g,2,"Amount (₹)",amountF); addRow(form,g,3,"Method",methodC);
            addRow(form,g,4,"Status",statusC);

            JPanel btns=new JPanel(new FlowLayout(FlowLayout.RIGHT)); btns.setBackground(Theme.BG_PANEL);
            JButton ok=mkB("Save",Theme.ACCENT_GREEN); JButton cancel=mkB("Cancel",Theme.ACCENT_RED);
            ok.addActionListener(e->{ confirmed=true; dispose(); });
            cancel.addActionListener(e->dispose());
            btns.add(cancel); btns.add(ok);
            add(form,BorderLayout.CENTER); add(btns,BorderLayout.SOUTH);
        }

        Payment getPayment(){
            Payment p=new Payment();
            String ms=(String)memberC.getSelectedItem();
            if(ms!=null&&ms.contains(":")){
                p.setMemberId(Integer.parseInt(ms.split(":")[0].trim()));
                p.setMemberName(ms.substring(ms.indexOf(":")+1).trim());
            }
            p.setPlanName((String)planC.getSelectedItem());
            try{p.setAmount(Double.parseDouble(amountF.getText().trim()));}catch(Exception ignored){p.setAmount(0);}
            p.setPaymentDate(LocalDate.now());
            p.setMethod((String)methodC.getSelectedItem());
            p.setStatus((String)statusC.getSelectedItem());
            return p;
        }

        private JTextField field(){ JTextField f=new JTextField();
            f.setBackground(Theme.BG_CARD); f.setForeground(Theme.TEXT_PRIMARY); f.setCaretColor(Theme.ACCENT_PRIMARY);
            f.setFont(Theme.getPlainFont(13f)); f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR,1),new EmptyBorder(5,8,5,8))); return f; }
        private void styleC(JComboBox<?> cb){ cb.setBackground(Theme.BG_CARD); cb.setForeground(Theme.TEXT_PRIMARY); cb.setFont(Theme.getPlainFont(12f)); }
        private void addRow(JPanel p,GridBagConstraints g,int row,String lbl,JComponent comp){
            g.gridx=0;g.gridy=row;g.weightx=0.35;
            JLabel l=new JLabel(lbl);l.setForeground(Theme.TEXT_SECONDARY);l.setFont(Theme.getPlainFont(12f));
            p.add(l,g);g.gridx=1;g.weightx=0.65;p.add(comp,g); }
        private JButton mkB(String t,Color c){ JButton b=new JButton(t); b.setBackground(c); b.setForeground(Color.WHITE);
            b.setFont(Theme.getBoldFont(12f)); b.setBorder(new EmptyBorder(7,18,7,18)); b.setFocusPainted(false); b.setOpaque(true); return b; }
    }
}
