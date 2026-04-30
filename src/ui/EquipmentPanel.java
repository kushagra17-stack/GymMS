package ui;

import data.DataManager;
import model.Equipment;
import ui.components.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EquipmentPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;
    private JComboBox<String> conditionFilter;
    private List<Equipment> allEquipment = new ArrayList<>();
    private static final String[] COLS = {"ID","Name","Category","Quantity","Condition","Last Serviced"};

    public EquipmentPanel() {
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
        JLabel title = new JLabel("Equipment Inventory");
        title.setFont(Theme.getBoldFont(18f)); title.setForeground(Theme.TEXT_PRIMARY);
        h.add(title, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));
        controls.setOpaque(false);
        searchField = new JTextField(16); styleField(searchField);
        searchField.addKeyListener(new java.awt.event.KeyAdapter(){
            @Override public void keyReleased(java.awt.event.KeyEvent e){ filterTable(); }
        });
        conditionFilter = new JComboBox<>(new String[]{"All Conditions","Good","Fair","Needs Repair"});
        styleCombo(conditionFilter);
        conditionFilter.addActionListener(e -> filterTable());

        JButton addBtn    = mkBtn("➕  Add Equipment", Theme.ACCENT_GREEN);
        JButton editBtn   = mkBtn("✏️  Edit",          Theme.ACCENT_ORANGE);
        JButton deleteBtn = mkBtn("🗑️  Delete",        Theme.ACCENT_RED);
        addBtn.addActionListener(e -> openDialog(null));
        editBtn.addActionListener(e -> openEditDialog());
        deleteBtn.addActionListener(e -> deleteItem());
        controls.add(searchField); controls.add(conditionFilter);
        controls.add(Box.createHorizontalStrut(8));
        controls.add(addBtn); controls.add(editBtn); controls.add(deleteBtn);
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

        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c){
                super.getTableCellRendererComponent(t,v,sel,foc,r,c);
                String s = v==null?"":v.toString();
                if("Good".equals(s)) setForeground(Theme.ACCENT_GREEN);
                else if("Fair".equals(s)) setForeground(Theme.ACCENT_ORANGE);
                else setForeground(Theme.ACCENT_RED);
                setBackground(sel?Theme.BG_HOVER:Theme.BG_CARD);
                setBorder(new EmptyBorder(0,8,0,0)); return this;
            }
        });
        JScrollPane sp = new JScrollPane(table);
        sp.setBackground(Theme.BG_CARD); sp.getViewport().setBackground(Theme.BG_CARD);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR,1));
        return sp;
    }

    private void loadData() { allEquipment=DataManager.loadEquipment(); filterTable(); }

    private void filterTable() {
        String s = searchField.getText().toLowerCase().trim();
        String cond = (String)conditionFilter.getSelectedItem();
        model.setRowCount(0);
        for(Equipment e : allEquipment){
            boolean ms = e.getName().toLowerCase().contains(s)||e.getCategory().toLowerCase().contains(s);
            boolean mc = "All Conditions".equals(cond)||e.getCondition().equals(cond);
            if(ms&&mc) model.addRow(new Object[]{e.getId(),e.getName(),e.getCategory(),e.getQuantity(),e.getCondition(),e.getLastServiced()});
        }
    }

    private void openEditDialog() {
        int row=table.getSelectedRow();
        if(row<0){JOptionPane.showMessageDialog(this,"Select equipment to edit.");return;}
        int id=(int)model.getValueAt(row,0);
        Equipment ex=allEquipment.stream().filter(e->e.getId()==id).findFirst().orElse(null);
        openDialog(ex);
    }

    private void openDialog(Equipment existing) {
        EqDialog dlg = new EqDialog((JFrame)SwingUtilities.getWindowAncestor(this), existing);
        dlg.setVisible(true);
        if(dlg.confirmed){
            Equipment eq=dlg.getEquipment();
            if(existing==null){eq.setId(DataManager.nextEquipmentId());allEquipment.add(eq);}
            else{eq.setId(existing.getId());allEquipment.replaceAll(e->e.getId()==existing.getId()?eq:e);}
            DataManager.saveEquipment(allEquipment); filterTable();
        }
    }

    private void deleteItem() {
        int row=table.getSelectedRow();
        if(row<0){JOptionPane.showMessageDialog(this,"Select equipment to delete.");return;}
        int id=(int)model.getValueAt(row,0);
        String name=(String)model.getValueAt(row,1);
        if(JOptionPane.showConfirmDialog(this,"Delete: "+name+"?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            allEquipment.removeIf(e->e.getId()==id); DataManager.saveEquipment(allEquipment); filterTable();
        }
    }

    private JButton mkBtn(String t,Color c){ JButton b=new JButton(t); b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFont(Theme.getBoldFont(12f)); b.setBorder(new EmptyBorder(7,14,7,14));
        b.setFocusPainted(false); b.setOpaque(true); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b; }
    private void styleField(JTextField f){ f.setBackground(Theme.BG_CARD); f.setForeground(Theme.TEXT_PRIMARY);
        f.setCaretColor(Theme.ACCENT_PRIMARY); f.setFont(Theme.getPlainFont(13f));
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR,1),new EmptyBorder(6,10,6,10))); }
    private void styleCombo(JComboBox<?> cb){ cb.setBackground(Theme.BG_CARD); cb.setForeground(Theme.TEXT_PRIMARY); cb.setFont(Theme.getPlainFont(12f)); }

    static class EqDialog extends JDialog {
        boolean confirmed=false;
        private JTextField nameF,categoryF,quantityF,servicedF;
        private JComboBox<String> conditionC;

        EqDialog(JFrame parent, Equipment ex){
            super(parent,ex==null?"Add Equipment":"Edit Equipment",true);
            setSize(420,330); setLocationRelativeTo(parent);
            getContentPane().setBackground(Theme.BG_PANEL); setLayout(new BorderLayout());

            JPanel form=new JPanel(new GridBagLayout()); form.setBackground(Theme.BG_PANEL); form.setBorder(new EmptyBorder(20,24,10,24));
            GridBagConstraints g=new GridBagConstraints(); g.fill=GridBagConstraints.HORIZONTAL; g.insets=new Insets(8,4,8,4);

            nameF=field(); categoryF=field(); quantityF=field(); servicedF=field();
            conditionC=new JComboBox<>(new String[]{"Good","Fair","Needs Repair"});
            conditionC.setBackground(Theme.BG_CARD); conditionC.setForeground(Theme.TEXT_PRIMARY); conditionC.setFont(Theme.getPlainFont(12f));

            if(ex!=null){ nameF.setText(ex.getName()); categoryF.setText(ex.getCategory());
                quantityF.setText(String.valueOf(ex.getQuantity())); servicedF.setText(ex.getLastServiced());
                conditionC.setSelectedItem(ex.getCondition()); }
            else { servicedF.setText(LocalDate.now().toString()); }

            addRow(form,g,0,"Name",nameF); addRow(form,g,1,"Category",categoryF);
            addRow(form,g,2,"Quantity",quantityF); addRow(form,g,3,"Condition",conditionC);
            addRow(form,g,4,"Last Serviced",servicedF);

            JPanel btns=new JPanel(new FlowLayout(FlowLayout.RIGHT)); btns.setBackground(Theme.BG_PANEL);
            JButton ok=mkB("Save",Theme.ACCENT_GREEN); JButton cancel=mkB("Cancel",Theme.ACCENT_RED);
            ok.addActionListener(e->{ try{ Integer.parseInt(quantityF.getText().trim()); confirmed=true; dispose(); }
                catch(Exception ex2){ JOptionPane.showMessageDialog(this,"Enter valid quantity."); } });
            cancel.addActionListener(e->dispose());
            btns.add(cancel); btns.add(ok);
            add(form,BorderLayout.CENTER); add(btns,BorderLayout.SOUTH);
        }

        Equipment getEquipment(){ Equipment e=new Equipment();
            e.setName(nameF.getText().trim()); e.setCategory(categoryF.getText().trim());
            try{e.setQuantity(Integer.parseInt(quantityF.getText().trim()));}catch(Exception ignored){}
            e.setCondition((String)conditionC.getSelectedItem()); e.setLastServiced(servicedF.getText().trim()); return e; }

        private JTextField field(){ JTextField f=new JTextField();
            f.setBackground(Theme.BG_CARD); f.setForeground(Theme.TEXT_PRIMARY); f.setCaretColor(Theme.ACCENT_PRIMARY);
            f.setFont(Theme.getPlainFont(13f)); f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR,1),new EmptyBorder(5,8,5,8))); return f; }
        private void addRow(JPanel p,GridBagConstraints g,int row,String lbl,JComponent comp){
            g.gridx=0;g.gridy=row;g.weightx=0.35;
            JLabel l=new JLabel(lbl);l.setForeground(Theme.TEXT_SECONDARY);l.setFont(Theme.getPlainFont(12f));
            p.add(l,g);g.gridx=1;g.weightx=0.65;p.add(comp,g); }
        private JButton mkB(String t,Color c){ JButton b=new JButton(t); b.setBackground(c); b.setForeground(Color.WHITE);
            b.setFont(Theme.getBoldFont(12f)); b.setBorder(new EmptyBorder(7,18,7,18)); b.setFocusPainted(false); b.setOpaque(true); return b; }
    }
}
