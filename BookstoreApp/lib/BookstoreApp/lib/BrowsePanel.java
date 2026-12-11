import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BrowsePanel extends JPanel implements Page {
    private static final String[] CATEGORIES = {"All", "Fiction", "Non-Fiction", "Academic"};
    private static final String[] SORTS = {"Title (A-Z)", "Price: low to high", "Price: high to low", "Lowest stock first"};

    private final BookDAO dao;
    private final Cart cart;
    private final Runnable onCartChanged;
    private final Runnable onReviewCart;
    private final boolean reserveMode;      

    private String category = "All";
    private final Map<String, PillButton> chips = new LinkedHashMap<>();
    private final HintTextField searchField = new HintTextField("Search title, author or code");
    private final JComboBox<String> sortBox = new JComboBox<>(SORTS);
    private final JLabel countLabel = new JLabel(" ");
    private final ScrollPanel list = new ScrollPanel();
    private final JLabel cartInfo = new JLabel();
    private final JPanel cartBar = new JPanel(new BorderLayout());

    public BrowsePanel(BookDAO dao, Cart cart, Runnable onCartChanged, Runnable onReviewCart, boolean reserveMode) {
        this.dao = dao;
        this.cart = cart;
        this.onCartChanged = onCartChanged;
        this.onReviewCart = onReviewCart;
        this.reserveMode = reserveMode;
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 0, 28));

        searchField.setFont(Theme.font(Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Theme.BORDER, 1, true), new EmptyBorder(8, 12, 8, 12)));
        searchField.setPreferredSize(new Dimension(260, 38));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { load(); }
            public void removeUpdate(DocumentEvent e) { load(); }
            public void changedUpdate(DocumentEvent e) { load(); }
        });
        sortBox.setBackground(Color.WHITE);
        sortBox.addActionListener(e -> load());

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tools.setOpaque(false);
        tools.add(searchField);
        tools.add(sortBox);
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(Theme.header("Browse Books", reserveMode ? "Pick a book and add it to your reservation. You pay at the store when you pick it up." : "Pick a book, set the quantity and add it to the cart."), BorderLayout.WEST);
        titleRow.add(tools, BorderLayout.EAST);

        JPanel chipRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chipRow.setOpaque(false);
        for (String c : CATEGORIES) {
            PillButton chip = new PillButton(c);
            chip.addActionListener(e -> selectCategory(c));
            chips.put(c, chip);
            chipRow.add(chip);
        }
        countLabel.setForeground(Theme.MUTED);
        JPanel chipLine = new JPanel(new BorderLayout());
        chipLine.setOpaque(false);
        chipLine.add(chipRow, BorderLayout.WEST);
        chipLine.add(countLabel, BorderLayout.EAST);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(titleRow);
        top.add(Box.createVerticalStrut(14));
        top.add(chipLine);
        add(top, BorderLayout.NORTH);

        // ---- middle: the shelf
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(list, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        add(scroll, BorderLayout.CENTER);

       cartBar.setBackground(Theme.SIDEBAR);
        cartBar.setBorder(new EmptyBorder(12, 20, 12, 20));
        cartInfo.setForeground(Color.WHITE);
        cartInfo.setFont(Theme.font(Font.BOLD, 14));
        StyledButton review = new StyledButton(reserveMode ? "Review reservation  >" : "Review cart  >", StyledButton.Kind.GOLD);
        review.addActionListener(e -> onReviewCart.run());
        cartBar.add(cartInfo, BorderLayout.WEST);
        cartBar.add(review, BorderLayout.EAST);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(0, 0, 14, 0));
        bottom.add(cartBar, BorderLayout.CENTER);
        bottom.setVisible(false);
        cartBar.putClientProperty("wrapper", bottom);
        add(bottom, BorderLayout.SOUTH);

        selectCategory("All");
    }

    @Override public void onShow() { load(); updateCartBar(); }

    private void selectCategory(String name) {
        category = name;
        for (Map.Entry<String, PillButton> e : chips.entrySet()) e.getValue().setActive(e.getKey().equals(name));
        load();
    }

    private void load() {
        list.removeAll();
        try {
            List<Book> books = dao.search(searchField.getText().trim(), category);
            Comparator<Book> order;
            switch (sortBox.getSelectedIndex()) {
                case 1: order = Comparator.comparingDouble(Book::getFinalPrice); break;
                case 2: order = Comparator.comparingDouble(Book::getFinalPrice).reversed(); break;
                case 3: order = Comparator.comparingInt(Book::getStock); break;
                default: order = Comparator.comparing(b -> b.getTitle().toLowerCase());
            }
            books.sort(order);
            for (Book b : books) {
                JPanel row = createRow(b);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
                row.setAlignmentX(LEFT_ALIGNMENT);
                list.add(row);
                list.add(Box.createVerticalStrut(10));
            }
            if (books.isEmpty()) {
                JLabel none = new JLabel("No books found.");
                none.setForeground(Theme.MUTED);
                list.add(none);
            }
            countLabel.setText(books.size() + (books.size() == 1 ? " book" : " books"));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        list.revalidate();
        list.repaint();
    }

    private JPanel createRow(Book b) {
        JPanel row = new JPanel(new BorderLayout(18, 0));
        row.setBackground(Color.WHITE);
        row.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(b.isLowStock() ? new Color(0xE9B8B3) : Theme.BORDER, 1, true),
                new EmptyBorder(12, 12, 12, 18)));

        JLabel cover = new JLabel(ImageUtil.forBook(b, 84, 116));
        cover.setVerticalAlignment(SwingConstants.TOP);
        row.add(cover, BorderLayout.WEST);

        // ---- details
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(Theme.shorten(b.getTitle(), 48));
        title.setFont(Theme.serif(Font.BOLD, 17));
        JLabel author = new JLabel("by " + b.getAuthor() + "   |   Code " + b.getCode());
        author.setFont(Theme.font(Font.ITALIC, 12));
        author.setForeground(Theme.MUTED);
        JLabel desc = new JLabel(Theme.shorten(b.getDescription(), 95));
        desc.setFont(Theme.font(Font.PLAIN, 12));
        desc.setForeground(new Color(0x5A4A3C));
        JPanel tags = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tags.setOpaque(false);
        tags.add(tag(b.getCategory(), Theme.ACCENT, Theme.SOFT));
        tags.add(tag(b.getFormat(), new Color(0x3A5A40), new Color(0xE3EEDF)));
        if (b.getStock() == 0) tags.add(tag("SOLD OUT", Color.WHITE, Theme.DANGER));
        else if (b.isLowStock()) tags.add(tag("ONLY " + b.getStock() + " LEFT", Theme.DANGER, new Color(0xFDECEA)));
        else tags.add(tag(reserveMode ? "Available" : b.getStock() + " in stock", Theme.MUTED, new Color(0xF2EFEA)));
        for (JComponent c : new JComponent[]{title, author, desc, tags}) c.setAlignmentX(LEFT_ALIGNMENT);
        info.add(title);
        info.add(Box.createVerticalStrut(3));
        info.add(author);
        info.add(Box.createVerticalStrut(8));
        info.add(desc);
        info.add(Box.createVerticalStrut(10));
        info.add(tags);
        row.add(info, BorderLayout.CENTER);

        // ---- price + quantity + add
        JLabel price = new JLabel(Theme.peso(b.getFinalPrice()), SwingConstants.CENTER);
        price.setFont(Theme.serif(Font.BOLD, 22));
        price.setForeground(Theme.ACCENT);
        JLabel was = new JLabel(b.getFinalPrice() < b.getPrice()
                ? "<html><strike>" + Theme.peso(b.getPrice()) + "</strike> &nbsp;20% off</html>" : " ", SwingConstants.CENTER);
        was.setFont(Theme.font(Font.PLAIN, 11));
        was.setForeground(Theme.MUTED);

        final int[] qty = {1};
        JLabel qtyLabel = new JLabel("1", SwingConstants.CENTER);
        qtyLabel.setPreferredSize(new Dimension(36, 28));
        qtyLabel.setBorder(new LineBorder(Theme.BORDER, 1, true));
        StyledButton minus = small("\u2212");
        StyledButton plus = small("+");
        minus.addActionListener(e -> { if (qty[0] > 1) qty[0]--; qtyLabel.setText("" + qty[0]); });
        plus.addActionListener(e -> { if (qty[0] < b.getStock()) qty[0]++; qtyLabel.setText("" + qty[0]); });
        JPanel stepper = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        stepper.setOpaque(false);
        stepper.add(minus);
        stepper.add(qtyLabel);
        stepper.add(plus);

        StyledButton add = new StyledButton(b.getStock() > 0 ? (reserveMode ? "Reserve" : "Add to cart") : "Unavailable", StyledButton.Kind.PRIMARY);
        add.setEnabled(b.getStock() > 0);
        add.addActionListener(e -> {
            if (cart.add(b, qty[0]) == 0) {
                JOptionPane.showMessageDialog(this, "No more stock available for \"" + b.getTitle() + "\".");
            } else {
                updateCartBar();
                onCartChanged.run();
            }
        });

        JPanel buy = new JPanel();
        buy.setOpaque(false);
        buy.setLayout(new BoxLayout(buy, BoxLayout.Y_AXIS));
        buy.setPreferredSize(new Dimension(190, 136));
        add.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        for (JComponent c : new JComponent[]{price, was, stepper, add}) c.setAlignmentX(CENTER_ALIGNMENT);
        price.setMaximumSize(new Dimension(Integer.MAX_VALUE, price.getPreferredSize().height));
        was.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        stepper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        buy.add(price);
        buy.add(was);
        buy.add(Box.createVerticalStrut(6));
        buy.add(stepper);
        buy.add(Box.createVerticalStrut(8));
        buy.add(add);
        row.add(buy, BorderLayout.EAST);
        return row;
    }

    private JLabel tag(String text, Color fg, Color bg) {
        JLabel l = new JLabel(text);
        l.setOpaque(true);
        l.setForeground(fg);
        l.setBackground(bg);
        l.setFont(Theme.font(Font.BOLD, 10));
        l.setBorder(new EmptyBorder(3, 8, 3, 8));
        return l;
    }

    private StyledButton small(String text) {
        StyledButton b = new StyledButton(text, StyledButton.Kind.NEUTRAL);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setPreferredSize(new Dimension(30, 28));
        return b;
    }

    private void updateCartBar() {
        JComponent wrapper = (JComponent) cartBar.getClientProperty("wrapper");
        wrapper.setVisible(!cart.isEmpty());
        cartInfo.setText(cart.getCount() + (cart.getCount() == 1 ? " book" : " books")
                + (reserveMode ? " in your reservation   |   Estimated total " : " in your cart   |   Subtotal ")
                + Theme.peso(cart.getSubtotal()));
        revalidate();
    }
}
