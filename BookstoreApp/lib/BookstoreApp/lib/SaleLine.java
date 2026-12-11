public class SaleLine {
    private final String title;
    private final int quantity;
    private final double unitPrice;

    public SaleLine(String title, int quantity, double unitPrice) {
        this.title = title;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }
    public String getTitle() { return title; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public double getAmount() { return Math.round(unitPrice * quantity * 100.0) / 100.0; }
}
