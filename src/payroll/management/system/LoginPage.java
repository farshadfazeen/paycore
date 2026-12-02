package payroll.management.system;

import javax.swing.*;
import payroll.management.system.ui.LoginView;

/** Entry point retained for existing callers, including MainMenu logout. */
public class LoginPage extends JFrame {
    public LoginPage() {
        super("PayCore | Sign in");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        LoginView view = new LoginView((username, password, role) -> {
            boolean valid = (username.equals("admin") && password.equals("111") && role.equals("Administrator"))
                    || (username.equals("payroll") && password.equals("222") && role.equals("Payroll Officer"))
                    || (username.equals("employee") && password.equals("333") && role.equals("Employee"));
            if (valid) {
                MainMenu menu = new MainMenu(username, role);
                menu.setVisible(true);
                dispose();
            }
            return valid;
        });
        setContentPane(view);
        getRootPane().setDefaultButton(view.signInButton());
        setMinimumSize(new java.awt.Dimension(480, 650));
        setSize(1200, 780);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try (java.sql.Connection c = payroll.management.system.ui.LocalDatabase.open()) {
                new LoginPage().setVisible(true);
            } catch (java.sql.SQLException e) {
                JOptionPane.showMessageDialog(null, "Cannot initialize local database: " + e.getMessage(), "PayCore", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
