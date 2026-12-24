# ATM Simulator

A Java 21 learning project with two interfaces, a Swing desktop app and a terminal menu. Both use the same JDBC code to read and update simulated accounts in MySQL.

I started with a single-file console program. As I added accounts and transfers, I moved the database operations into a shared class so I could reuse them when building the desktop interface.

**AI assistance** — I developed the Java Swing frontend with help from AI, including the screen layouts, dialogs and event handlers. I tested the application locally using demo accounts.

![Transaction history showing deposits, withdrawals and transfers for a sample account](docs/transaction-history.png)

*Swing transaction history with fictional sample data.*

## Features

- Register an account, sign in with a four-digit PIN and change the PIN.
- Check balances, deposit funds and withdraw up to the available balance.
- Verify a recipient before sending a transfer.
- Filter transaction history by type and sort by date or amount in the desktop app.

## How a transfer works

[AccountDAO](src/atm/dao/AccountDAO.java) rejects self-transfers and invalid amounts. The debit query checks the available balance as part of the update. The debit, credit and two history entries share one database transaction. If the recipient does not exist, the debit is rolled back.

Java uses `BigDecimal` for amounts and MySQL stores them as `DECIMAL(12,2)`. The desktop app uses `SwingWorker` to keep database calls off the UI thread.

## Run locally

Use fictional accounts, demo PINs and simulated funds. This project connects directly to a local database and is intended for learning.

### 1. Install the prerequisites

- JDK 21 with `java` and `javac` on your PATH
- MySQL Community Server running on localhost, port 3306
- [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/). Extract the driver JAR and put it in a folder named `lib` at the repository root.

### 2. Set up a development database

Run [schema.sql](schema.sql) as an administrator in MySQL Workbench. It creates the `atm_project` database and its two tables without adding customer records.

In Workbench, create the local user `atm_user` with host `localhost` and a password you choose. Run these grants as the administrator.

```sql
GRANT SELECT, INSERT, UPDATE ON atm_project.accounts TO 'atm_user'@'localhost';
GRANT SELECT, INSERT ON atm_project.transactions TO 'atm_user'@'localhost';
```

### 3. Compile and launch

Run these commands from the repository root in PowerShell 7.

```powershell
New-Item -ItemType Directory -Force bin | Out-Null
$files = Get-ChildItem src -Recurse -Filter *.java
javac -encoding UTF-8 -cp "lib/*" -d bin $files.FullName
$env:ATM_DB_PASSWORD = Read-Host "MySQL password for atm_user" -MaskInput
java -cp "bin;lib/*" atm.App
```

For the console version, run `java -cp "bin;lib/*" atm.console.Main` in an interactive terminal. It prompts for the MySQL password. The account PIN is separate.

## Try a transfer

1. Create two demo accounts with opening balances of 1,000 and 500. Save their generated account numbers.
2. Sign in to the first account and send 250 to the second.
3. Check that both balances are now 750. The sender should see an outgoing transfer and the recipient an incoming transfer.
4. Try withdrawing 800. The balance and history should stay unchanged.

## Code guide

| Package | Responsibility |
| --- | --- |
| [atm.ui](src/atm/ui) | Swing screens, dialogs and styling |
| [atm.console](src/atm/console) | Terminal menus and prompts |
| [atm.dao](src/atm/dao) | Prepared statements and database transactions |
| [atm.database](src/atm/database) | JDBC connection settings |
| [atm.model](src/atm/model) | Transaction records |
| [atm.util](src/atm/util) | Salted PBKDF2 PIN hashing and verification |

## Limitations and next steps

The login attempt counter resets with each new login session. Persistent lockouts and automated tests for transfer rollbacks are future improvements.
