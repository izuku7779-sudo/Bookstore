public class ItemSales {
    private final String title;
    private final int quantity;
    private final double revenue;

    public ItemSales(String title, int quantity, double revenue) {
        this.title = title;
        this.quantity = quantity;
        this.revenue = revenue;
    }
    public String getTitle() { return title; }
    public int getQuantity() { return quantity; }
    public double getRevenue() { return revenue; }
}
