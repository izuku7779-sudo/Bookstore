import java.util.Date;
import java.util.List;

/** A completed sale (one receipt). */
public class Sale {
    private final int id;
    private final Date date;
    private final String cashier;
    private final double subtotal;
    private final String discountName;
    private final double discountAmount;
    private final double total;
    private final double cash;
    private final List<SaleLine> lines;

    public Sale(int id, Date date, String cashier, double subtotal, String discountName,
                double discountAmount, double total, double cash, List<SaleLine> lines) {
        this.id = id;
        this.date = date;
        this.cashier = cashier;
        this.subtotal = subtotal;
        this.discountName = discountName;
        this.discountAmount = discountAmount;
        this.total = total;
        this.cash = cash;
        this.lines = lines;
    }
    public int getId() { return id; }
    public Date getDate() { return date; }
    public String getCashier() { return cashier; }
    public double getSubtotal() { return subtotal; }
    public String getDiscountName() { return discountName; }
    public double getDiscountAmount() { return discountAmount; }
    public double getTotal() { return total; }
    public double getCash() { return cash; }
    public double getChange() { return Math.round((cash - total) * 100.0) / 100.0; }
    public List<SaleLine> getLines() { return lines; }
}
