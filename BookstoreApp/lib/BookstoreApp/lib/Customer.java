/** INHERITANCE: Online customer: reserves books for store pickup. */
public class Customer extends User {
    public Customer(String username, String fullName, String phone) { super(username, fullName, phone); }
    public Customer(String username, String fullName, String phone, String email) { super(username, fullName, phone, email); }
    @Override public String getRole() { return User.CUSTOMER; }
    @Override public String getRoleLabel() { return "CUSTOMER"; }
    @Override public boolean isCustomer() { return true; }
}
