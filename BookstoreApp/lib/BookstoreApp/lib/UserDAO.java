import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;

/** Handles accounts. Passwords are stored as SHA-256 hashes, never as plain text. */
public class UserDAO {

    public void create(String username, String password, String fullName, String role) throws SQLException {
        create(username, password, fullName, role, "", "");
    }

    public void create(String username, String password, String fullName, String role, String phone) throws SQLException {
        create(username, password, fullName, role, phone, "");
    }

    public void create(String username, String password, String fullName, String role, String phone, String email) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement(
                     "INSERT INTO users(username,password_hash,full_name,role,phone,email) VALUES(?,?,?,?,?,?)")) {
            p.setString(1, username);
            p.setString(2, hash(password));
            p.setString(3, fullName);
            p.setString(4, role);
            p.setString(5, phone);
            p.setString(6, email);
            p.executeUpdate();
        }
    }

    public boolean exists(String username) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement("SELECT 1 FROM users WHERE username=?")) {
            p.setString(1, username);
            try (ResultSet r = p.executeQuery()) { return r.next(); }
        }
    }

    /** @return the User (Admin, Cashier or Customer) if the login is correct, otherwise null. */
    public User login(String username, String password) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement(
                     "SELECT full_name, role, COALESCE(phone,''), COALESCE(email,'') "
                             + "FROM users WHERE username=? AND password_hash=?")) {
            p.setString(1, username);
            p.setString(2, hash(password));
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? User.create(r.getString(2), username, r.getString(1), r.getString(3), r.getString(4)) : null;
            }
        }
    }

    public User find(String username) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement(
                     "SELECT role, full_name, COALESCE(phone,''), COALESCE(email,'') FROM users WHERE username=?")) {
            p.setString(1, username);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? User.create(r.getString(1), username, r.getString(2), r.getString(3), r.getString(4)) : null;
            }
        }
    }

    public java.util.List<User> findStaff() throws SQLException {
        java.util.List<User> staff = new java.util.ArrayList<>();
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement(
                     "SELECT username, role, full_name, COALESCE(phone,''), COALESCE(email,'') "
                             + "FROM users WHERE lower(role) != 'customer' ORDER BY username");
             ResultSet r = p.executeQuery()) {
            while (r.next()) {
                staff.add(User.create(r.getString(2), r.getString(1), r.getString(3), r.getString(4), r.getString(5)));
            }
        }
        return staff;
    }

    public void updateProfile(String username, String fullName, String phone, String email) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement(
                     "UPDATE users SET full_name=?, phone=?, email=? WHERE username=?")) {
            p.setString(1, fullName);
            p.setString(2, phone);
            p.setString(3, email);
            p.setString(4, username);
            p.executeUpdate();
        }
    }

    public boolean checkPassword(String username, String password) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement(
                     "SELECT 1 FROM users WHERE username=? AND password_hash=?")) {
            p.setString(1, username);
            p.setString(2, hash(password));
            try (ResultSet r = p.executeQuery()) { return r.next(); }
        }
    }

    public void setPassword(String username, String password) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement("UPDATE users SET password_hash=? WHERE username=?")) {
            p.setString(1, hash(password));
            p.setString(2, username);
            p.executeUpdate();
        }
    }

    public void delete(String username) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement("DELETE FROM users WHERE username=?")) {
            p.setString(1, username);
            p.executeUpdate();
        }
    }

    private static String hash(String text) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
