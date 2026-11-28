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
5. Open `http://localhost:8080` and enter a name and email to start a profile.

Default connection is `localhost:3306`, user `root`, blank password. If your local XAMPP settings differ, set environment variables first:

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-local-password"
$env:DB_URL = "jdbc:mysql://localhost:3307/personal_expense_tracker?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata"
powershell -ExecutionPolicy Bypass -File .\run.ps1
```

Never commit actual database credentials. This profile screen is a classroom demo, not password authentication; do not use it for real financial data.

## Features

- Add, list, update, and delete expenses.
- Record amount, date, category, and optional note.
- Filter by month and show the matching total.
- Validate amount, date, category, and note in the browser and server.
- Keep a profile in an HTTP session; logout invalidates it.
- Display friendly validation and database errors.

## Database relationships

`users (1) -> (many) expenses (many) <- (1) categories`

The SQL file creates three related tables and foreign keys. Hibernate uses `ddl-auto=validate`; it checks the schema and does not change it. The app only connects after you run it.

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
