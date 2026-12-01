import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;

public class DatabaseHelper {
    private static final String DB_URL = "jdbc:sqlite:budget.db";

    public static Connection connect() {
        Connection conn = null;
        try {
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection(DB_URL);
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Connection error: " + e.getMessage());
        }
        return conn;
    }

    public static void initializeDatabase() {
        String sql = "CREATE TABLE IF NOT EXISTS transactions ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "type TEXT NOT NULL, "
                + "category TEXT NOT NULL, "
                + "amount REAL NOT NULL, "
                + "date TEXT NOT NULL);";

        try {
            Connection conn = connect();
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(sql);
                }
                conn.close();
            }
        } catch (SQLException e) {
            System.err.println("Database init error: " + e.getMessage());
        }
    }

    public static boolean insertTransaction(Transaction transaction) {
        String sql = "INSERT INTO transactions (type, category, amount, date) VALUES (?, ?, ?, ?)";
        try {
            Connection conn = connect();
            if (conn == null) return false;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, transaction.getType());
                pstmt.setString(2, transaction.getCategory());
                pstmt.setDouble(3, transaction.getAmount());
                pstmt.setString(4, transaction.getDate());
                pstmt.executeUpdate();
                return true;
            } finally {
                conn.close();
            }
        } catch (SQLException e) {
            System.err.println("Insert error: " + e.getMessage());
            return false;
        }
    }

    public static boolean deleteTransaction(int id) {
        String sql = "DELETE FROM transactions WHERE id = ?";
        try {
            Connection conn = connect();
            if (conn == null) return false;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                return pstmt.executeUpdate() > 0;
            } finally {
                conn.close();
            }
        } catch (SQLException e) {
            System.err.println("Delete error: " + e.getMessage());
            return false;
        }
    }

    public static ArrayList<Transaction> getAllTransactions() {
        ArrayList<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions ORDER BY id DESC";

        try {
            Connection conn = connect();
            if (conn == null) return list;

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    list.add(new Transaction(
                        rs.getInt("id"),
                        rs.getString("type"),
                        rs.getString("category"),
                        rs.getDouble("amount"),
                        rs.getString("date")
                    ));
                }
            } finally {
                conn.close();
            }
        } catch (SQLException e) {
            System.err.println("Query error: " + e.getMessage());
        }

        return list;
    }

    public static HashMap<String, Double> getCategoryExpenseTotals(ArrayList<Transaction> transactions) {
        HashMap<String, Double> totals = new HashMap<>();
        for (Transaction t : transactions) {
            if ("Expense".equalsIgnoreCase(t.getType())) {
                String cat = t.getCategory();
                totals.put(cat, totals.getOrDefault(cat, 0.0) + t.getAmount());
            }
        }
        return totals;
    }
}
