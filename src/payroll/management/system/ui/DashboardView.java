package payroll.management.system.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.font.TextAttribute;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/** PayCore dashboard: custom Swing rendering, no external UI library. */
public final class DashboardView extends JPanel {
    private static final Color BG = Color.decode("#090E13"), CYAN=Color.decode("#24DCFF"), GREEN=Color.decode("#59D585"), GOLD=Color.decode("#FFD500"), WHITE=Color.WHITE, MUTED=Color.decode("#9CAEB9"), EDGE=Color.decode("#2B3B44");
    private final Consumer<String> navigate;
    private final JPanel content = new JPanel();
    private final JLabel status = label("Connecting to database...",12,MUTED,Font.PLAIN);
    private final JButton refresh = button("↻  Refresh", CYAN);
    private DashboardData data;
    private final Rail rail;
    private final JScrollPane scroll;
    private final JLabel[] metrics = new JLabel[4];
    private final Plot salary = new Plot(0), department = new Plot(1), coverage = new Plot(2);
    private final DefaultTableModel rows = new DefaultTableModel(new Object[]{"Record", "Employee", "Department", "Net salary (LKR)"},0) {
        @Override public boolean isCellEditable(int r,int c){return false;}
    };

    public DashboardView(Consumer<String> navigate) {
        this.navigate=navigate;
        setLayout(new BorderLayout(16,0));
        setBorder(new EmptyBorder(16,16,16,20));
        setBackground(BG);
        rail=new Rail(); add(rail,BorderLayout.WEST);
        content.setOpaque(false); content.setLayout(new BoxLayout(content,BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(0,0,12,6));
        build();
        scroll=new JScrollPane(content); UiPolish.scroll(scroll); scroll.setBorder(null); scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false); scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getVerticalScrollBar().setBackground(BG);
        add(scroll,BorderLayout.CENTER);
        refresh.addActionListener(e -> load());
        load();
    }
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g); Graphics2D a=(Graphics2D)g.create(); quality(a);
        a.setPaint(new RadialGradientPaint(new Point2D.Float(getWidth()*.12f, 0), Math.max(1,getWidth()*.75f),new float[]{0,.65f,1},new Color[]{new Color(9,54,64),BG,BG}));
        a.fillRect(0,0,getWidth(),getHeight()); a.dispose();
    }
    private void build() {
        JPanel header=transparent(new BorderLayout(12,0));
        JPanel identity=transparent(new GridLayout(2,1,0,1));
        JLabel brand=label("PAYCORE",24,WHITE,Font.BOLD|Font.ITALIC);
        Map<TextAttribute,Object> attrs=new HashMap<>(); attrs.put(TextAttribute.TRACKING,.13f); brand.setFont(brand.getFont().deriveFont(attrs));
        identity.add(brand); identity.add(label("PAYROLL MANAGEMENT  /  WORKSPACE",10,MUTED,Font.PLAIN));
        header.add(identity,BorderLayout.WEST);
        JPanel tools=transparent(new FlowLayout(FlowLayout.RIGHT,10,8));
        tools.add(label(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy",Locale.ENGLISH)),12,MUTED,Font.PLAIN)); tools.add(refresh); header.add(tools,BorderLayout.EAST);
        addRow(header,64); gap(12);
        JPanel intro=transparent(new BorderLayout());
        JPanel titles=transparent(new GridLayout(2,1,0,2)); titles.add(label("Payroll overview",30,WHITE,Font.BOLD)); titles.add(label("Monitor your people, salary records and payroll operations.",13,MUTED,Font.PLAIN)); intro.add(titles,BorderLayout.WEST);
        intro.add(status,BorderLayout.EAST); addRow(intro,66); gap(13);
        JPanel kpis=transparent(new GridLayout(1,4,12,0));
        String[] captions={"Employees","Recorded net salary","Salary records","Departments"};
        String[] hints={"Employee directory","All saved salary records","All payroll entries","Employee departments"};
        Color[] tones={CYAN,GREEN,GOLD,CYAN};
        for(int i=0;i<4;i++){
            Surface k=new Surface(tones[i]); k.setLayout(new BorderLayout(0,6));
            k.add(label(captions[i],12,MUTED,Font.PLAIN),BorderLayout.NORTH);
            metrics[i]=label("—",i==1?22:30,WHITE,Font.BOLD); k.add(metrics[i],BorderLayout.CENTER);
            k.add(label(hints[i],10,tones[i],Font.PLAIN),BorderLayout.SOUTH); kpis.add(k);
        }
        addRow(kpis,116); gap(13);
        JPanel charts=transparent(new GridBagLayout());
        GridBagConstraints c=new GridBagConstraints(); c.gridy=0;c.weighty=1;c.fill=GridBagConstraints.BOTH;c.gridx=0;c.weightx=.58;c.insets=new Insets(0,0,0,12);
        charts.add(chartCard("Salary composition","Totals across saved salary records",salary,CYAN),c);
        c.gridx=1;c.weightx=.42;c.insets=new Insets(0,0,0,0); charts.add(chartCard("Department distribution","Employee headcount by department",department,GREEN),c);
        addRow(charts,278); gap(13);
        JPanel lower=transparent(new GridBagLayout()); c.gridx=0;c.weightx=.34;c.insets=new Insets(0,0,0,12);
        lower.add(chartCard("Payroll coverage","Employees with a salary record",coverage,GOLD),c);
        c.gridx=1;c.weightx=.66;c.insets=new Insets(0,0,0,0); lower.add(recordsCard(),c);
        addRow(lower,240); gap(13);
        Surface actions=new Surface(CYAN); actions.setLayout(new BorderLayout(0,12)); actions.add(label("Quick actions",15,WHITE,Font.BOLD),BorderLayout.NORTH);
        JPanel links=transparent(new GridLayout(1,4,8,0));
        for(String s:new String[]{"Employees","Salary Calculation","Payslips","Reports"}) { JButton b=button(s,CYAN); b.addActionListener(e->navigate.accept(s)); links.add(b); }
        actions.add(links,BorderLayout.CENTER); addRow(actions,96); gap(8);
        addRow(label("PayCore  /  Payroll workspace",11,MUTED,Font.PLAIN),22);
    }
    private Surface chartCard(String name,String sub,JComponent chart,Color color){
        Surface p=new Surface(color); p.setLayout(new BorderLayout(0,9)); JPanel heading=transparent(new GridLayout(2,1,0,2)); heading.add(label(name,15,WHITE,Font.BOLD));heading.add(label(sub,11,MUTED,Font.PLAIN));p.add(heading,BorderLayout.NORTH);p.add(chart,BorderLayout.CENTER);return p;
    }
    private Surface recordsCard(){
        Surface p=new Surface(CYAN);p.setLayout(new BorderLayout(0,8));
        JPanel h=transparent(new BorderLayout());h.add(label("Salary records",15,WHITE,Font.BOLD),BorderLayout.WEST); JButton all=button("View reports",CYAN);all.addActionListener(e->navigate.accept("Reports"));h.add(all,BorderLayout.EAST);p.add(h,BorderLayout.NORTH);
        JTable t=new JTable(rows);t.setFont(font(12,Font.PLAIN));t.setForeground(WHITE);t.setBackground(new Color(15,25,32));t.setSelectionBackground(new Color(23,61,69));t.setSelectionForeground(WHITE);t.setRowHeight(29);t.setShowGrid(false);t.setFillsViewportHeight(true);t.getTableHeader().setReorderingAllowed(false);t.getTableHeader().setBackground(new Color(24,38,46));t.getTableHeader().setForeground(MUTED);t.getTableHeader().setFont(font(11,Font.BOLD));
        t.getColumnModel().getColumn(0).setPreferredWidth(48);t.getColumnModel().getColumn(1).setPreferredWidth(180);t.getColumnModel().getColumn(2).setPreferredWidth(110);t.getColumnModel().getColumn(3).setPreferredWidth(125);
        DefaultTableCellRenderer money=new DefaultTableCellRenderer();money.setHorizontalAlignment(SwingConstants.RIGHT);t.getColumnModel().getColumn(3).setCellRenderer(money);
        UiPolish.table(t); JScrollPane sp=new JScrollPane(t);UiPolish.scroll(sp);sp.setBorder(null);sp.getViewport().setBackground(t.getBackground());p.add(sp,BorderLayout.CENTER);return p;
    }
    private void addRow(JComponent p,int height){p.setAlignmentX(Component.LEFT_ALIGNMENT);p.setPreferredSize(new Dimension(1,height));p.setMaximumSize(new Dimension(Integer.MAX_VALUE,height));p.setMinimumSize(new Dimension(1,height));content.add(p);}
    private void gap(int h){content.add(Box.createVerticalStrut(h));}
    private void load(){
        refresh.setEnabled(false);status.setText("Loading records...");status.setForeground(MUTED);
        new SwingWorker<DashboardData,Void>(){
            @Override protected DashboardData doInBackground()throws Exception{return DashboardData.load();}
            @Override protected void done(){
                try{data=get();metrics[0].setText(number(data.employees));metrics[1].setText("LKR "+compact(data.net));metrics[1].setToolTipText("LKR "+number(data.net));metrics[2].setText(number(data.records));metrics[3].setText(number(data.departments));rows.setRowCount(0);for(Object[] r:data.recent){Object[] copy=r.clone();copy[3]=number(((Number)r[3]).doubleValue());rows.addRow(copy);}status.setText("\u25CF  Database connected");status.setForeground(GREEN);}
                catch(Exception ex){data=null;for(JLabel m:metrics)m.setText("—");rows.setRowCount(0);status.setText("Database unavailable — retry");status.setForeground(GOLD);status.setToolTipText(ex.getCause()==null?ex.toString():ex.getCause().toString());}
                finally{refresh.setEnabled(true);salary.repaint();department.repaint();coverage.repaint();}
            }
        }.execute();
    }
    private final class Rail extends JPanel {
        private boolean expanded=false;
        private final java.util.List<Nav> items=new java.util.ArrayList<>();
        private javax.swing.Timer hover;
        Rail(){
            setOpaque(false);setLayout(new BoxLayout(this,BoxLayout.Y_AXIS));setBorder(new EmptyBorder(14,8,14,8));setPreferredSize(new Dimension(64,1));
            Nav top=new Nav("PayCore",9,()->load());addNav(top);add(Box.createVerticalStrut(24));
            String[] labels={"Dashboard","Employees","Salary Calculation","Payslips","Reports"};for(int i=0;i<labels.length;i++){final String s=labels[i];addNav(new Nav(s,i,()->{if(s.equals("Dashboard")){scroll.getVerticalScrollBar().setValue(0);load();}else navigate.accept(s);}));}
            add(Box.createVerticalGlue());
            String[] extra={"Notifications","Settings","Profile","Logout"};for(int i=0;i<extra.length;i++){final String s=extra[i];addNav(new Nav(s,i+5,()->{navigate.accept(s);}));}
            hover=new javax.swing.Timer(100,e->{if(!isShowing())return;PointerInfo pointer=MouseInfo.getPointerInfo();if(pointer==null)return;Point p=pointer.getLocation();SwingUtilities.convertPointFromScreen(p,this);boolean inside=contains(p)&&WorkspacePrefs.expand()&&getWidth()>0&&DashboardView.this.getWidth()>850;if(inside!=expanded){expanded=inside;setPreferredSize(new Dimension(expanded?212:64,1));DashboardView.this.revalidate();DashboardView.this.repaint();}});
        }
        @Override public void addNotify(){super.addNotify();hover.start();}
        @Override public void removeNotify(){hover.stop();super.removeNotify();}
        private void addNav(Nav n){items.add(n);n.setAlignmentX(Component.CENTER_ALIGNMENT);add(n);add(Box.createVerticalStrut(4));}
        @Override protected void paintComponent(Graphics g){Graphics2D a=(Graphics2D)g.create();quality(a);a.setColor(new Color(17,28,35));a.fillRoundRect(0,0,getWidth()-1,getHeight()-1,36,36);a.setColor(EDGE);a.drawRoundRect(0,0,getWidth()-1,getHeight()-1,36,36);a.dispose();}
        private final class Nav extends JButton {
            final String name;final int type;
            Nav(String name,int type,Runnable action){this.name=name;this.type=type;setToolTipText(name);getAccessibleContext().setAccessibleName(name);setPreferredSize(new Dimension(48,43));setMaximumSize(new Dimension(Integer.MAX_VALUE,43));setMinimumSize(new Dimension(48,43));setOpaque(false);setContentAreaFilled(false);setBorderPainted(false);setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));setRolloverEnabled(true);addActionListener(e->action.run());}
            @Override protected void paintComponent(Graphics g){Graphics2D a=(Graphics2D)g.create();quality(a);boolean active=type==0;int w=getWidth(),h=getHeight();if(active||getModel().isRollover()||hasFocus()){a.setColor(active?new Color(25,68,77):new Color(32,46,54));a.fillRoundRect(1,1,w-2,h-2,20,20);}a.setColor(active?CYAN:MUTED);drawIcon(a,type,14,(h-20)/2);if(expanded){a.setFont(font(12,active?Font.BOLD:Font.PLAIN));a.setColor(active?CYAN:WHITE);a.drawString(name,43,(h-a.getFontMetrics().getHeight())/2+a.getFontMetrics().getAscent());}a.dispose();}
        }
    }
    private static void drawIcon(Graphics2D a,int type,int x,int y){
        Graphics2D g=(Graphics2D)a.create();g.translate(x,y);g.setStroke(new BasicStroke(1.7f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        switch(type){
            case 0:for(int i=0;i<4;i++)g.drawRoundRect(1+(i%2)*10,1+(i/2)*10,7,7,3,3);break;
            case 1:g.drawOval(6,1,8,8);g.drawArc(2,10,16,12,0,180);break;
            case 2:g.drawRoundRect(3,1,14,18,3,3);g.drawLine(6,6,14,6);for(int i=0;i<3;i++)for(int j=0;j<2;j++)g.fillOval(6+j*6,9+i*3,2,2);break;
            case 3:g.drawRoundRect(3,1,14,18,3,3);g.drawLine(6,6,14,6);g.drawLine(6,10,14,10);g.drawLine(6,14,11,14);break;
            case 4:g.drawLine(2,18,19,18);g.drawLine(2,18,2,2);g.drawRect(5,10,3,5);g.drawRect(10,6,3,9);g.drawRect(15,2,3,13);break;
            case 5:g.drawArc(4,2,12,13,0,180);g.drawLine(4,8,3,15);g.drawLine(16,8,17,15);g.drawLine(3,15,17,15);g.drawArc(8,16,4,3,180,180);break;
            case 6:g.drawOval(4,4,12,12);g.drawOval(8,8,4,4);for(int i=0;i<8;i++){double t=i*Math.PI/4;g.drawLine(10+(int)(6*Math.cos(t)),10+(int)(6*Math.sin(t)),10+(int)(9*Math.cos(t)),10+(int)(9*Math.sin(t)));}break;
            case 7:g.drawOval(1,1,18,18);g.drawOval(7,4,6,6);g.drawArc(4,11,12,8,0,180);break;
            case 8:g.drawRoundRect(2,2,10,16,2,2);g.drawLine(8,10,19,10);g.drawLine(15,6,19,10);g.drawLine(15,14,19,10);break;
            default:g.setFont(font(17,Font.BOLD|Font.ITALIC));g.drawString("P",4,17);
        }g.dispose();
    }
    private final class Plot extends JPanel {
        final int kind;Plot(int kind){this.kind=kind;setOpaque(false);}
        @Override protected void paintComponent(Graphics g){super.paintComponent(g);Graphics2D a=(Graphics2D)g.create();quality(a);if(data==null){a.setColor(MUTED);a.setFont(font(12,Font.PLAIN));centerText(a,"No data available",getWidth()/2,getHeight()/2);a.dispose();return;}if(kind==0)salaryPlot(a);else if(kind==1)departmentPlot(a);else coveragePlot(a);a.dispose();}
        private void salaryPlot(Graphics2D a){
            double[] v={data.basic,data.allowances,data.overtime,data.net};String[] n={"Basic","Allowances","Overtime","Net salary"};Color[] cs={CYAN,GREEN,GOLD,new Color(120,211,255)};
            int w=getWidth(),h=getHeight(),left=57,base=h-26,top=17,plot=Math.max(1,w-left-10);double max=1;for(double x:v)max=Math.max(max,Math.abs(x));boolean neg=false;for(double x:v)if(x<0)neg=true;int zero=neg?(base+top)/2:base;int available=Math.max(1,zero-top);
            a.setFont(font(10,Font.PLAIN));for(int i=0;i<=4;i++){int y=zero-i*available/4;a.setColor(EDGE);a.drawLine(left,y,w-8,y);a.setColor(MUTED);a.drawString(compact(max*i/4),2,y+4);}
            int slot=plot/4,bw=Math.max(5,Math.min(48,slot/2));for(int i=0;i<4;i++){int bh=(int)(Math.abs(v[i])/max*available),x=left+i*slot+(slot-bw)/2,y=v[i]<0?zero:zero-bh;Color color=cs[i];if(bh>0){for(int glow=8;glow>0;glow-=2){a.setColor(new Color(color.getRed(),color.getGreen(),color.getBlue(),8));a.fillRoundRect(x-glow/2,y-glow/2,bw+glow,bh+glow,10,10);}a.setPaint(new GradientPaint(x,y,color,x+bw,y+Math.max(1,bh),new Color(color.getRed()/4,color.getGreen()/4,color.getBlue()/4)));a.fillRoundRect(x,y,bw,bh,8,8);}a.setColor(WHITE);centerText(a,compact(v[i]),x+bw/2,v[i]<0?Math.min(base-2,y+bh+12):Math.max(10,y-5));a.setColor(MUTED);centerText(a,n[i],x+bw/2,h-7);}
        }
        private void departmentPlot(Graphics2D a){
            int w=getWidth(),h=getHeight();a.setFont(font(11,Font.PLAIN));if(data.names.isEmpty()){a.setColor(MUTED);centerText(a,"No employees recorded",w/2,h/2);return;}
            int shown=Math.min(5,data.names.size());long max=Math.max(1,data.counts.get(0));int step=Math.max(25,(h-18)/shown);Color[] tones={CYAN,GREEN,GOLD,new Color(125,195,235),new Color(158,190,173)};
            for(int i=0;i<shown;i++){int y=i*step+12;String name=data.names.get(i);if(name==null||name.isEmpty())name="Unspecified";a.setColor(WHITE);a.drawString(shorten(a,name,w-60),1,y);a.setColor(MUTED);String count=number(data.counts.get(i));a.drawString(count,w-a.getFontMetrics().stringWidth(count)-2,y);int bar=Math.max(1,(int)((w-4)*data.counts.get(i)/(double)max));a.setColor(new Color(29,43,51));a.fillRoundRect(1,y+6,w-3,9,9,9);a.setPaint(new GradientPaint(1,y,tones[i].darker(),1+bar,y,tones[i]));a.fillRoundRect(1,y+6,bar,9,9,9);}
            if(data.names.size()>shown){a.setColor(MUTED);a.drawString("Top 5 of "+data.names.size()+" departments",1,h-2);}
        }
        private void coveragePlot(Graphics2D a){
            int w=getWidth(),h=getHeight();double percent=data.employees==0?0:100.0*data.covered/data.employees;int size=Math.max(20,Math.min(w-24,h-35));int x=(w-size)/2,y=2;a.setStroke(new BasicStroke(12,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));a.setColor(new Color(31,45,53));a.drawArc(x+8,y+8,size-16,size-16,90,360);if(percent>0){a.setPaint(new GradientPaint(x,y,CYAN,x+size,y+size,GREEN));a.drawArc(x+8,y+8,size-16,size-16,90,-(int)Math.round(percent*3.6));}a.setFont(font(27,Font.BOLD));a.setColor(WHITE);centerText(a,data.employees==0?"—":String.format(Locale.ROOT,"%.0f%%",percent),w/2,y+size/2+8);a.setFont(font(11,Font.PLAIN));a.setColor(MUTED);centerText(a,data.covered+" of "+data.employees+" employees",w/2,h-5);
        }
    }
    private static final class Surface extends JPanel {
        final Color tint;Surface(Color tint){this.tint=tint;setOpaque(false);setBorder(new EmptyBorder(14,15,13,15));}
        @Override protected void paintComponent(Graphics g){Graphics2D a=(Graphics2D)g.create();quality(a);int w=getWidth(),h=getHeight();a.setPaint(new GradientPaint(0,0,new Color(23,39,47),w,h,new Color(14,21,28)));a.fillRoundRect(0,0,w-1,h-1,20,20);a.setPaint(new RadialGradientPaint(new Point2D.Float(w*.1f,0),Math.max(1,w*.65f),new float[]{0,1},new Color[]{new Color(tint.getRed(),tint.getGreen(),tint.getBlue(),19),new Color(tint.getRed(),tint.getGreen(),tint.getBlue(),0)}));a.fillRoundRect(0,0,w-1,h-1,20,20);a.setColor(EDGE);a.drawRoundRect(0,0,w-1,h-1,20,20);a.dispose();}
    }
    private static JButton button(String text,Color color){boolean refresh=text.startsWith("↻");JButton b=new JButton(refresh?text.substring(1).trim():text){@Override protected void paintComponent(Graphics g){Graphics2D a=(Graphics2D)g.create();quality(a);a.setColor(getModel().isRollover()?new Color(31,62,70):new Color(21,36,44));a.fillRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);a.setColor(hasFocus()?CYAN:EDGE);a.drawRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);a.dispose();super.paintComponent(g);}};b.setFont(font(12,Font.BOLD));b.setForeground(color);b.setContentAreaFilled(false);b.setBorderPainted(false);b.setOpaque(false);b.setFocusPainted(false);b.setBorder(new EmptyBorder(8,12,8,12));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));if(refresh)UiPolish.refreshIcon(b);return b;}
    private static JPanel transparent(LayoutManager l){JPanel p=new JPanel(l);p.setOpaque(false);return p;}
    private static Font font(int size,int style){return new Font("Segoe UI",style,size);}
    private static JLabel label(String s,int size,Color color,int style){JLabel l=new JLabel(s);l.setFont(font(size,style));l.setForeground(color);return l;}
    private static void quality(Graphics2D a){a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);a.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);}
    private static void centerText(Graphics2D a,String s,int x,int y){a.drawString(s,x-a.getFontMetrics().stringWidth(s)/2,y);}
    private static String shorten(Graphics2D a,String s,int width){if(a.getFontMetrics().stringWidth(s)<=width)return s;while(s.length()>1&&a.getFontMetrics().stringWidth(s+"…")>width)s=s.substring(0,s.length()-1);return s+"…";}
    private static String number(double n){return NumberFormat.getNumberInstance(Locale.US).format(n);}
    private static String compact(double n){double abs=Math.abs(n);if(abs>=1e9)return String.format(Locale.ROOT,"%.2fB",n/1e9);if(abs>=1e6)return String.format(Locale.ROOT,"%.2fM",n/1e6);if(abs>=1e3)return String.format(Locale.ROOT,"%.1fk",n/1e3);return number(n);}
}
