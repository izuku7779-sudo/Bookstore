import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ReservationDAO {
    private static final String DATE_TIME = "yyyy-MM-dd HH:mm:ss";

     public Reservation create(User customer, String phone, LocalDate pickup, Cart cart) throws SQLException {
        Date now = new Date();
        double total = cart.getSubtotal();
        try (Connection c = Database.connect()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement p = c.prepareStatement("INSERT INTO reservations(customer_username,customer_name,"
                        + "phone,pickup_date,created_at,status,total,sale_id) VALUES(?,?,?,?,?,?,?,0)")) {
                    p.setString(1, customer.getUsername());
                    p.setString(2, customer.getFullName());
                    p.setString(3, phone);
                    p.setString(4, pickup.toString());
                    p.setString(5, new SimpleDateFormat(DATE_TIME).format(now));
                    p.setString(6, ReservationStatus.RESERVED.name());
                    p.setDouble(7, total);
                    p.executeUpdate();
                }
                int id = lastId(c);
                List<SaleLine> lines = new ArrayList<>();
                for (CartItem ci : cart.getItems()) {
                    try (PreparedStatement p = c.prepareStatement(
                            "UPDATE books SET stock = stock - ? WHERE id = ? AND stock >= ?")) {
                        p.setInt(1, ci.getQuantity());
                        p.setInt(2, ci.getBook().getId());
                        p.setInt(3, ci.getQuantity());
                        if (p.executeUpdate() == 0) {
                            throw new SQLException("Sorry, not enough stock for \"" + ci.getBook().getTitle() + "\".");
                        }
                    }
                    try (PreparedStatement p = c.prepareStatement("INSERT INTO reservation_items(reservation_id,book_id,"
                            + "title,qty,unit_price) VALUES(?,?,?,?,?)")) {
                        p.setInt(1, id);
                        p.setInt(2, ci.getBook().getId());
                        p.setString(3, ci.getBook().getTitle());
                        p.setInt(4, ci.getQuantity());
                        p.setDouble(5, ci.getUnitPrice());
                        p.executeUpdate();
                    }
                    lines.add(new SaleLine(ci.getBook().getTitle(), ci.getQuantity(), ci.getUnitPrice()));
                }
                c.commit();
                return new Reservation(id, customer.getUsername(), customer.getFullName(), phone, pickup, now,
                        ReservationStatus.RESERVED, total, lines);
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Reservation> findAll() throws SQLException { return query("", null); }

    public List<Reservation> findByCustomer(String username) throws SQLException {
        return query("WHERE customer_username = ? ", username);
    }

    public int countByStatus(ReservationStatus status) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM reservations WHERE status=?")) {
            p.setString(1, status.name());
            try (ResultSet r = p.executeQuery()) { r.next(); return r.getInt(1); }
        }
    }

    public int countActiveFor(String username) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement(
                     "SELECT COUNT(*) FROM reservations WHERE customer_username=? AND status IN ('RESERVED','READY')")) {
            p.setString(1, username);
            try (ResultSet r = p.executeQuery()) { r.next(); return r.getInt(1); }
        }
    }

    /** Staff marks a reserved order as ready to be collected. */
    public void markReady(int id) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement("UPDATE reservations SET status='READY' WHERE id=? AND status='RESERVED'")) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }

    /** Cancels an active reservation and puts the books back in stock. */
    public void cancel(int id) throws SQLException {
        try (Connection c = Database.connect()) {
            c.setAutoCommit(false);
            try {
                if (!isActive(c, id)) throw new SQLException("This reservation can no longer be cancelled.");
                try (PreparedStatement p = c.prepareStatement(
                        "SELECT book_id, qty FROM reservation_items WHERE reservation_id=?")) {
                    p.setInt(1, id);
                    try (ResultSet r = p.executeQuery()) {
                        while (r.next()) {
                            try (PreparedStatement u = c.prepareStatement("UPDATE books SET stock = stock + ? WHERE id = ?")) {
                                u.setInt(1, r.getInt(2));
                                u.setInt(2, r.getInt(1));
                                u.executeUpdate();
                            }
                        }
                    }
                }
                try (PreparedStatement p = c.prepareStatement("UPDATE reservations SET status='CANCELLED' WHERE id=?")) {
                    p.setInt(1, id);
                    p.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** The customer came to the store: take payment, create the sale/receipt and close the reservation. */
    public Sale pickup(int id, String cashier, Discount discount, double cash) throws SQLException {
        Date now = new Date();
        try (Connection c = Database.connect()) {
            c.setAutoCommit(false);
            try {
                if (!isActive(c, id)) throw new SQLException("This reservation can no longer be picked up.");
                List<SaleLine> lines = new ArrayList<>();
                List<Integer> bookIds = new ArrayList<>();
                double subtotal = 0;
                try (PreparedStatement p = c.prepareStatement(
                        "SELECT book_id, title, qty, unit_price FROM reservation_items WHERE reservation_id=? ORDER BY id")) {
                    p.setInt(1, id);
                    try (ResultSet r = p.executeQuery()) {
                        while (r.next()) {
                            SaleLine l = new SaleLine(r.getString(2), r.getInt(3), r.getDouble(4));
                            lines.add(l);
                            bookIds.add(r.getInt(1));
                            subtotal += l.getAmount();
                        }
                    }
                }
                subtotal = Math.round(subtotal * 100.0) / 100.0;
                double discountAmt = discount.computeAmount(subtotal);
                double total = Math.round((subtotal - discountAmt) * 100.0) / 100.0;
                if (cash < total) throw new SQLException("Cash received is less than the amount due.");

                try (PreparedStatement p = c.prepareStatement("INSERT INTO sales(sale_date,cashier,subtotal,discount_name,"
                        + "discount_amt,total,cash,change_amt) VALUES(?,?,?,?,?,?,?,?)")) {
                    p.setString(1, new SimpleDateFormat(DATE_TIME).format(now));
                    p.setString(2, cashier);
                    p.setDouble(3, subtotal);
                    p.setString(4, discount.getName());
                    p.setDouble(5, discountAmt);
                    p.setDouble(6, total);
                    p.setDouble(7, cash);
                    p.setDouble(8, Math.round((cash - total) * 100.0) / 100.0);
                    p.executeUpdate();
                }
                int saleId = lastId(c);
                for (int i = 0; i < lines.size(); i++) {      // stock was already deducted when reserving
                    try (PreparedStatement p = c.prepareStatement(
                            "INSERT INTO sale_items(sale_id,book_id,title,qty,unit_price) VALUES(?,?,?,?,?)")) {
                        p.setInt(1, saleId);
                        p.setInt(2, bookIds.get(i));
                        p.setString(3, lines.get(i).getTitle());
                        p.setInt(4, lines.get(i).getQuantity());
                        p.setDouble(5, lines.get(i).getUnitPrice());
                        p.executeUpdate();
                    }
                }
                try (PreparedStatement p = c.prepareStatement(
                        "UPDATE reservations SET status='PICKED_UP', sale_id=? WHERE id=?")) {
                    p.setInt(1, saleId);
                    p.setInt(2, id);
                    p.executeUpdate();
                }
                c.commit();
                return new Sale(saleId, now, cashier, subtotal, discount.getName(), discountAmt, total, cash, lines);
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // ---------- helpers ----------
    private boolean isActive(Connection c, int id) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("SELECT status FROM reservations WHERE id=?")) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() && ReservationStatus.from(r.getString(1)).isActive();
            }
        }
    }

    private int lastId(Connection c) throws SQLException {
        try (Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT last_insert_rowid()")) {
            r.next();
            return r.getInt(1);
        }
    }

    private List<Reservation> query(String where, String param) throws SQLException {
        List<Reservation> list = new ArrayList<>();
        try (Connection c = Database.connect()) {
            try (PreparedStatement p = c.prepareStatement("SELECT id, customer_username, customer_name, phone, pickup_date, "
                    + "created_at, status, total FROM reservations " + where + "ORDER BY id DESC")) {
                if (param != null) p.setString(1, param);
                try (ResultSet r = p.executeQuery()) {
                    while (r.next()) {
                        Date created;
                        try { created = new SimpleDateFormat(DATE_TIME).parse(r.getString(6)); }
                        catch (java.text.ParseException e) { created = new Date(); }
                        list.add(new Reservation(r.getInt(1), r.getString(2), r.getString(3), r.getString(4),
                                LocalDate.parse(r.getString(5)), created, ReservationStatus.from(r.getString(7)),
                                r.getDouble(8), new ArrayList<>()));
                    }
                }
            }
            for (Reservation res : list) {
                try (PreparedStatement p = c.prepareStatement(
                        "SELECT title, qty, unit_price FROM reservation_items WHERE reservation_id=? ORDER BY id")) {
                    p.setInt(1, res.getId());
                    try (ResultSet r = p.executeQuery()) {
                        while (r.next()) res.getLines().add(new SaleLine(r.getString(1), r.getInt(2), r.getDouble(3)));
                    }
                }
            }
        }
        return list;
    }
}
