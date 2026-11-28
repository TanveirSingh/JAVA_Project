
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.Arrays;

public class GroupBillSplitter extends JFrame {

    Color BG=new Color(248,247,251), WHITE=Color.WHITE,
    PURPLE=new Color(207,190,235), LIGHT=new Color(245,240,251),
    TEXT=new Color(55,49,68), MUTED=new Color(125,119,139),
    GREEN=new Color(177,218,201), BORDER=new Color(230,224,237);

    String[] friends=new String[10], descriptions=new String[50];
    double[] totalPaid=new double[10];
    double[][] expenses=new double[50][10];
    int[] payers=new int[50];
    int friendCount=0, expenseCount=0;

    CardLayout cl=new CardLayout();
    JPanel pages=new JPanel(cl);

    JLabel lf=new JLabel("0"), le=new JLabel("0"),
    lt=new JLabel("₹0.00"), status=new JLabel("Ready to manage your expenses");

    JTextField tf=new JTextField(), td=new JTextField(), ta=new JTextField();
    JComboBox<String> payer=new JComboBox<>();
    JTextArea output=new JTextArea();

    DefaultTableModel em,fm;
    JTable et,ft;

    public GroupBillSplitter() {
        setTitle("SplitMate | Expense Manager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(850,620);
        setMinimumSize(new Dimension(680,500));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        em=model("NO.","DESCRIPTION","PAID BY","AMOUNT");
        fm=model("NO.","FRIEND NAME","TOTAL CONTRIBUTION");

        add(sidebar(),BorderLayout.WEST);

        pages.setBackground(BG);
        pages.add(wrap(dashboard()),"Dashboard");
        pages.add(wrap(friendsPage()),"Friends");
        pages.add(wrap(expensesPage()),"Expenses");
        pages.add(wrap(settlementPage()),"Settlement");

        add(pages,BorderLayout.CENTER);
        add(statusBar(),BorderLayout.SOUTH);
        showPage("Dashboard");
        setVisible(true);
    }

    // Common components
    DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns,0) {
            public boolean isCellEditable(int r,int c) { return false; }
        };
    }

    JLabel label(String s,int size,Color color) {
        JLabel l=new JLabel(s);
        l.setFont(new Font("Segoe UI",Font.BOLD,size));
        l.setForeground(color);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    JPanel card() {
        JPanel p=new JPanel();
        p.setBackground(WHITE);
        p.setBorder(BorderFactory.createLineBorder(BORDER));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    JPanel page() {
        JPanel p=new JPanel();
        p.setBackground(BG);
        p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        return p;
    }

    JPanel wrap(JPanel p) {
        JScrollPane s=new JScrollPane(p);
        s.setBorder(BorderFactory.createEmptyBorder());
        s.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        s.getVerticalScrollBar().setUnitIncrement(16);
        s.getViewport().setBackground(BG);
        JPanel h=new JPanel(new BorderLayout());
        h.add(s);
        return h;
    }

    JButton button(String s) {
        JButton b=new JButton(s);
        b.setFont(new Font("Segoe UI",Font.BOLD,11));
        b.setForeground(new Color(48,40,60));
        b.setBackground(PURPLE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8,12,8,12));
        b.setPreferredSize(new Dimension(125,36));
        return b;
    }

    void style(JTextField f,String hint) {
        f.setFont(new Font("Segoe UI",Font.PLAIN,12));
        f.setForeground(TEXT);
        f.setBackground(WHITE);
        f.setCaretColor(PURPLE);
        f.setToolTipText(hint);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createEmptyBorder(7,9,7,9)));
        f.setPreferredSize(new Dimension(150,36));
    }

    JTable table(DefaultTableModel m) {
        JTable t=new JTable(m);
        t.setRowHeight(27);
        t.setFont(new Font("Segoe UI",Font.PLAIN,11));
        t.setForeground(TEXT);
        t.setBackground(WHITE);
        t.setGridColor(BORDER);
        t.setSelectionBackground(LIGHT);
        t.setSelectionForeground(TEXT);
        t.setShowVerticalLines(false);
        t.setFillsViewportHeight(true);

        JTableHeader h=t.getTableHeader();
        h.setBackground(LIGHT);
        h.setForeground(TEXT);
        h.setFont(new Font("Segoe UI",Font.BOLD,10));
        h.setPreferredSize(new Dimension(100,30));
        h.setReorderingAllowed(false);
        return t;
    }

    void showPage(String s) {
        cl.show(pages,s);
        updateStats();
    }

    // Sidebar
    JPanel sidebar() {
        JPanel p=new JPanel();
        p.setBackground(WHITE);
        p.setPreferredSize(new Dimension(150,0));
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,0,1,BORDER),
            BorderFactory.createEmptyBorder(16,10,12,10)));
        p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));

        p.add(label("◈ SplitMate",17,PURPLE));
        p.add(Box.createVerticalStrut(5));
        p.add(label("EXPENSE MANAGER",9,MUTED));
        p.add(Box.createVerticalStrut(28));
        p.add(label("MAIN MENU",10,MUTED));
        p.add(Box.createVerticalStrut(10));

        String[] names={"Dashboard","Friends","Expenses","Settlement"};
        String[] icons={"▦","♙","₹","⇄"};

        for(int i=0;i<4;i++) {
            JButton b=new JButton(icons[i]+"  "+names[i]);
            b.setFont(new Font("Segoe UI",Font.BOLD,12));
            b.setForeground(TEXT);
            b.setBackground(WHITE);
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setFocusPainted(false);
            b.setBorderPainted(false);
            b.setOpaque(true);
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
            b.setBorder(BorderFactory.createEmptyBorder(10,9,10,5));
            b.setMaximumSize(new Dimension(130,40));
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            String name=names[i];
            b.addActionListener(e->showPage(name));
            b.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) { b.setBackground(LIGHT); }
                public void mouseExited(java.awt.event.MouseEvent e) { b.setBackground(WHITE); }
            });
            p.add(b);
            p.add(Box.createVerticalStrut(5));
        }

        p.add(Box.createVerticalGlue());
        JPanel n=card();
        n.setLayout(new BoxLayout(n,BoxLayout.Y_AXIS));
        n.setBorder(BorderFactory.createEmptyBorder(10,9,10,9));
        n.add(label("SPLITMATE PRO",10,PURPLE));
        n.add(Box.createVerticalStrut(5));
        n.add(label("Manage group expenses easily.",10,TEXT));
        n.setMaximumSize(new Dimension(130,75));
        p.add(n);
        p.add(Box.createVerticalStrut(10));
        p.add(label("VERSION 2.0",9,MUTED));
        return p;
    }

    // Dashboard
    JPanel dashboard() {
        JPanel p=page();
        p.add(label("Dashboard Overview",22,TEXT));
        p.add(Box.createVerticalStrut(4));
        p.add(label("Track and manage your group expenses.",12,MUTED));
        p.add(Box.createVerticalStrut(14));

        JPanel stats=new JPanel(new GridLayout(1,3,8,0));
        stats.setOpaque(false);
        stats.add(stat("TOTAL FRIENDS",lf,"People in group",PURPLE));
        stats.add(stat("TOTAL EXPENSES",le,"Transactions",GREEN));
        stats.add(stat("TOTAL SPENDING",lt,"Group spending",PURPLE));
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE,105));
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(stats);
        p.add(Box.createVerticalStrut(14));

        JPanel q=card();
        q.setLayout(new BorderLayout(8,10));
        q.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        q.add(label("Quick Actions",16,TEXT),BorderLayout.NORTH);

        JPanel a=new JPanel(new GridLayout(1,3,8,0));
        a.setOpaque(false);
        a.add(action("Add Friends","Create your group","Open",()->showPage("Friends")));
        a.add(action("Add Expense","Record a payment","Open",()->showPage("Expenses")));
        a.add(action("Split Bill","Calculate shares","Calculate",()->{
            showPage("Settlement"); calculateSplit();
        }));

        q.add(a);
        q.setPreferredSize(new Dimension(500,145));
        q.setMaximumSize(new Dimension(Integer.MAX_VALUE,145));
        q.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(q);
        p.add(Box.createVerticalStrut(14));

        JPanel r=card();
        r.setLayout(new BorderLayout(8,8));
        r.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        r.add(label("Recent Transactions",16,TEXT),BorderLayout.NORTH);
        et=table(em);
        r.add(new JScrollPane(et));
        r.setPreferredSize(new Dimension(500,190));
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE,190));
        r.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(r);
        return p;
    }

    JPanel stat(String title,JLabel value,String desc,Color color) {
        JPanel c=card();
        c.setLayout(new BoxLayout(c,BoxLayout.Y_AXIS));
        c.setBorder(BorderFactory.createEmptyBorder(10,10,9,8));
        c.add(label(title,9,MUTED));
        c.add(Box.createVerticalStrut(7));
        value.setFont(new Font("Segoe UI",Font.BOLD,21));
        value.setForeground(color);
        c.add(value);
        c.add(Box.createVerticalStrut(4));
        c.add(label(desc,9,MUTED));
        return c;
    }

    JPanel action(String title,String desc,String text,Runnable task) {
        JPanel c=new JPanel();
        c.setBackground(LIGHT);
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createEmptyBorder(9,8,9,8)));
        c.setLayout(new BoxLayout(c,BoxLayout.Y_AXIS));
        c.add(label(title,12,TEXT));
        c.add(Box.createVerticalStrut(4));
        c.add(label(desc,9,MUTED));
        c.add(Box.createVerticalGlue());
        JButton b=button(text);
        b.addActionListener(e->task.run());
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.add(b);
        return c;
    }

    // Friends page
    JPanel friendsPage() {
        JPanel p=page();
        p.add(label("Manage Friends",22,TEXT));
        p.add(Box.createVerticalStrut(4));
        p.add(label("Add people who will share the group expenses.",12,MUTED));
        p.add(Box.createVerticalStrut(14));

        JPanel f=card();
        f.setLayout(new BorderLayout(10,8));
        f.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        f.add(label("Add a New Friend",16,TEXT),BorderLayout.NORTH);

        JPanel row=new JPanel(new BorderLayout(8,0));
        row.setOpaque(false);
        tf.setPreferredSize(new Dimension(180,36));
        style(tf,"Enter friend's name");
        row.add(tf);
        JButton b=button("+ Add Friend");
        b.addActionListener(e->addFriend());
        row.add(b,BorderLayout.EAST);
        f.add(row);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE,105));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(f);
        p.add(Box.createVerticalStrut(12));

        JPanel list=card();
        list.setLayout(new BorderLayout(8,8));
        list.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        list.add(label("Friends List",16,TEXT),BorderLayout.NORTH);
        ft=table(fm);
        list.add(new JScrollPane(ft));
        list.setPreferredSize(new Dimension(500,250));
        list.setMaximumSize(new Dimension(Integer.MAX_VALUE,250));
        list.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(list);
        return p;
    }

    // Expenses page
    JPanel expensesPage() {
        JPanel p=page();
        p.add(label("Manage Expenses",22,TEXT));
        p.add(Box.createVerticalStrut(4));
        p.add(label("Record every group transaction.",12,MUTED));
        p.add(Box.createVerticalStrut(14));

        JPanel f=card();
        f.setLayout(new GridBagLayout());
        f.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));

        GridBagConstraints g=new GridBagConstraints();
        g.insets=new Insets(4,4,4,4);
        g.fill=GridBagConstraints.HORIZONTAL;
        g.weightx=1;

        g.gridx=0; g.gridy=0; g.gridwidth=2;
        g.anchor=GridBagConstraints.WEST;
        f.add(label("Add New Transaction",16,TEXT),g);

        g.gridwidth=1; g.gridy=1; g.gridx=0;
        f.add(label("DESCRIPTION",10,MUTED),g);
        g.gridx=1;
        f.add(label("AMOUNT (₹)",10,MUTED),g);

        g.gridy=2; g.gridx=0;
        style(td,"e.g. Dinner, Shopping, Travel");
        f.add(td,g);
        g.gridx=1;
        style(ta,"Enter amount");
        f.add(ta,g);

        g.gridy=3; g.gridx=0;
        f.add(label("PAID BY",10,MUTED),g);
        g.gridx=1;
        f.add(label("",10,MUTED),g);

        g.gridy=4; g.gridx=0;
        payer.setFont(new Font("Segoe UI",Font.PLAIN,12));
        payer.setBackground(WHITE);
        payer.setForeground(TEXT);
        payer.setPreferredSize(new Dimension(150,36));
        f.add(payer,g);

        g.gridx=1;
        JButton save=button("+ Save Expense");
        save.addActionListener(e->addExpense());
        f.add(save,g);

        f.setMaximumSize(new Dimension(Integer.MAX_VALUE,205));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(f);
        p.add(Box.createVerticalStrut(12));

        JPanel h=card();
        h.setLayout(new BorderLayout(8,8));
        h.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        h.add(label("Expense History",16,TEXT),BorderLayout.NORTH);
        h.add(new JScrollPane(table(em)));
        h.setPreferredSize(new Dimension(500,250));
        h.setMaximumSize(new Dimension(Integer.MAX_VALUE,250));
        h.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(h);
        return p;
    }

    // Settlement page
    JPanel settlementPage() {
        JPanel p=page();
        p.add(label("Bill Settlement",22,TEXT));
        p.add(Box.createVerticalStrut(4));
        p.add(label("See who owes money and who should receive it.",12,MUTED));
        p.add(Box.createVerticalStrut(14));

        JPanel s=card();
        s.setLayout(new BorderLayout(8,10));
        s.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        s.add(label("Payment Summary",16,TEXT),BorderLayout.NORTH);

        output.setEditable(false);
        output.setFont(new Font("Consolas",Font.PLAIN,12));
        output.setForeground(TEXT);
        output.setBackground(LIGHT);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setText("Your settlement details will appear here.\n\n"
                +"Add friends and expenses, then click Calculate My Split.");
        s.add(new JScrollPane(output));

        JButton b=button("Calculate My Split");
        b.addActionListener(e->calculateSplit());
        JPanel row=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));
        row.setOpaque(false);
        row.add(b);
        s.add(row,BorderLayout.SOUTH);

        s.setPreferredSize(new Dimension(500,300));
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE,300));
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(s);
        p.add(Box.createVerticalStrut(12));

        JPanel n=card();
        n.setLayout(new BoxLayout(n,BoxLayout.Y_AXIS));
        n.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        n.add(label("HOW IT WORKS",11,PURPLE));
        n.add(Box.createVerticalStrut(6));
        n.add(label("1. Total expenses are calculated.",11,TEXT));
        n.add(label("2. The total is divided equally among friends.",11,TEXT));
        n.add(label("3. The program calculates who pays whom.",11,TEXT));
        n.setMaximumSize(new Dimension(Integer.MAX_VALUE,110));
        n.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(n);
        return p;
    }

    // Status bar
    JPanel statusBar() {
        JPanel p=new JPanel(new BorderLayout());
        p.setBackground(WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1,0,0,0,BORDER),
            BorderFactory.createEmptyBorder(7,12,7,12)));
        status.setFont(new Font("Segoe UI",Font.PLAIN,10));
        status.setForeground(MUTED);
        p.add(status,BorderLayout.WEST);
        p.add(label("SplitMate v2.0 | INR ₹",10,PURPLE),BorderLayout.EAST);
        return p;
    }

    // Add friend
    void addFriend() {
        String name=tf.getText().trim();
        if(name.isEmpty()) { message("Please enter a friend's name."); return; }
        if(friendCount>=10) { message("Maximum 10 friends allowed."); return; }

        for(int i=0;i<friendCount;i++)
            if(friends[i].equalsIgnoreCase(name)) {
                message("This friend already exists."); return;
            }

        friends[friendCount++]=name;
        payer.addItem(name);
        tf.setText("");
        updateStats();
        refreshFriends();
        status.setText("Friend added: "+name);
    }

    // Add expense
    void addExpense() {
        if(friendCount<2) { message("Add at least 2 friends first."); return; }
        if(expenseCount>=50) { message("Maximum 50 expenses allowed."); return; }

        String desc=td.getText().trim();
        if(desc.isEmpty()) { message("Enter an expense description."); return; }

        double amount;
        try { amount=Double.parseDouble(ta.getText().trim()); }
        catch(NumberFormatException e) { message("Enter a valid amount."); return; }

        if(!Double.isFinite(amount)||amount<=0) {
            message("Amount must be greater than zero."); return;
        }

        int who=payer.getSelectedIndex();
        if(who<0) { message("Select who paid."); return; }

        descriptions[expenseCount]=desc;
        payers[expenseCount]=who;
        expenses[expenseCount][who]=amount;

        em.addRow(new Object[]{expenseCount+1,desc,friends[who],
                String.format("₹%.2f",amount)});

        expenseCount++;
        td.setText("");
        ta.setText("");
        updateStats();
        refreshFriends();
        status.setText("Expense saved successfully.");
    }

    // Update statistics
    void updateStats() {
        double total=0;
        for(int i=0;i<friendCount;i++)
            for(int j=0;j<expenseCount;j++) total+=expenses[j][i];

        lf.setText(""+friendCount);
        le.setText(""+expenseCount);
        lt.setText(String.format("₹%.2f",total));
    }

    // Update friends table
    void refreshFriends() {
        fm.setRowCount(0);
        for(int i=0;i<friendCount;i++) {
            double sum=0;
            for(int j=0;j<expenseCount;j++) sum+=expenses[j][i];
            fm.addRow(new Object[]{i+1,friends[i],String.format("₹%.2f",sum)});
        }
    }

    // Calculate settlement
    void calculateSplit() {
        if(friendCount<2||expenseCount==0) {
            message("Add friends and expenses first."); return;
        }

        double total=0;
        for(int j=0;j<friendCount;j++) {
            totalPaid[j]=0;
            for(int i=0;i<expenseCount;i++) totalPaid[j]+=expenses[i][j];
            total+=totalPaid[j];
        }

        double share=total/friendCount;
        double[] balance=new double[friendCount];
        for(int i=0;i<friendCount;i++) balance[i]=totalPaid[i]-share;

        StringBuilder r=new StringBuilder("GROUP EXPENSE SUMMARY\n");
        r.append("==============================\n");
        r.append("Total expenses: ₹").append(String.format("%.2f",total));
        r.append("\nNumber of friends: ").append(friendCount);
        r.append("\nEqual share: ₹").append(String.format("%.2f",share));
        r.append("\n\nPAYMENT SETTLEMENT\n==============================\n");

        boolean found=false;
        for(int i=0;i<friendCount;i++) {
            if(balance[i]<-0.005) {
                for(int j=0;j<friendCount;j++) {
                    if(balance[j]>0.005) {
                        double pay=Math.min(-balance[i],balance[j]);
                        r.append(friends[i]).append(" pays ").append(friends[j])
                         .append(": ₹").append(String.format("%.2f",pay)).append("\n");
                        balance[i]+=pay;
                        balance[j]-=pay;
                        found=true;
                        if(balance[i]>=-0.005) break;
                    }
                }
            }
        }

        if(!found) r.append("Everyone has settled their expenses!");

        r.append("\n\nINDIVIDUAL CONTRIBUTIONS\n==============================\n");
        for(int i=0;i<friendCount;i++)
            r.append(friends[i]).append(" paid: ₹")
             .append(String.format("%.2f",totalPaid[i])).append("\n");

        output.setText(r.toString());
        output.setCaretPosition(0);
        status.setText("Bill calculated successfully.");
    }

    // Reset data
    void resetAll() {
        int c=JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete all group data?",
            "Reset SplitMate",JOptionPane.YES_NO_OPTION);
        if(c!=JOptionPane.YES_OPTION) return;

        friendCount=expenseCount=0;
        Arrays.fill(friends,null);
        Arrays.fill(totalPaid,0);
        for(double[] row:expenses) Arrays.fill(row,0);
        Arrays.fill(descriptions,null);
        Arrays.fill(payers,0);

        payer.removeAllItems();
        em.setRowCount(0);
        fm.setRowCount(0);
        tf.setText("");
        td.setText("");
        ta.setText("");
        output.setText("Your settlement details will appear here.");

        updateStats();
        status.setText("All data has been cleared.");
        showPage("Dashboard");
    }

    void message(String s) {
        JOptionPane.showMessageDialog(this,s,"SplitMate",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->{
            try {
                UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName());
            } catch(Exception e) { e.printStackTrace(); }
            new GroupBillSplitter();
        });
    }
}
