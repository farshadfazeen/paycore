package payroll.management.system;
import javax.swing.*;
import java.awt.*;
import payroll.management.system.ui.ModuleView;
public class SalaryCalculation extends JFrame {
 public SalaryCalculation() {super("PayCore | SalaryCalculation");setDefaultCloseOperation(EXIT_ON_CLOSE);setContentPane(new ModuleView(this,1));setMinimumSize(new Dimension(640,480));setSize(1280,800);setLocationRelativeTo(null);setExtendedState(MAXIMIZED_BOTH);}
 public static void main(String[] args){SwingUtilities.invokeLater(()->new SalaryCalculation().setVisible(true));}
}
