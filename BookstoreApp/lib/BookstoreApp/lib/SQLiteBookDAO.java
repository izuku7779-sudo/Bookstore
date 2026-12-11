import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SQLiteBookDAO implements BookDAO {

    @Override
    public void add(Book b) throws SQLException {
        try (Connection c = Database.connect()) {
            String code = b.getCode();
            if (code == null || code.isEmpty()) code = nextCode(c, b.getCategory());
            String sql = "INSERT INTO books(code,category,format,title,author,description,price,stock,image) VALUES(?,?,?,?,?,?,?,?,?)";
            try (PreparedStatement p = c.prepareStatement(sql)) {
                p.setString(1, code);
                p.setString(2, b.getCategory());
                p.setString(3, b.getFormat());
                p.setString(4, b.getTitle());
                p.setString(5, b.getAuthor());
                p.setString(6, b.getDescription());
                p.setDouble(7, b.getPrice());
                p.setInt(8, b.getStock());
                p.setString(9, b.getImagePath());
                p.executeUpdate();
            }
        }
    }

    @Override
    public void update(Book b) throws SQLException {
        String sql = "UPDATE books SET category=?, format=?, title=?, author=?, description=?, price=?, stock=?, image=? WHERE id=?";
        try (Connection c = Database.connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, b.getCategory());
            p.setString(2, b.getFormat());
            p.setString(3, b.getTitle());
            p.setString(4, b.getAuthor());
            p.setString(5, b.getDescription());
            p.setDouble(6, b.getPrice());
            p.setInt(7, b.getStock());
            p.setString(8, b.getImagePath());
            p.setInt(9, b.getId());
            p.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection c = Database.connect(); PreparedStatement p = c.prepareStatement("DELETE FROM books WHERE id=?")) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }

    @Override
    public List<Book> search(String keyword, String category) throws SQLException {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE (title LIKE ? OR author LIKE ? OR code LIKE ?) "
                + "AND (? = 'All' OR category = ?) ORDER BY id";
        try (Connection c = Database.connect(); PreparedStatement p = c.prepareStatement(sql)) {
            String k = "%" + keyword + "%";
            p.setString(1, k);
            p.setString(2, k);
            p.setString(3, k);
            p.setString(4, category);
            p.setString(5, category);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) list.add(map(r));
            }
        }
        return list;
    }

    @Override
    public List<Book> findLowStock(int level) throws SQLException {
        List<Book> list = new ArrayList<>();
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement("SELECT * FROM books WHERE stock <= ? ORDER BY stock, title")) {
            p.setInt(1, level);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) list.add(map(r));
            }
        }
        return list;
    }

    private Book map(ResultSet r) throws SQLException {
        return Book.create(r.getString("format"), r.getInt("id"), r.getString("code"),
                r.getString("category"), r.getString("title"), r.getString("author"),
                r.getString("description"), r.getDouble("price"), r.getInt("stock"),
                r.getString("image"));
    }

    private String nextCode(Connection c, String category) throws SQLException {
        String prefix = "B";
        if ("Fiction".equals(category)) prefix = "F";
        else if ("Non-Fiction".equals(category)) prefix = "N";
        else if ("Academic".equals(category)) prefix = "A";
        int max = 0;
        try (PreparedStatement p = c.prepareStatement("SELECT code FROM books WHERE code LIKE ?")) {
            p.setString(1, prefix + "%");
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    try { max = Math.max(max, Integer.parseInt(r.getString(1).substring(prefix.length()))); }
                    catch (NumberFormatException ignored) { }
                }
            }
        }
        return String.format("%s%02d", prefix, max + 1);
    }
}
