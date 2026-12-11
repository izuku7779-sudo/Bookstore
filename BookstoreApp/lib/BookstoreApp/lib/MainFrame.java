import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private User user;
    private final BookDAO bookDao = new SQLiteBookDAO();
    private final Cart cart = new Cart();
    private final JLabel userNameLabel = new JLabel();

    private final CardLayout cards = new CardLayout();
    private final JPanel pages = new JPanel(cards);
    private final Map<String, Page> pageMap = new LinkedHashMap<>();
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();
    private final JPanel sidebar = new JPanel();

    public MainFrame(User user) {
        super("Kuwento Books");
        this.user = user;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1320, 800);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        buildSidebar();
        add(sidebar, BorderLayout.WEST);
        pages.setBackground(Theme.BACKGROUND);
        add(pages, BorderLayout.CENTER);

        showPage("browse");
    }

    private void buildSidebar() {
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(230, 0));

        JLabel logo = new JLabel("Kuwento");
        logo.setFont(Theme.serif(Font.BOLD, 28));
        logo.setForeground(Theme.GOLD);
        JLabel logo2 = new JLabel("B O O K S");
        logo2.setFont(Theme.font(Font.BOLD, 11));
        logo2.setForeground(new Color(0xD9C9B4));
        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(new EmptyBorder(26, 26, 24, 10));
        brand.setAlignmentX(LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        brand.add(logo);
        brand.add(logo2);
        sidebar.add(brand);

        createPages();
        sidebar.add(Box.createVerticalGlue());

        // user card at the bottom
        userNameLabel.setText(user.getFullName());
        userNameLabel.setFont(Theme.font(Font.BOLD, 14));
        userNameLabel.setForeground(Color.WHITE);
        JLabel role = new JLabel(user.getRoleLabel());
        role.setOpaque(true);
        role.setBackground(Theme.GOLD);
        role.setForeground(Theme.TEXT);
        role.setFont(Theme.font(Font.BOLD, 10));
        role.setBorder(new EmptyBorder(3, 8, 3, 8));
        StyledButton logout = new StyledButton("Log out", StyledButton.Kind.NEUTRAL);
        logout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        JPanel roleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        roleRow.setOpaque(false);
        roleRow.add(role);
        JPanel userCard = new JPanel();
        userCard.setOpaque(false);
        userCard.setLayout(new BoxLayout(userCard, BoxLayout.Y_AXIS));
        userCard.setBorder(new EmptyBorder(16, 26, 22, 20));
        userCard.setAlignmentX(LEFT_ALIGNMENT);
        userCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        for (JComponent c : new JComponent[]{userNameLabel, roleRow, logout}) c.setAlignmentX(LEFT_ALIGNMENT);
        userCard.add(userNameLabel);
        userCard.add(Box.createVerticalStrut(6));
        userCard.add(roleRow);
        userCard.add(Box.createVerticalStrut(14));
        userCard.add(logout);
        sidebar.add(userCard);
    }

    private void createPages() {
        if (user.isCustomer()) {
            ReservationDAO reservations = new ReservationDAO();
            BrowsePanel browse = new BrowsePanel(bookDao, cart, this::updateCartBadge,
                    () -> showPage("reserve"), true);
            ReservePanel reserve = new ReservePanel(cart, user, reservations, this::updateCartBadge,
                    () -> showPage("browse"), reservation -> showPage("myreservations"));
            addPage("browse", "Browse Books", browse);
            addPage("reserve", "Reservation Cart", reserve);
            addPage("myreservations", "My Reservations",
                    new MyReservationsPanel(user, reservations, this::updateCartBadge));
        } else {
            BrowsePanel browse = new BrowsePanel(bookDao, cart, this::updateCartBadge,
                    () -> showPage("cart"), false);
            CheckoutPanel checkout = new CheckoutPanel(cart, user, this::updateCartBadge,
                    () -> showPage("browse"), this::afterSale);
            addPage("browse", "Browse Books", browse);
            addPage("cart", "Cart", checkout);
            sectionLabel("RECORDS");
            addPage("history", "Sales History", new HistoryPanel());
            addPage("lowstock", "Low Stock", new LowStockPanel(bookDao));
            addPage("reservations", "Reservations", new ReservationsPanel(user, this::updateCartBadge));
            if (user.isAdmin()) {
                sectionLabel("ADMIN");
                addPage("reports", "Reports", new ReportsPanel());
                addPage("manage", "Manage Books", new ManageBooksPanel(bookDao));
                addPage("staff", "Staff Accounts", new StaffAccountsPanel(user));
            }
        }
    }

    private void addPage(String key, String label, JPanel panel) {
        pages.add(panel, key);
        pageMap.put(key, (Page) panel);
        NavButton b = new NavButton(label);
        b.addActionListener(e -> showPage(key));
        navButtons.put(key, b);
        sidebar.add(b);
    }

    private void sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 10));
        l.setForeground(Theme.GOLD);
        l.setBorder(new EmptyBorder(22, 26, 6, 0));
        l.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(l);
    }

    public void showPage(String key) {
        for (Map.Entry<String, NavButton> e : navButtons.entrySet()) e.getValue().setSelectedItem(e.getKey().equals(key));
        cards.show(pages, key);
        pageMap.get(key).onShow();
    }

    private void updateCartBadge() {
        int n = cart.getCount();
        String key = user.isCustomer() ? "reserve" : "cart";
        String label = user.isCustomer() ? "Reservation Cart" : "Cart";
        navButtons.get(key).setText(n > 0 ? label + "  (" + n + ")" : label);
    }

    private void afterSale(Sale sale) {
        showPage("browse");
        new ReceiptDialog(this, sale).setVisible(true);
    }
}
