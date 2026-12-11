/** INHERITANCE: Store administrator: sells, handles reservations, reports and manages books. */
public class Admin extends User {
    public Admin(String username, String fullName, String phone) { super(username, fullName, phone); }
    public Admin(String username, String fullName, String phone, String email) { super(username, fullName, phone, email); }
    @Override public String getRole() { return User.ADMIN; }
    @Override public String getRoleLabel() { return "ADMIN"; }
    @Override public boolean isAdmin() { return true; }
}
