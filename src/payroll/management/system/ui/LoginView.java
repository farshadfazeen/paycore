package payroll.management.system.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.font.TextAttribute;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public final class LoginView extends JPanel {
    @FunctionalInterface
    public interface Authenticator {
        boolean authenticate(String username, String password, String role);
    }

    private static final Color INK = Color.decode("#090E13");
    private static final Color MUTED = Color.decode("#68717D");
    private static final Color LINE = Color.decode("#E0E4E8");
    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final ButtonGroup roles = new ButtonGroup();
    private final JLabel error = label(" ", 11, Font.PLAIN, Color.decode("#B42318"));
    private final JButton login = new JButton("Sign in") {
        @Override protected void paintComponent(Graphics g) {
            Graphics2D a = (Graphics2D) g.create(); quality(a);
            a.setColor(getModel().isRollover() ? Color.decode("#26343C") : INK);
            a.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            a.dispose(); super.paintComponent(g);
        }
    };
    private final JPanel card = new JPanel(new GridBagLayout()) {
        @Override protected void paintComponent(Graphics g) {
            Graphics2D a = (Graphics2D) g.create(); quality(a);
            a.setColor(Color.WHITE);
            a.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
            a.dispose();
        }
    };
    private final JLabel logo = label("PAYCORE", 28, Font.BOLD, Color.WHITE);
    private final BufferedImage image = loadImage();
    private int row;

    public LoginView(Authenticator auth) {
        setLayout(null); setBackground(INK);
        Map<TextAttribute, Object> tracking = new HashMap<>();
        tracking.put(TextAttribute.TRACKING, 0.13f);
        logo.setFont(font(28, Font.BOLD).deriveFont(tracking));
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(23, 25, 19, 25));
        add(logo); add(card);

        put(center("Welcome back", 24, Font.BOLD, INK), 0, 4);
        put(center("Sign in to your payroll workspace.", 12, Font.PLAIN, MUTED), 0, 19);
        put(label("Username", 12, Font.BOLD, INK), 0, 5);
        style(username); put(field(username, null), 39, 12);
        put(label("Password", 12, Font.BOLD, INK), 0, 5);
        style(password);
        char echo = password.getEchoChar();
        JButton show = new JButton("Show");
        show.setFont(font(11, Font.BOLD)); show.setForeground(MUTED);
        show.setContentAreaFilled(false); show.setBorder(new EmptyBorder(0, 8, 0, 10));
        show.addActionListener(e -> {
            boolean hidden = password.getEchoChar() != 0;
            password.setEchoChar(hidden ? (char) 0 : echo);
            show.setText(hidden ? "Hide" : "Show");
        });
        put(field(password, show), 39, 13);
        put(label("Sign in as", 12, Font.BOLD, INK), 0, 6);
        JPanel options = new JPanel(new GridLayout(1, 3, 6, 0));
        options.setOpaque(false);
        options.add(role("Admin", "Administrator", true));
        options.add(role("Payroll", "Payroll Officer", false));
        options.add(role("Employee", "Employee", false));
        put(options, 35, 3);
        put(error, 17, 3);
        login.setFont(font(13, Font.BOLD)); login.setForeground(Color.WHITE);
        login.setContentAreaFilled(false); login.setBorderPainted(false);
        login.setOpaque(false); login.setRolloverEnabled(true);
        login.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        put(login, 40, 15);
        put(center("Need access? Contact your administrator.", 11, Font.PLAIN, MUTED), 0, 0);
        login.addActionListener(e -> {
            char[] chars = password.getPassword();
            try {
                String u = username.getText().trim();
                if (u.isEmpty() || chars.length == 0) {
                    error.setText("Enter your username and password."); return;
                }
                error.setText(" ");
                if (!auth.authenticate(u, new String(chars), roles.getSelection().getActionCommand())) {
                    error.setText("Invalid credentials or user role.");
                    password.setText(""); password.requestFocusInWindow();
                }
            } finally { Arrays.fill(chars, '\0'); }
        });
    }

    private JToggleButton role(String text, String value, boolean selected) {
        JToggleButton b = new JToggleButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D a = (Graphics2D) g.create(); quality(a);
                a.setColor(isSelected() ? INK : Color.WHITE);
                a.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 9, 9);
                a.setColor(isSelected() ? INK : LINE);
                a.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 9, 9);
                a.setFont(getFont()); a.setColor(isSelected() ? Color.WHITE : MUTED);
                FontMetrics fm = a.getFontMetrics();
                a.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()-fm.getHeight())/2+fm.getAscent());
                if (hasFocus()) { a.setColor(Color.decode("#24DCFF")); a.drawRoundRect(2,2,getWidth()-5,getHeight()-5,7,7); }
                a.dispose();
            }
        };
        b.setFont(font(11, Font.BOLD)); b.setActionCommand(value);
        b.setBorderPainted(false); b.setContentAreaFilled(false); b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        roles.add(b); b.setSelected(selected); return b;
    }

    private void put(JComponent c, int height, int bottom) {
        if (height > 0) c.setPreferredSize(new Dimension(270, height));
        GridBagConstraints p = new GridBagConstraints();
        p.gridx=0; p.gridy=row++; p.weightx=1; p.fill=GridBagConstraints.HORIZONTAL;
        p.insets=new Insets(0,0,bottom,0); card.add(c,p);
    }
    private static Font font(int size,int style) { return new Font("Segoe UI",style,size); }
    private static JLabel label(String text,int size,int style,Color color) {
        JLabel l=new JLabel(text); l.setFont(font(size,style)); l.setForeground(color); return l;
    }
    private static JLabel center(String text,int size,int style,Color color) {
        JLabel l=label(text,size,style,color); l.setHorizontalAlignment(SwingConstants.CENTER); return l;
    }
    private static void style(JTextField f) {
        f.setFont(font(13,Font.PLAIN)); f.setForeground(INK); f.setCaretColor(INK);
        f.setOpaque(false); f.setBorder(new EmptyBorder(0,10,0,8));
    }
    private static JPanel field(JComponent c,JButton extra) {
        JPanel p=new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D a=(Graphics2D)g.create(); quality(a);
                a.setColor(Color.decode("#F8F9FA")); a.fillRoundRect(0,0,getWidth()-1,getHeight()-1,9,9);
                a.setColor(c.hasFocus()?Color.decode("#0891B2"):LINE);
                a.drawRoundRect(0,0,getWidth()-1,getHeight()-1,9,9); a.dispose();
            }
        };
        p.setOpaque(false); p.setBorder(new EmptyBorder(1,1,1,1)); p.add(c,BorderLayout.CENTER);
        if(extra!=null)p.add(extra,BorderLayout.EAST);
        c.addFocusListener(new FocusAdapter(){public void focusGained(FocusEvent e){p.repaint();} public void focusLost(FocusEvent e){p.repaint();}});
        return p;
    }
    @Override public void doLayout() {
        int w=getWidth(), h=getHeight();
        int cw=Math.min(340,Math.max(1,w-32)), ch=card.getPreferredSize().height;
        int x=w<760?(w-cw)/2:w-cw-Math.max(32,(int)(w*.08));
        int y=Math.max(8,(h-ch-54)/2);
        logo.setBounds(x,y,cw,38); card.setBounds(x,y+54,cw,ch);
    }
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g); Graphics2D a=(Graphics2D)g.create(); quality(a);
        int w=getWidth(),h=getHeight();
        if(image!=null){double s=Math.max((double)w/image.getWidth(),(double)h/image.getHeight());
            int iw=(int)Math.ceil(image.getWidth()*s),ih=(int)Math.ceil(image.getHeight()*s);
            a.drawImage(image,(w-iw)/2,(h-ih)/2,iw,ih,null);}
        a.setPaint(new GradientPaint(w/3f,0,new Color(0,0,0,0),w,0,new Color(0,0,0,145)));
        a.fillRect(0,0,w,h);
        a.dispose();
    }
    private static void quality(Graphics2D a) {
        a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        a.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        a.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    }
    private static BufferedImage loadImage() {
        for(String name:new String[]{"assets/images/login-background.png","assets/images/login-background.jpg","assets/images/login-background.jpeg"}) {
            try { File f=new File(name); if(f.isFile()){BufferedImage im=ImageIO.read(f);if(im!=null)return im;} }catch(IOException e){System.err.println(e);}
        }
        try(InputStream in=LoginView.class.getResourceAsStream("/assets/images/login-background.png")){if(in!=null)return ImageIO.read(in);}catch(IOException e){System.err.println(e);}
        System.err.println("PayCore background not found."); return null;
    }
    public JButton signInButton(){return login;}
}
