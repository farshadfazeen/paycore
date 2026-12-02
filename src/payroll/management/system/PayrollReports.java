package payroll.management.system;
import javax.swing.*;
import java.awt.*;
import payroll.management.system.ui.ModuleView;
public class PayrollReports extends JFrame {
 public PayrollReports() {super("PayCore | PayrollReports");setDefaultCloseOperation(EXIT_ON_CLOSE);setContentPane(new ModuleView(this,3));setMinimumSize(new Dimension(640,480));setSize(1280,800);setLocationRelativeTo(null);setExtendedState(MAXIMIZED_BOTH);}
 public static void main(String[] args){SwingUtilities.invokeLater(()->new PayrollReports().setVisible(true));}
}
