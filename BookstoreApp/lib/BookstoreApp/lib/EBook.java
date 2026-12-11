public class EBook extends Book {
    private static final double DISCOUNT = 0.20;

    public EBook(int id, String code, String category, String title, String author,
                 String description, double price, int stock, String imagePath) {
        super(id, code, category, title, author, description, price, stock, imagePath);
    }
    @Override public String getFormat() { return "E-Book"; }
    @Override public double getFinalPrice() { return Math.round(getPrice() * (1 - DISCOUNT) * 100.0) / 100.0; }
}
