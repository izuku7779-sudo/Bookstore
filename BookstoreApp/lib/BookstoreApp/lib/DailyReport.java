import java.util.List;

public class DailyReport {
    private final String date;
    private final int receipts;
    private final int itemsSold;
    private final double netSales;
    private final double discounts;
    private final List<ItemSales> topItems;

    public DailyReport(String date, int receipts, int itemsSold, double netSales,
                       double discounts, List<ItemSales> topItems) {
        this.date = date;
        this.receipts = receipts;
        this.itemsSold = itemsSold;
        this.netSales = netSales;
        this.discounts = discounts;
        this.topItems = topItems;
    }
    public String getDate() { return date; }
    public int getReceipts() { return receipts; }
    public int getItemsSold() { return itemsSold; }
    public double getNetSales() { return netSales; }
    public double getDiscounts() { return discounts; }
    public List<ItemSales> getTopItems() { return topItems; }
    public ItemSales getBestSeller() { return topItems.isEmpty() ? null : topItems.get(0); }
}
