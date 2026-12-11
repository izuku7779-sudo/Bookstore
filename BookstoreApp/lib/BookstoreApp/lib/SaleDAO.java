import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SaleDAO {
    private static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

     public Sale save(String cashier, Cart cart, double cash) throws SQLException {
        double subtotal = cart.getSubtotal();
        double discountAmt = cart.getDiscountAmount();
        double total = cart.getTotal();
        String discountName = cart.getDiscount().getName();
        Date now = new Date();
        try (Connection c = Database.connect()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement p = c.prepareStatement("INSERT INTO sales(sale_date,cashier,subtotal,"
                        + "discount_name,discount_amt,total,cash,change_amt) VALUES(?,?,?,?,?,?,?,?)")) {
                    p.setString(1, new SimpleDateFormat(DATE_FORMAT).format(now));
                    p.setString(2, cashier);
                    p.setDouble(3, subtotal);
                    p.setString(4, discountName);
                    p.setDouble(5, discountAmt);
                    p.setDouble(6, total);
                    p.setDouble(7, cash);
                    p.setDouble(8, Math.round((cash - total) * 100.0) / 100.0);
                    p.executeUpdate();
                }
                int saleId;
                try (Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT last_insert_rowid()")) {
                    r.next();
                    saleId = r.getInt(1);
                }
                List<SaleLine> lines = new ArrayList<>();
                for (CartItem ci : cart.getItems()) {
                    try (PreparedStatement p = c.prepareStatement(
                            "UPDATE books SET stock = stock - ? WHERE id = ? AND stock >= ?")) {
                        p.setInt(1, ci.getQuantity());
                        p.setInt(2, ci.getBook().getId());
                        p.setInt(3, ci.getQuantity());
                        if (p.executeUpdate() == 0) {
                            throw new SQLException("Not enough stock for \"" + ci.getBook().getTitle() + "\".");
                        }
                    }
                    try (PreparedStatement p = c.prepareStatement(
                            "INSERT INTO sale_items(sale_id,book_id,title,qty,unit_price) VALUES(?,?,?,?,?)")) {
                        p.setInt(1, saleId);
                        p.setInt(2, ci.getBook().getId());
                        p.setString(3, ci.getBook().getTitle());
                        p.setInt(4, ci.getQuantity());
                        p.setDouble(5, ci.getUnitPrice());
                        p.executeUpdate();
                    }
                    lines.add(new SaleLine(ci.getBook().getTitle(), ci.getQuantity(), ci.getUnitPrice()));
                }
                c.commit();
                return new Sale(saleId, now, cashier, subtotal, discountName, discountAmt, total, cash, lines);
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private static final String SALE_COLUMNS = "SELECT id, sale_date, cashier, COALESCE(subtotal,total), "
            + "COALESCE(discount_name,'No discount'), COALESCE(discount_amt,0), total, cash FROM sales ";

    /** Newest receipts first (without their item lines). */
    public List<Sale> findAll() throws SQLException {
        List<Sale> list = new ArrayList<>();
        try (Connection c = Database.connect(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery(SALE_COLUMNS + "ORDER BY id DESC LIMIT 500")) {
            while (r.next()) list.add(map(r, new ArrayList<>()));
        }
        return list;
    }

    /** One receipt with all its item lines. */
    public Sale findById(int id) throws SQLException {
        try (Connection c = Database.connect()) {
            List<SaleLine> lines = new ArrayList<>();
            try (PreparedStatement p = c.prepareStatement(
                    "SELECT title, qty, unit_price FROM sale_items WHERE sale_id=? ORDER BY id")) {
                p.setInt(1, id);
                try (ResultSet r = p.executeQuery()) {
                    while (r.next()) lines.add(new SaleLine(r.getString(1), r.getInt(2), r.getDouble(3)));
                }
            }
            try (PreparedStatement p = c.prepareStatement(SALE_COLUMNS + "WHERE id=?")) {
                p.setInt(1, id);
                try (ResultSet r = p.executeQuery()) {
                    return r.next() ? map(r, lines) : null;
                }
            }
        }
    }

    /** @param isoDate day in yyyy-MM-dd form */
    public DailyReport dailyReport(String isoDate) throws SQLException {
        String like = isoDate + "%";
        int receipts = 0;
        int items = 0;
        double net = 0, discounts = 0;
        List<ItemSales> top = new ArrayList<>();
        try (Connection c = Database.connect()) {
            try (PreparedStatement p = c.prepareStatement("SELECT COUNT(*), COALESCE(SUM(total),0), "
                    + "COALESCE(SUM(discount_amt),0) FROM sales WHERE sale_date LIKE ?")) {
                p.setString(1, like);
                try (ResultSet r = p.executeQuery()) {
                    r.next();
                    receipts = r.getInt(1);
                    net = r.getDouble(2);
                    discounts = r.getDouble(3);
                }
            }
            String inDay = "FROM sale_items WHERE sale_id IN (SELECT id FROM sales WHERE sale_date LIKE ?) ";
            try (PreparedStatement p = c.prepareStatement("SELECT COALESCE(SUM(qty),0) " + inDay)) {
                p.setString(1, like);
                try (ResultSet r = p.executeQuery()) {
                    r.next();
                    items = r.getInt(1);
                }
            }
            try (PreparedStatement p = c.prepareStatement("SELECT title, SUM(qty) q, SUM(qty*unit_price) rev " + inDay
                    + "GROUP BY title ORDER BY q DESC, rev DESC LIMIT 10")) {
                p.setString(1, like);
                try (ResultSet r = p.executeQuery()) {
                    while (r.next()) top.add(new ItemSales(r.getString(1), r.getInt(2), r.getDouble(3)));
                }
            }
        }
        return new DailyReport(isoDate, receipts, items, net, discounts, top);
    }

    private Sale map(ResultSet r, List<SaleLine> lines) throws SQLException {
        Date date;
        try {
            date = new SimpleDateFormat(DATE_FORMAT).parse(r.getString(2));
        } catch (ParseException e) {
            date = new Date();
        }
        return new Sale(r.getInt(1), date, r.getString(3), r.getDouble(4), r.getString(5),
                r.getDouble(6), r.getDouble(7), r.getDouble(8), lines);
    }
}
