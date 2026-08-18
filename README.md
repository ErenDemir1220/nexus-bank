# Nexus Bank — Java Banking Domain Simulation Prototype

An in-memory Java domain simulation prototype modeling fundamental banking operations, customer account management, transactions, and credit scoring rules.

---

## 📌 Project Overview & Scope

Nexus Bank is an **educational and portfolio demonstration prototype** built with pure Java and JUnit 5. It provides a domain model for simulating retail banking accounts, transfers, loans, and student scholarships in memory.

> [!IMPORTANT]
> **Domain Simulation Notice**:
> - **In-Memory Operation**: State is maintained in memory during runtime and is reset on process termination. No external database persistence is used.
> - **Educational Demonstration**: This project is not production banking software and does not include cryptographic authentication, password hashing, concurrency locking, or PCI compliance.
> - **Integer Monetary Units**: Monetary balances and transaction amounts use integer units (`int`) to avoid floating-point inaccuracies for demo calculations; fractional currency (kuruş/cents) is intentionally outside the scope.
> - **Turkish IBAN Format Validation**: IBAN verification implements structural format validation (`TR\d{24}`) with whitespace normalization, not mathematical checksum verification (MOD-97).
> - **Transaction Limits**: Enforces a per-transaction maximum withdrawal limit (5,000 TL), not an accumulated 24-hour calendar day tracker.

---

## 🚀 Key Features & Domain Model

- **Account Management (`Musteri`)**:
  - Deposit (`paraYatir`): Positive deposit validation with balance and statement updates.
  - Withdrawal (`paraCek`): Balance check, positive amount check, and per-transaction maximum limit (5,000 TL).
  - Transfer (`paraYolla`): Inter-account fund transfers with sender balance check, recipient credit, total value conservation, self-transfer rejection, and format validation.
  - Credit Scoring & Loans (`krediSkoruHesaplama`, `krediCek`): Scoring rules based on credit history, income ratio, debt ratio, and employment status.
  - Debt Payment (`borcOde`): Balance and debt decrement with transaction logging.
  - Statement History (`hesapHareketleri`): Detailed transaction movement auditing.

- **Student Customer Specialization (`Ogrenci`)**:
  - Inherits from `Musteri` with student-specific attributes (school name, student ID, GPA).
  - Scholarship Application (`bursBasvurusu`): One-time merit scholarship (1,000 TL) for qualifying GPAs (3.50 – 4.00).
  - Discounted Student Loans: Applies a 20% interest discount for qualified students.

- **Automated Domain Test Suite**:
  - Comprehensive JUnit 5 test suite verifying boundary conditions, error handling, invariants, and calculations.

---

## 🛠️ Tech Stack & Requirements

- **Language**: Java 21 (JDK 21 LTS)
- **Build System**: Maven 3.8+ / Maven Wrapper included (`mvnw`, `mvnw.cmd`)
- **Testing**: JUnit 5 (Jupiter 5.10.0)

---

## 📦 Build & Test Instructions

Build and test using the included Maven Wrapper:

```powershell
# Run the automated test suite
.\mvnw.cmd clean test

# Build the executable package
.\mvnw.cmd clean package
```

To run the sample demo application:

```powershell
java -cp target/nexus-bank-1.0.0.jar BankaProgrami.NexusBank
```

---

## 🧪 Test Coverage Summary

The test suite covers:
1. **Deposit Operations**: Positive deposit increases, zero/negative rejection.
2. **Withdrawal Operations**: Valid withdrawal, insufficient funds rejection, zero/negative rejection, 5,000 TL transaction limit rejection.
3. **Transfer Operations**: Inter-account transfers, balance conservation, zero/negative rejection, self-transfer prevention, invalid IBAN rejection.
4. **Turkish IBAN Format Validation**: Valid standard formats, compact formats, foreign prefix rejection, invalid length rejection, non-digit character rejection.
5. **Debt & Loan Operations**: Debt reduction, loan qualification, credit score evaluation.
6. **Student Scholarship & Loan Rules**: GPA qualification, one-time scholarship enforcement, discounted interest rate verification.

---

## 📄 License

This project is licensed under the [MIT License](LICENSE).
