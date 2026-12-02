package payroll.management.system.ui;
import java.nio.file.*;
import java.sql.*;
public final class LocalDatabase {
 private LocalDatabase() {}
 public static Path path() { String local=System.getenv("LOCALAPPDATA"); Path base=(local==null || local.isBlank())?Paths.get(System.getProperty("user.home"),".paycore"):Paths.get(local,"PayCore"); return base.resolve("paycore.db").toAbsolutePath(); }
 public static Connection open() throws SQLException {
  Path file=path();
  try { Files.createDirectories(file.getParent()); } catch(java.io.IOException e){throw new SQLException("Cannot create PayCore data folder",e);}
  Connection c=DriverManager.getConnection("jdbc:sqlite:"+file);
  try(Statement s=c.createStatement()) {
   s.execute("PRAGMA busy_timeout=5000");
   s.execute("PRAGMA foreign_keys=ON");
   s.execute("CREATE TABLE IF NOT EXISTS employee_details (ID INTEGER PRIMARY KEY AUTOINCREMENT, Employee_Name TEXT NOT NULL, Job_Role TEXT NOT NULL, Department TEXT NOT NULL, Basic_Salary INTEGER NOT NULL CHECK(Basic_Salary>=0), Allowance INTEGER NOT NULL CHECK(Allowance>=0))");
   s.execute("CREATE TABLE IF NOT EXISTS salary_details (ID INTEGER PRIMARY KEY AUTOINCREMENT, Employee_ID INTEGER NOT NULL REFERENCES employee_details(ID) ON DELETE RESTRICT, Employee_Name TEXT NOT NULL, Department TEXT NOT NULL, Basic_Salary INTEGER NOT NULL, Allowance INTEGER NOT NULL, Overtime_Hours INTEGER NOT NULL, Overtime_Rate INTEGER NOT NULL, EPF INTEGER NOT NULL, ETF INTEGER NOT NULL, Tax INTEGER NOT NULL, Loan INTEGER NOT NULL, Net_Salary INTEGER NOT NULL)");
   s.execute("CREATE INDEX IF NOT EXISTS idx_salary_employee ON salary_details(Employee_ID)");
   return c;
  } catch(SQLException e){try {c.close();} catch(SQLException close){e.addSuppressed(close);} throw e;}
 }
}
