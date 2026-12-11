
public abstract class Book {
    public static final String[] CATEGORIES = {"Fiction", "Non-Fiction", "Academic"};
    public static final String[] FORMATS = {"Printed", "E-Book"};

    public static final int LOW_STOCK_LEVEL = 5;   

    private int id;
    private String code;
    private String category;
    private String title;
    private String author;
    private String description;
    private double price;
    private int stock;
    private String imagePath;

    protected Book(int id, String code, String category, String title, String author,
                   String description, double price, int stock, String imagePath) {
        this.id = id;
        this.code = code;
        this.category = category;
        this.title = title;
        this.author = author;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.imagePath = imagePath;
    }

    public abstract String getFormat();
    public abstract double getFinalPrice();

     public static Book create(String format, int id, String code, String category, String title,
                              String author, String description, double price, int stock, String imagePath) {
        if ("E-Book".equalsIgnoreCase(format)) {
            return new EBook(id, code, category, title, author, description, price, stock, imagePath);
        }
        return new PrintedBook(id, code, category, title, author, description, price, stock, imagePath);
    }

    public boolean isLowStock() { return stock <= LOW_STOCK_LEVEL; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}
