# Apex Banking Management System

A modern, secure, and full-featured Banking Management System written in pure Java. It is designed to work in two modes: a high-fidelity Desktop GUI (Swing) and a complete Command Line Interface (CLI).

## Features

- **Double-layered UI**: Clean, custom-designed dark-themed Desktop GUI with flat animated components, and a robust fallback Console interface.
- **Account Management**: Support for creating Savings accounts (min. opening balance $100, min. maintained balance $100) and Current accounts (min. opening balance $500, min. maintained balance $0).
- **Core Transactions**: Credit (deposit), debit (withdraw), and real-time bank transfers with input validations.
- **Security-First**: Customer PINs are hashed using SHA-256 before storage. Withdrawals and transfers require PIN confirmation.
- **Persistent Storage**: Automated local database persistence using object stream serialization.
- **Admin Control Panel**: Administrative login (`admin` / `admin123`) to view all customer accounts, run query searches, and block or unblock accounts.

---

## Getting Started

### Prerequisites
Make sure you have JDK 25+ installed and on your system path.

### How to Run

Use the PowerShell script to compile and run the application.

#### Launch in GUI Mode (Default)
```powershell
.\run.ps1
```

#### Launch in Console CLI Mode
```powershell
.\run.ps1 -Console
```

---

## Technical Details

- **Language**: Java 25
- **UI Toolkit**: Java Swing (AWT / javax.swing)
- **Data Persistence**: Java Object Serialization (`data/bank_data.ser`)
- **Cryptography**: SHA-256 (via `java.security.MessageDigest`)
