package payroll.management.system;
import javax.swing.*;
import java.awt.*;
import payroll.management.system.ui.*;
public class MainMenu extends JFrame {
 public static final String[] PAGES={"Dashboard","Employees","Salary Calculation","Payslips","Reports","Notifications","Settings","Profile","Logout"};
 private final String user,role;
 public MainMenu(){this("guest","Local preview");}
 public MainMenu(String user,String role){super("PayCore | Dashboard");this.user=user;this.role=role;setDefaultCloseOperation(EXIT_ON_CLOSE);setMinimumSize(new Dimension(640,480));setSize(1280,800);setLocationRelativeTo(null);setExtendedState(MAXIMIZED_BOTH);navigate("Dashboard");}
 public String signedInUser(){return user;}
 public void navigate(String page){if("Logout".equals(page)){if(!WorkspacePrefs.confirmLogout() || JOptionPane.showConfirmDialog(this,"Sign out of PayCore?","Sign out",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){new LoginPage().setVisible(true);dispose();}return;}int n=java.util.Arrays.asList(PAGES).indexOf(page);if(n<0)return;JPanel view=n==0?new DashboardView(this::navigate):n<=4?new ModuleView(this,n-1):new WorkspaceView(this,page,user,role);setContentPane(view);setTitle("PayCore | "+page);revalidate();repaint();}
 public static void main(String[] args){SwingUtilities.invokeLater(()->new MainMenu().setVisible(true));}
}
