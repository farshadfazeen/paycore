package payroll.management.system.ui;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Read-only dashboard queries using the existing PayCore schema. */
final class DashboardData {
    long employees, records, departments, covered;
    double basic, allowances, overtime, net;
    final List<String> names = new ArrayList<>();
    final List<Long> counts = new ArrayList<>();
    final List<Object[]> recent = new ArrayList<>();

    static DashboardData load() throws SQLException {
        DashboardData d = new DashboardData();
        try (Connection c = LocalDatabase.open(); Statement s = c.createStatement()) {
            try (ResultSet r = s.executeQuery("SELECT COUNT(*), COUNT(DISTINCT Department) FROM employee_details")) {
                if (r.next()) { d.employees = r.getLong(1); d.departments = r.getLong(2); }
            }
            try (ResultSet r = s.executeQuery("SELECT COUNT(*), COALESCE(SUM(Basic_Salary),0), COALESCE(SUM(Allowance),0), COALESCE(SUM(CAST(Overtime_Hours AS DECIMAL(20,2))*Overtime_Rate),0), COALESCE(SUM(Net_Salary),0) FROM salary_details")) {
                if (r.next()) { d.records=r.getLong(1); d.basic=r.getDouble(2); d.allowances=r.getDouble(3); d.overtime=r.getDouble(4); d.net=r.getDouble(5); }
            }
            try (ResultSet r = s.executeQuery("SELECT COUNT(*) FROM employee_details e WHERE EXISTS (SELECT 1 FROM salary_details p WHERE p.Employee_ID=e.ID)")) {
                if (r.next()) d.covered=r.getLong(1);
            }
            try (ResultSet r = s.executeQuery("SELECT Department, COUNT(*) AS n FROM employee_details GROUP BY Department ORDER BY n DESC, Department ASC")) {
                while(r.next()) { d.names.add(r.getString(1)); d.counts.add(r.getLong(2)); }
            }
            try (ResultSet r = s.executeQuery("SELECT ID, Employee_Name, Department, Net_Salary FROM salary_details ORDER BY ID DESC LIMIT 6")) {
                while(r.next()) d.recent.add(new Object[]{r.getInt(1),r.getString(2),r.getString(3),r.getDouble(4)});
            }
        }
        return d;
    }
}
