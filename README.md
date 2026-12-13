# Aurelia — Personal Expense Tracker

### The Art of Saving
*Spend mindfully. Save beautifully.*

Aurelia is a JavaFX-based personal finance management application developed as a final project for CSCI 2002 — Object-Oriented Programming at Asian University for Women.

## Project Information

- **University:** Asian University for Women
- **Department:** Computer Science
- **Course:** CSCI 2002 — Object-Oriented Programming
- **Course Instructor:** Nanziba Basnin
- **Group:** 06

## Developed By

- Tasspia Tabassum
- Nahida Tabassum Siddiqui

## Key Features

- Income and expense management
- Add, delete and search transactions
- Automatic balance calculation
- Category-wise expense visualization
- Monthly budget management
- Savings goals and progress tracking
- Input validation and exception handling
- Persistent data storage using serialization
- Interactive dashboard
- Dynamic theme switching
- Smooth animations and subtle audio feedback

## Appearance

Aurelia offers two customizable themes:

- **Champagne Noir:** An elegant black-and-gold interface.
- **Cotton Candy:** A soft pastel interface with pink, blue and lavender accents.

## OOP Concepts Implemented

- Encapsulation
- Inheritance
- Polymorphism
- Abstraction
- Abstract classes and methods
- Method overriding
- Constructors
- Interfaces (Serializable)
- Exception handling
- Java Generics
- ArrayList
- HashMap
- File handling
- Serialization and deserialization

## System Architecture

| Class | Responsibility |
|---|---|
| Transaction | Abstract superclass for transactions |
| Income | Represents income transactions |
| Expense | Represents expense transactions |
| Budget | Manages monthly spending limits |
| SavingsGoal | Manages savings targets and progress |
| ExpenseTracker | Handles core application logic |
| FileHandler | Handles persistent data storage |
| AureliaFX | Manages the graphical user interface |
| Main | Application entry point |

## Technologies Used

- Java
- JDK 26
- JavaFX 27
- JavaFX Controls
- JavaFX Media
- CSS
- Eclipse IDE
- GitHub

## How to Run

1. Clone or download this repository.
2. Import the source files into a Java project in Eclipse.
3. Install a compatible JDK and JavaFX SDK.
4. Add the JavaFX JAR files to the project build path.
5. Configure the following VM arguments:

```text
--module-path "/path/to/javafx-sdk/lib"
--add-modules javafx.controls,javafx.media
--enable-native-access=javafx.graphics,javafx.media
```

6. Replace the module path with your actual JavaFX SDK location.
7. Run Main.java.

## Data Persistence

Aurelia uses Java object serialization to store financial records locally. Transactions, budgets and savings goals can be restored when the application is reopened.

## Future Improvements

- Recurring transactions
- Monthly financial reports
- CSV and PDF export
- Database integration
- Additional financial analytics

## Acknowledgement

We sincerely thank our instructors and the Department of Computer Science at Asian University for Women for their guidance and support.

---

**Aurelia — The Art of Saving**

Developed for the CSCI 2002 OOP Final Project, Fall 2026.
