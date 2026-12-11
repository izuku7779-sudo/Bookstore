/** INHERITANCE: Staff: sells, handles reservations and views sales history. */
public class Cashier extends User {
    public Cashier(String username, String fullName, String phone) { super(username, fullName, phone); }
    public Cashier(String username, String fullName, String phone, String email) { super(username, fullName, phone, email); }
    @Override public String getRole() { return User.CASHIER; }
    @Override public String getRoleLabel() { return "CASHIER"; }

}
