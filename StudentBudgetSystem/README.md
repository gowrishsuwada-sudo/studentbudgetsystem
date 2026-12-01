# Student Budget Management System (CSE 213)

A lightweight desktop application built for tracking monthly student allowances, hostel needs, canteen food, gaming subscriptions, and transport expenses.

---

## 📁 Project Structure

```text
StudentBudgetSystem/
│
├── Transaction.java      # Model class (encapsulation, getters/setters)
├── DatabaseHelper.java   # SQLite helper (JDBC connection, raw SQL queries, collections)
├── MainUI.java           # JavaFX user interface (dashboard, input form, TableView)
├── Main.java             # Entry point / launcher
└── lib/                  # Holds external JAR dependencies (sqlite-jdbc)
```

---

## 🛠️ Technology Stack

* **Language:** Core Java (JDK 17+)
* **GUI:** JavaFX (Stage, Scene, VBox, HBox, ComboBox, TableView)
* **Database:** SQLite via JDBC (`budget.db`)
* **Collections:** `ArrayList<Transaction>` (in-memory list) and `HashMap<String, Double>` (category expense totals)

---

## 🚀 How to Run the Project

### Option 1: In IntelliJ IDEA (Recommended for Students)

1. Open **IntelliJ IDEA** and select **Open** -> choose `StudentBudgetSystem`.
2. Ensure Project SDK is set to **JDK 17+** (`File` -> `Project Structure` -> `Project`).
3. Add the SQLite JDBC jar:
   * Go to `File` -> `Project Structure` -> `Libraries`.
   * Click `+` -> `Java` -> select the jar inside the `lib/` folder (or download `sqlite-jdbc`).
4. If your JDK does not include JavaFX (standard in modern JDKs):
   * Download the JavaFX SDK from [gluonhq.com/products/javafx](https://gluonhq.com/products/javafx/).
   * Add JavaFX `lib` folder as a library in Project Structure.
   * Add VM Options to Run Configuration:
     ```text
     --module-path "C:\path\to\javafx-sdk\lib" --add-modules javafx.controls,javafx.fxml
     ```
5. Right-click `Main.java` and select **Run 'Main.main()'**.

---

### Option 2: In VS Code

1. Open the `StudentBudgetSystem` folder in VS Code.
2. Install the **Extension Pack for Java**.
3. Under the **JAVA PROJECTS** panel in the sidebar, expand **Referenced Libraries** and click `+` to add the SQLite jar in `lib/`.
4. Run `Main.java`.

---

### Option 3: Command Prompt / Terminal

Compile:
```bash
javac --module-path "%PATH_TO_FX%" --add-modules javafx.controls -cp ".;lib/*" *.java
```

Run:
```bash
java --module-path "%PATH_TO_FX%" --add-modules javafx.controls -cp ".;lib/*" Main
```
