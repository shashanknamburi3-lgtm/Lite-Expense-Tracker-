# Pennywise - Personal Expense Tracker

A Java web app for the Advanced Java Technology CSE project. It uses Spring MVC, JSP/JSTL, Hibernate ORM, and XAMPP's MySQL-compatible MariaDB.

## Run with XAMPP

1. Start Apache and MySQL in XAMPP.
2. Open `http://localhost/phpmyadmin`, choose **Import**, and select `database/expense_tracker.sql`. This creates a separate `personal_expense_tracker` database with `users`, `categories`, and `expenses` tables.
3. Install JDK 17 or newer. Maven does not need a global install.
4. Open PowerShell in this folder and run:

   ```powershell
   powershell -ExecutionPolicy Bypass -File .\run.ps1
   ```

   First run downloads Maven and Java libraries, so it needs internet access.
5. Open `http://localhost:8080`, create an account with your name, email, and a password, then sign in.

Default connection is `localhost:3306`, user `root`, blank password. If your local XAMPP settings differ, set environment variables first:

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-local-password"
$env:DB_URL = "jdbc:mysql://localhost:3307/personal_expense_tracker?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata"
powershell -ExecutionPolicy Bypass -File .\run.ps1
```

Never commit database or email credentials. Passwords are stored as BCrypt hashes. The app is a student project and has not had an independent security audit; use sample data for demonstrations.

### Upgrading an existing XAMPP database

If you imported the older schema already, do not import the base SQL again. In phpMyAdmin select `personal_expense_tracker` → **Import** → choose `database/auth_migration.sql` and import it once. It preserves existing expense rows. Old demo profiles have no password hash, so they must use password recovery after SMTP is configured, or create a new account with a different email.

### Password recovery email (optional for local use)

Forgot password sends a one-time reset link valid for 30 minutes. Configure SMTP before it can send email. For example, set these environment variables in PowerShell before starting the app (use an SMTP app password, never your normal account password):

```powershell
$env:SPRING_MAIL_HOST = "smtp.example.com"
$env:SPRING_MAIL_PORT = "587"
$env:SPRING_MAIL_USERNAME = "your-sender@example.com"
$env:SPRING_MAIL_PASSWORD = "your-smtp-app-password"
$env:SPRING_MAIL_PROPERTIES_MAIL_SMTP_AUTH = "true"
$env:SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE = "true"
$env:APP_BASE_URL = "http://localhost:8080"
powershell -ExecutionPolicy Bypass -File .\run.ps1
```

For a hosted app, set `APP_BASE_URL` to its HTTPS URL and configure the same SMTP values in the host's secret/environment settings. Never put real credentials in GitHub.

## Features

- Add, list, update, and delete expenses.
- Record amount, date, category, payment method (including UPI), and optional note.
- Filter by month and show the matching total.
- Validate amount, date, category, and note in the browser and server.
- Register and sign in with an email and password; passwords are BCrypt-hashed.
- Recover forgotten passwords using a single-use, 30-minute email link.
- Keep a signed-in account in an HTTP session; logout invalidates it.
- Download the current view or selected month as an Excel-friendly CSV statement.
- Display friendly validation and database errors.

## Database relationships

`users (1) -> (many) expenses (many) <- (1) categories`

The SQL file creates the related tables, including password reset tokens and foreign keys. Hibernate uses `ddl-auto=validate`; it checks the schema and does not change it. The app only connects after you run it.

### UPI transaction data

The app does not connect directly to Google Pay, PhonePe, Paytm, or a bank account. Personal transaction access requires provider/bank support and consent-based financial-data integrations; RBI's Account Aggregator framework is for regulated participants. Never give this app a UPI PIN, bank password, or OTP. For now, enter UPI purchases as expenses and download the statement as CSV. A future safe addition could import a statement file that you export yourself.

## Rubric evidence

Capture phpMyAdmin showing tables and foreign keys; add/read/filter/update/delete in the site; validation feedback; and session logout. Add these screenshots to the final report.

## Build ZIP

From the parent folder in PowerShell:

```powershell
Compress-Archive -Path .\PersonalExpenseTrackerWeb\* -DestinationPath .\EnrollmentNo_Name_SourceCode.zip
```

Exclude `.tools`, `target`, database backups, and credentials.

## Deployment

The Dockerfile builds a runnable WAR. A cloud service cannot reach MySQL running only on your laptop. For a public URL, provision hosted MySQL/MariaDB, import the same SQL, and configure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` as deployment secrets. Do not expose local XAMPP to the internet.
