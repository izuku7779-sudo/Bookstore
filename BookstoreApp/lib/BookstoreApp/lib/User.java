public abstract class User {
    public static final String ADMIN = "admin";
    public static final String CASHIER = "cashier";
    public static final String CUSTOMER = "customer";

    private final String username;
    private final String fullName;
    private final String phone;
    private final String email;

    protected User(String username, String fullName, String phone) {
        this(username, fullName, phone, "");
    }

    protected User(String username, String fullName, String phone, String email) {
        this.username = username;
        this.fullName = fullName;
        this.phone = phone == null ? "" : phone;
        this.email = email == null ? "" : email;
    }

    public abstract String getRole();
    public abstract String getRoleLabel();

    public boolean isAdmin() { return false; }
    public boolean isCustomer() { return false; }
    public boolean isStaff() { return !isCustomer(); }   // admin and cashier

    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }

    /** Factory: builds the right subclass from the role saved in the database. */
    public static User create(String role, String username, String fullName, String phone) {
        return create(role, username, fullName, phone, "");
    }

    public static User create(String role, String username, String fullName, String phone, String email) {
        if (ADMIN.equalsIgnoreCase(role)) return new Admin(username, fullName, phone, email);
        if (CUSTOMER.equalsIgnoreCase(role)) return new Customer(username, fullName, phone, email);
        return new Cashier(username, fullName, phone, email);
    }
}
