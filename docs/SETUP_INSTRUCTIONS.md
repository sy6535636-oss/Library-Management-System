# Library Management System — Setup Instructions
## University of Bedfordshire | CIS096-1

---

## Prerequisites
Before running, make sure you have:
- ✅ Java JDK 17 or later
- ✅ Eclipse IDE (2021-12 or newer)
- ✅ JavaFX SDK 17 (download from https://gluonhq.com/products/javafx/)
- ✅ MySQL Server 8.0 running locally
- ✅ MySQL Connector/J JAR (mysql-connector-j-8.x.x.jar)

---

## Step 1 — Set Up the Database

1. Open **MySQL Workbench** or the MySQL command line
2. Run the file: `library.sql`

```sql
source path/to/library.sql;
```

This creates the `library_db` database with tables and sample data.

**Default admin login:**
- Email: `admin@library.com`
- Password: `admin123`

---

## Step 2 — Import the Project into Eclipse

1. Open Eclipse → **File → Import → General → Existing Projects into Workspace**
2. Browse to the `LibraryManagementSystem` folder
3. Click **Finish**

---

## Step 3 — Add JavaFX SDK to Build Path

1. Right-click the project → **Build Path → Configure Build Path**
2. Go to **Libraries** tab → **Add External JARs**
3. Navigate to your JavaFX SDK folder → `lib/` folder
4. Select ALL `.jar` files inside `lib/` → Click **Open** → **Apply and Close**

---

## Step 4 — Add MySQL Connector JAR

1. Right-click the project → **Build Path → Add External JARs**
2. Browse to `mysql-connector-j-8.x.x.jar`
3. Click **Open** → **Apply and Close**

---

## Step 5 — Configure VM Arguments (Required for JavaFX!)

1. Right-click `main/Main.java` → **Run As → Run Configurations**
2. Click the **Arguments** tab
3. In **VM arguments**, paste:

```
--module-path "C:\path\to\javafx-sdk-17\lib" --add-modules javafx.controls,javafx.fxml
```

> Replace `C:\path\to\javafx-sdk-17\lib` with your actual JavaFX SDK path.
> On Mac/Linux use forward slashes: `/home/user/javafx-sdk-17/lib`

4. Click **Apply** → **Run**

---

## Step 6 — Update Database Password

Open: `src/database/DatabaseConnection.java`

Change this line to match your MySQL root password:
```java
private static final String PASSWORD = "";  // ← put your password here
```

---

## Step 7 — Run the Application

1. Right-click `src/main/Main.java`
2. Click **Run As → Java Application**
3. The Login window will appear!

---

## Project Structure

```
LibraryManagementSystem/
├── src/
│   ├── main/
│   │   └── Main.java                    ← Entry point
│   ├── database/
│   │   └── DatabaseConnection.java      ← JDBC connection
│   ├── model/
│   │   ├── User.java                    ← User data model
│   │   ├── Book.java                    ← Book data model
│   │   └── Transaction.java             ← Transaction data model
│   ├── controller/
│   │   ├── LoginController.java         ← Login screen logic
│   │   ├── RegisterController.java      ← Register screen logic
│   │   ├── DashboardController.java     ← Dashboard logic
│   │   ├── BookController.java          ← Book CRUD logic
│   │   └── TransactionController.java   ← Issue/Return logic
│   └── view/
│       ├── login.fxml                   ← Login UI
│       ├── register.fxml                ← Register UI
│       ├── dashboard.fxml               ← Dashboard UI
│       ├── books.fxml                   ← Book management UI
│       └── transactions.fxml            ← Transactions UI
├── library.sql                          ← Database schema + data
└── docs/
    └── SETUP_INSTRUCTIONS.md           ← This file
```

---

## Features

| Feature                | Description                                      |
|------------------------|--------------------------------------------------|
| 🔐 Login              | Email/password validation, DB authentication     |
| 📝 Register           | New user registration with role selection        |
| 📊 Dashboard          | Live stats: books, issued, returned, fines       |
| 📚 Book Management    | Add, Update, Delete, Search books                |
| 📤 Issue Book         | Assign book to user with due date                |
| 📥 Return Book        | Mark returned, auto-calculate fine               |
| 💰 Fine System        | Rs. 5.00/day for overdue returns                 |
| 🔍 Search             | Live search filter in book table                 |
| 🚪 Logout             | Clears session and returns to login              |

---

## Common Errors & Fixes

| Error | Fix |
|-------|-----|
| `JavaFX runtime components are missing` | Add VM arguments (Step 5) |
| `com.mysql.cj.jdbc.Driver not found` | Add MySQL connector JAR (Step 4) |
| `Connection refused: localhost:3306` | Make sure MySQL service is running |
| `Unknown database library_db` | Run library.sql first (Step 1) |
| `Access denied for user root` | Update PASSWORD in DatabaseConnection.java |
