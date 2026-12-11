public class PrintedBook extends Book {
    public PrintedBook(int id, String code, String category, String title, String author,
                       String description, double price, int stock, String imagePath) {
        super(id, code, category, title, author, description, price, stock, imagePath);
    }
    @Override public String getFormat() { return "Printed"; }
    @Override public double getFinalPrice() { return getPrice(); }
}
