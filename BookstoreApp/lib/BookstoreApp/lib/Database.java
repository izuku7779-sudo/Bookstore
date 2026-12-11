import java.sql.*;

public final class Database {
    private static final String URL = "jdbc:sqlite:bookstore_pos.db";
    private Database() { }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void init() throws SQLException {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS books ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, code TEXT UNIQUE NOT NULL,"
                    + "category TEXT NOT NULL, format TEXT NOT NULL, title TEXT NOT NULL,"
                    + "author TEXT, description TEXT, price REAL NOT NULL, stock INTEGER NOT NULL, image TEXT)");
            s.execute("CREATE TABLE IF NOT EXISTS users ("
                    + "username TEXT PRIMARY KEY, password_hash TEXT NOT NULL, full_name TEXT NOT NULL,"
                    + "role TEXT NOT NULL DEFAULT 'cashier')");
            s.execute("CREATE TABLE IF NOT EXISTS sales ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, sale_date TEXT NOT NULL, cashier TEXT NOT NULL,"
                    + "subtotal REAL, discount_name TEXT, discount_amt REAL,"
                    + "total REAL NOT NULL, cash REAL NOT NULL, change_amt REAL NOT NULL)");
            
                    addColumnIfMissing(s, "users", "role", "TEXT NOT NULL DEFAULT 'cashier'");
            addColumnIfMissing(s, "sales", "subtotal", "REAL");
            addColumnIfMissing(s, "sales", "discount_name", "TEXT");
            addColumnIfMissing(s, "sales", "discount_amt", "REAL");
            addColumnIfMissing(s, "users", "phone", "TEXT");
            addColumnIfMissing(s, "users", "email", "TEXT");
            s.executeUpdate("UPDATE users SET role='admin' WHERE username='admin'");
            s.execute("CREATE TABLE IF NOT EXISTS reservations ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, customer_username TEXT NOT NULL, customer_name TEXT NOT NULL,"
                    + "phone TEXT, pickup_date TEXT NOT NULL, created_at TEXT NOT NULL, status TEXT NOT NULL,"
                    + "total REAL NOT NULL, sale_id INTEGER DEFAULT 0)");
            s.execute("CREATE TABLE IF NOT EXISTS reservation_items ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, reservation_id INTEGER NOT NULL, book_id INTEGER,"
                    + "title TEXT NOT NULL, qty INTEGER NOT NULL, unit_price REAL NOT NULL)");
            s.execute("CREATE TABLE IF NOT EXISTS sale_items ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, sale_id INTEGER NOT NULL, book_id INTEGER,"
                    + "title TEXT NOT NULL, qty INTEGER NOT NULL, unit_price REAL NOT NULL)");
        }
        if (isEmpty("users")) {
            UserDAO users = new UserDAO();
            users.create("cashier", "cashier123", "Ana Reyes", User.CASHIER);
            users.create("admin", "admin123", "Store Admin", User.ADMIN);
        }
        UserDAO accounts = new UserDAO();
        if (!accounts.exists("customer")) accounts.create("customer", "customer123", "Juan Dela Cruz", User.CUSTOMER, "09171234567");
        if (isEmpty("books")) seedBooks();
    }

    private static void addColumnIfMissing(Statement s, String table, String column, String ddl) throws SQLException {
        try (ResultSet r = s.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (r.next()) if (column.equalsIgnoreCase(r.getString("name"))) return;
        }
        s.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + ddl);
    }

    private static boolean isEmpty(String table) throws SQLException {
        try (Connection c = connect(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return r.next() && r.getInt(1) == 0;
        }
    }

    private static void seedBooks() throws SQLException {
        BookDAO dao = new SQLiteBookDAO();
        Object[][] data = {
            {"Printed", "Fiction", "Noli Me Tangere", "Jose Rizal", "Classic Filipino novel about society under Spanish rule", 250.0},
            {"Printed", "Fiction", "El Filibusterismo", "Jose Rizal", "Sequel to Noli Me Tangere", 250.0},
            {"Printed", "Fiction", "The Alchemist", "Paulo Coelho", "A shepherd's journey to find his destiny", 320.0},
            {"E-Book", "Fiction", "Ibong Adarna", "Traditional", "Filipino epic tale of a magical bird", 150.0},
            {"Printed", "Non-Fiction", "Atomic Habits", "James Clear", "Small changes that build remarkable results", 550.0},
            {"Printed", "Non-Fiction", "Rich Dad Poor Dad", "Robert Kiyosaki", "Lessons about money and investing", 420.0},
            {"E-Book", "Non-Fiction", "Sapiens", "Yuval Noah Harari", "A brief history of humankind", 600.0},
            {"Printed", "Academic", "Java: How to Program", "Paul Deitel", "Object-oriented programming with Java", 1800.0},
            {"Printed", "Academic", "Database System Concepts", "Silberschatz", "Fundamentals of database systems", 1900.0},
            {"E-Book", "Academic", "Clean Code", "Robert C. Martin", "A handbook of agile software craftsmanship", 1500.0},
        };
        for (Object[] d : data) {
            dao.add(Book.create((String) d[0], 0, "", (String) d[1], (String) d[2], (String) d[3],
                    (String) d[4], (Double) d[5], 100, ""));
        }
    }
}
