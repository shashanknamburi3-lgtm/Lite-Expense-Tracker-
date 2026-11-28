# Pennywise - Personal Expense Tracker

## Task 1: Project definition

**Problem statement:** Small daily purchases are easy to forget and total. Paper notes are easy to lose. Pennywise stores expenses in related tables and presents a monthly summary in a browser.

**Objectives:** Build a Java web interface; use three related database tables; demonstrate Hibernate/JPA persistence and CRUD; validate input; use Spring MVC, JSP, JSTL/EL, and HTTP sessions; calculate monthly totals.

**Functional requirements:** Register and sign in with email/password; recover forgotten passwords by a time-limited email link; manage an account's own expenses; filter by month and download a CSV statement; validate input; logout and clear the session.

## Task 2: Database and persistence

| Table | Key and purpose |
|---|---|
| `users` | `id` primary key, name, unique email, BCrypt password hash; owns expenses. |
| `categories` | `id` primary key and unique name; labels expenses. |
| `expenses` | `id` primary key, user/category foreign keys, decimal amount, date, note, payment method (UPI/card/cash/transfer/other). |
| `password_reset_tokens` | One hashed, single-use reset token per user, with a 30-minute expiry. |

One user has many expenses; one category can label many expenses. Import `database/expense_tracker.sql` yourself in phpMyAdmin. Hibernate/JPA repositories and the service layer implement expense CRUD. Reads and updates are scoped to the current user ID.

## Task 3: AJT implementation

- Spring MVC controllers handle requests on the Servlet container.
- JSP pages use JSTL and EL; no Java scriptlets appear in views.
- BCrypt protects passwords; successful sign-in rotates the session ID.
- Password reset tokens are random, stored only as SHA-256 hashes, expire in 30 minutes, and are single-use. SMTP configuration is needed to email them.
- HTTP session identifies the signed-in account; logout invalidates it.
- Spring services/repositories use constructor injection.
- Hibernate entities map the three relational tables.
- Server and browser checks reject invalid amounts, dates, categories, and long notes; a handler displays database errors.
- CSV statements include all records or the selected month and are scoped to the signed-in user; each expense can be tagged by payment method, including UPI.
- Direct UPI/bank syncing is not included. Consumer bank data requires consent-based integration through an eligible financial-data participant; users should never provide their UPI PIN or bank password to this app.

## Task 4: Final checklist

- Source ZIP and README are included.
- [ ] Import SQL schema in XAMPP/phpMyAdmin.
- [ ] Run the app and capture screenshots of tables, relationships, CRUD, validation, and session handling.
- [ ] Push to the provided Git repository and record its URL.
- [ ] Deploy with a reachable hosted MySQL/MariaDB database and record the verified public URL.
- [ ] Add screenshots and links to the final course PDF/Word submission.

The rubric lists deadlines of 31 July 2026 and 20 November 2026. Both have passed; these materials support finishing and documenting the work but do not change submission dates.
