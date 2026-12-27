# SmartBank -- Banking Management System (Java Swing Desktop Application)

**SmartBank** is a comprehensive, standalone desktop banking management application developed in **Java Swing** for university CSE students and academic evaluations. It simulates modern real-world banking operations including account creation, deposits, withdrawals, fund transfers, transaction auditing, account closures, and profile management across two distinct roles: **Administrator** and **Customer**.

Data is persistently stored in local **JSON files** using **Google Gson**, running without any external database (no MySQL, SQLite, or Firebase) or internet connection.

---

## 1. Project Overview & Highlights

- **Language:** Java (JDK 17+)
- **GUI Framework:** Java Swing (`JFrame`, `JPanel`, `JTable`, `CardLayout`, custom styled components)
- **Data Persistence:** Local JSON Files (`data/users.json`, `data/accounts.json`, `data/transactions.json`)
- **Security:** Password hashing using Java Cryptography Architecture **PBKDF2 with HmacSHA256** and random 16-byte salts (no plain-text passwords stored)
- **Architecture:** Object-Oriented Programming (OOP) with 3-tier layering (Model - Service - GUI)
- **Platform:** Cross-platform (Windows, macOS, Linux)

---

## 2. User Roles & Capabilities

### A. Administrator Role
1. **Admin Authentication:** Secure login using salted PBKDF2 hash verification.
2. **Dashboard Overview:** Real-time summary cards displaying Total Bank Balance, Total Customers, Total Accounts, and Total Audited Transactions, plus recent bank-wide activity.
3. **Account Management:**
   - Create new customer accounts with initial deposits.
   - Automatically generate unique 10-digit account numbers.
   - View all bank accounts in a searchable `JTable`.
   - Update customer contact details.
   - Close bank accounts with confirmation dialogs.
4. **Pending Approvals:** Verify (approve/reject) customers who registered themselves.
5. **Customer Directory:** View and search all registered customers.
6. **All Bank Transactions:** Audit trail and filterable ledger of all deposits, withdrawals, and transfers across all accounts.
7. **Logout:** Safe session termination returning to the login window.

### B. Customer Role
1. **Customer Authentication:** Login with username and password.
2. **Dashboard Overview:** Displays live Available Balance, Account Number, Account Type, Status, quick action buttons, and last 5 transactions.
3. **Deposit Money:** Add funds directly or via bKash, Nagad or Card, with immediate balance update and transaction logging.
4. **Withdraw Money:** Withdraw cash with insufficient balance validation and real-world negative balance prevention.
5. **Transfer Funds:** Transfer to another SmartBank account, bKash, Nagad or a card, with recipient verification, atomic balance updates (double-entry), and duplicate-account prevention.
6. **Transaction Statement:** Complete chronological statement of all transactions with type-based filtering.
7. **Profile & Security:** View personal details, update address/phone/email, and change password securely.
8. **Logout:** Clear session state and return to login.

---

## 3. Real-World Banking Rules Enforced

1. **Balance Floor:** Account balance can never become negative.
2. **Positive Transaction Amounts:** Deposits, withdrawals, and transfers must strictly exceed TK 0.00.
3. **Self-Transfer Prohibition:** Customers cannot transfer funds to their own account.
4. **Account Validation:** Transfers and deposits to non-existent or invalid accounts are rejected.
5. **Closed Account Protection:** Closed accounts cannot deposit, withdraw, or receive transfers.
6. **Complete Audit Trail:** Every transaction (successful or failed attempt) is recorded with an immutable timestamp and ID.
7. **Atomic Transfers:** Sender deduction and receiver credit occur atomically; if either fails, operations are rolled back safely.
8. **No Plain-Text Passwords:** Passwords are never saved in plain text.

---

## 4. Object-Oriented Programming (OOP) Concepts Demonstrated

| OOP Concept | Implementation in SmartBank |
| :--- | :--- |
| **Class and Object** | `User`, `Admin`, `Customer`, `Account`, `Transaction` |
| **Encapsulation** | Private variables accessed strictly through validated public getters, setters, and business methods (`deposit()`, `withdraw()`). |
| **Inheritance** | `Admin` and `Customer` extend abstract class `User`. |
| **Polymorphism** | `User.getRoleDisplayName()` is abstract and polymorphically overridden in `Admin` and `Customer`. |
| **Abstraction** | Abstract base class `User` defines common attributes while delegating role semantics to subclasses. |
| **Constructor Overloading** | Overloaded constructors in `User`, `Admin`, `Customer`, and `Account` supporting default initialization and full state restoration from JSON. |
| **Method Overriding** | Subclasses override `getRoleDisplayName()` and `toString()`. |
| **`super` keyword** | `Admin` and `Customer` invoke `super(...)` to initialize inherited user credentials and profile details. |
| **`this` keyword** | Explicitly used across all model constructors and setter methods to disambiguate field assignment. |
| **Static Members** | Constant statuses (`STATUS_ACTIVE`, `STATUS_CLOSED`, `TYPE_DEPOSIT`), formatting utilities in `DateUtil`, and thread-safe sequences in `IDGenerator`. |
| **ArrayList & Collections** | Dynamic collections used in `JsonStorage`, `AccountService`, `BankService`, and `TransactionService`. |
| **Exception Handling** | Robust `try-catch` blocks catching `IllegalArgumentException`, `IllegalStateException`, and `IOException`. |
| **File Handling** | Safe reading and atomic writing to local JSON storage files with UTF-8 encoding. |

---

## 5. Complete Project File Structure

```text
SmartBank/
│
├── src/
│   │
│   ├── model/
│   │   ├── User.java                 # Abstract base user class
│   │   ├── Admin.java                # Admin model extending User
│   │   ├── Customer.java             # Customer model extending User
│   │   ├── Account.java              # Bank account entity with deposit/withdraw logic
│   │   └── Transaction.java          # Audit transaction entity
│   │
│   ├── service/
│   │   ├── AuthService.java          # User login, registration, password hashing
│   │   ├── BankService.java          # Core banking rules (deposit, withdraw, transfer)
│   │   ├── AccountService.java       # Account lifecycle & customer search/update
│   │   └── TransactionService.java   # Transaction persistence & statement retrieval
│   │
│   ├── storage/
│   │   └── JsonStorage.java          # JSON loading, saving, and polymorphic adapters
│   │
│   ├── gui/
│   │   ├── LoginFrame.java           # Login window with role auto-detection
│   │   ├── AdminDashboard.java       # Administrator control center with CardLayout
│   │   ├── CustomerDashboard.java    # Customer banking portal with CardLayout
│   │   │
│   │   ├── admin/
│   │   │   ├── AccountManagementPanel.java   # Account table, creation & closing
│   │   │   ├── CustomerManagementPanel.java  # Customer directory & profile editor
│   │   │   └── AllTransactionsPanel.java     # Bank-wide transaction ledger
│   │   │
│   │   ├── customer/
│   │   │   ├── DashboardPanel.java           # Customer overview & balance cards
│   │   │   ├── DepositPanel.java             # Deposit form with quick add chips
│   │   │   ├── WithdrawPanel.java            # Withdrawal form with balance checks
│   │   │   ├── TransferPanel.java            # Fund transfer with receiver lookup
│   │   │   ├── TransactionHistoryPanel.java  # Account statement with filters
│   │   │   └── ProfilePanel.java             # Personal info & PBKDF2 password change
│   │   │
│   │   └── components/
│   │       ├── Sidebar.java                  # Modern navy sidebar navigation
│   │       ├── HeaderPanel.java              # Header banner with user role badge
│   │       └── SummaryCard.java              # Metric card component
│   │
│   ├── util/
│   │   ├── IDGenerator.java          # Generates unique account & transaction IDs
│   │   ├── PasswordUtil.java         # PBKDF2 salted password hashing & verification
│   │   ├── InputValidator.java       # Validation for email, phone, and amounts
│   │   └── DateUtil.java             # Date and time formatting helpers
│   │
│   └── Main.java                     # Application bootstrap & entry point
│
├── data/
│   ├── users.json                    # Persisted administrators and customers
│   ├── accounts.json                 # Persisted bank accounts
│   └── transactions.json             # Persisted transaction ledger
│
├── lib/
│   └── gson.jar                      # Google Gson library (v2.10.1)
│
├── README.md                         # Project documentation and viva guide
└── .gitignore                        # Git ignore rules
```

---

## 6. Logging In & Opening Accounts

- **Administrator:** a default `admin` account is created on first run. Change its password after the first login.
- **New customers:** click **Create New Account** on the login screen and fill the form. The account is created as `PENDING` and the customer cannot sign in yet.
- **Verification:** an administrator opens **Pending Approvals**, reviews the request and clicks **Approve** (account becomes `ACTIVE`) or **Reject**. Every decision is written to the Audit Log.
- **Staff/Admin** can still create already-active accounts from **Account Management**.

### Payment methods (simulated)
- **Deposit:** Cash/Direct, bKash, Nagad or Card.
- **Transfer:** another SmartBank account, a bKash/Nagad number, or a card.
- No real payment gateway is contacted. Card numbers, CVV and wallet PINs are validated and never stored; only a masked reference appears in the transaction history.

---

### Projects Screenshot

<p align="center">
  <img src="images/login.png" width="700">
</p>

<p align="center">
  <img src="images/create_account.png" width="700">
</p>

<p align="center">
  <img src="images/admin_dashboard.png" width="700">
</p>

<p align="center">
  <img src="images/customer_dashboard.png" width="700">
</p>

## 7. Step-by-Step Instructions to Run the Project

### Prerequisites
- **Java JDK 17 or higher** installed on your machine (`javac -version`).
- Terminal (PowerShell, Command Prompt, or bash).

### Step 1: Open Terminal in Project Directory
Ensure you are in the root directory `SmartBank`:
```powershell
cd c:\Users\LENOVO\Desktop\SmartBank
```

### Step 2: Compile the Entire Project
Compile all Java source files with the Gson library into the `bin` directory:

**Windows (PowerShell or CMD):**
```powershell
javac -cp "lib/gson.jar" -d bin src/model/*.java src/util/*.java src/storage/*.java src/service/*.java src/gui/components/*.java src/gui/admin/*.java src/gui/customer/*.java src/gui/*.java src/Main.java
```

**macOS / Linux:**
```bash
javac -cp "lib/gson.jar" -d bin src/model/*.java src/util/*.java src/storage/*.java src/service/*.java src/gui/components/*.java src/gui/admin/*.java src/gui/customer/*.java src/gui/*.java src/Main.java
```

### Step 3: Run the Application
Execute `Main`:

**Windows:**
```powershell
java -cp "lib/gson.jar;bin" Main
```

**macOS / Linux:**
```bash
java -cp "lib/gson.jar:bin" Main
```

### Step 4: Using VS Code (Optional IDE Workflow)
1. Open the `SmartBank` folder in **VS Code** (`File -> Open Folder`).
2. Make sure the **Extension Pack for Java** is installed.
3. In the Left Explorer sidebar, scroll down to **JAVA PROJECTS** -> **Referenced Libraries** -> Click `+` and select `lib/gson.jar`.
4. Open `src/Main.java` and click **Run** above the `main` method (or press `F5`).
