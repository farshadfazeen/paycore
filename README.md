# PayCore — Payroll Management System

PayCore is a modern Windows desktop payroll management application built with Java, featuring an interactive dashboard, employee management, salary processing and embedded SQLite storage.

## Features

- Interactive payroll analytics dashboard
- Employee management with CRUD operations
- Salary calculation and deduction management
- Payslip generation and printing
- Payroll reports and CSV exports
- Activity notifications
- Customizable workspace settings
- Editable user profiles
- Persistent offline database
- Modern dark interface with expandable navigation

## Technology Stack

| Component | Technology |
|---|---|
| User Interface | Java Swing, Graphics2D |
| Application Logic | Java |
| Database | SQLite |
| Database Connectivity | JDBC |
| Packaging | JPackage, WiX Toolset |
| Java Development Kit | Microsoft OpenJDK 21 |

## Installation

Download the Windows installer from the [Releases](../../releases) section and follow the installation wizard.

No separate Java installation, MySQL server or XAMPP configuration is required.

## Demo Accounts

| Role | Username | Password |
|---|---|---|
| Administrator | admin | 111 |
| Payroll Officer | payroll | 222 |
| Employee | employee | 333 |

## Running from Source

Requirements:

- JDK 21
- Windows PowerShell

```powershell
powershell -ExecutionPolicy Bypass -File .\Run-PayCore.ps1
```

## Database

PayCore automatically creates a local SQLite database at:

`%LOCALAPPDATA%\PayCore\paycore.db`

Application records remain stored locally.

## Known Limitations

- Authentication uses demonstration credentials.
- Payroll calculations use a simplified model.
- Search and refresh functionality require further refinement.
- The Windows installer is unsigned.
- This application is intended for portfolio demonstration, not production payroll processing.

## Version

1.0.0

## Developer

Farshad Fazeen

[GitHub](https://github.com/farshadfazeen)