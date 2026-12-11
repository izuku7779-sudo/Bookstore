import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class LandingFrame extends JFrame {

    public LandingFrame() {
        super("Kuwento Books - Welcome");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 780);
        setLocationRelativeTo(null);

        ScrollPanel page = new ScrollPanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(Theme.BACKGROUND);
        page.add(buildNav());
        page.add(buildHero());
        page.add(buildSteps());
        page.add(buildFeatured());
        page.add(buildFooter());

        JScrollPane scroll = new JScrollPane(page, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        setContentPane(scroll);
    }

    private JPanel buildNav() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(Theme.SIDEBAR);
        nav.setBorder(new EmptyBorder(14, 40, 14, 40));
        nav.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        nav.setAlignmentX(LEFT_ALIGNMENT);
        JLabel logo = new JLabel("Kuwento Books");
        logo.setFont(Theme.serif(Font.BOLD, 24));
        logo.setForeground(Theme.GOLD);
        nav.add(logo, BorderLayout.WEST);
        StyledButton in = new StyledButton("Sign in", StyledButton.Kind.NEUTRAL);
        StyledButton up = new StyledButton("Create account", StyledButton.Kind.GOLD);
        in.addActionListener(e -> openLogin());
        up.addActionListener(e -> openRegister());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(in);
        right.add(up);
        nav.add(right, BorderLayout.EAST);
        return nav;
    }

    private JPanel buildHero() {
        JPanel hero = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, Theme.SIDEBAR, getWidth(), getHeight(), Theme.HEADER_LEFT));
                g2.fillRect(0, 0, getWidth(), getHeight());
                ShelfArt.paint(g2, Math.max(520, getWidth() - 480), getHeight() - 50, 430);
                g2.dispose();
            }
        };
        hero.setPreferredSize(new Dimension(100, 430));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 430));
        hero.setAlignmentX(LEFT_ALIGNMENT);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setBorder(new EmptyBorder(60, 60, 40, 0));
        JLabel eyebrow = new JLabel("ONLINE RESERVATION  |  STORE PICKUP");
        eyebrow.setFont(Theme.font(Font.BOLD, 12));
        eyebrow.setForeground(Theme.GOLD);
        JLabel h1 = new JLabel("Reserve your next");
        JLabel h2 = new JLabel("favorite book.");
        for (JLabel l : new JLabel[]{h1, h2}) {
            l.setFont(Theme.serif(Font.BOLD, 46));
            l.setForeground(Color.WHITE);
        }
        JLabel sub = new JLabel("<html>Browse our shelves, reserve in a few clicks, and pick your<br>books up at the store counter. No delivery. No waiting in line.</html>");
        sub.setFont(Theme.font(Font.PLAIN, 15));
        sub.setForeground(new Color(0xE6D9C6));

        StyledButton up = new StyledButton("Create account", StyledButton.Kind.GOLD);
        StyledButton in = new StyledButton("Sign in", StyledButton.Kind.NEUTRAL);
        up.setFont(Theme.font(Font.BOLD, 15));
        in.setFont(Theme.font(Font.BOLD, 15));
        up.addActionListener(e -> openRegister());
        in.addActionListener(e -> openLogin());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(up);
        buttons.add(Box.createHorizontalStrut(12));
        buttons.add(in);

        for (JComponent c : new JComponent[]{eyebrow, h1, h2, sub, buttons}) c.setAlignmentX(LEFT_ALIGNMENT);
        text.add(eyebrow);
        text.add(Box.createVerticalStrut(14));
        text.add(h1);
        text.add(h2);
        text.add(Box.createVerticalStrut(16));
        text.add(sub);
        text.add(Box.createVerticalStrut(28));
        text.add(buttons);
        hero.add(text, BorderLayout.WEST);
        return hero;
    }

    private JPanel buildSteps() {
        JPanel section = section("How it works", "Three simple steps from the shelf to your hands.");
        JPanel row = new JPanel(new GridLayout(1, 3, 20, 0));
        row.setOpaque(false);
        row.add(stepCard("1", "Browse & reserve", "Find your books online, pick the quantity and choose the day you want to visit."));
        row.add(stepCard("2", "We prepare your order", "The store sets your books aside and marks them Ready for pickup."));
        row.add(stepCard("3", "Pick up & pay", "Show your reservation slip to the cashier, pay at the counter and get your official receipt."));
        row.setAlignmentX(LEFT_ALIGNMENT);
        section.add(row);
        return section;
    }

    private JPanel stepCard(String number, String title, String body) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new CompoundBorder(new LineBorder(Theme.BORDER, 1, true), new EmptyBorder(22, 22, 22, 22)));
        card.setPreferredSize(new Dimension(250, 200));
        JLabel n = new JLabel(number, SwingConstants.CENTER);
        n.setOpaque(true);
        n.setBackground(Theme.GOLD);
        n.setForeground(Theme.TEXT);
        n.setFont(Theme.serif(Font.BOLD, 18));
        n.setMaximumSize(new Dimension(38, 38));
        n.setPreferredSize(new Dimension(38, 38));
        JLabel t = new JLabel(title);
        t.setFont(Theme.serif(Font.BOLD, 17));
        JTextArea b = new JTextArea(body);          // wraps text to the card width
        b.setEditable(false);
        b.setFocusable(false);
        b.setLineWrap(true);
        b.setWrapStyleWord(true);
        b.setOpaque(false);
        b.setFont(Theme.font(Font.PLAIN, 13));
        b.setForeground(Theme.MUTED);
        b.setBorder(null);
        for (JComponent c : new JComponent[]{n, t, b}) c.setAlignmentX(LEFT_ALIGNMENT);
        card.add(n);
        card.add(Box.createVerticalStrut(14));
        card.add(t);
        card.add(Box.createVerticalStrut(6));
        card.add(b);
        return card;
    }

    private JPanel buildFeatured() {
        JPanel section = section("On the shelf", "A few of the books you can reserve today.");
        JPanel row = new JPanel(new GridLayout(1, 4, 20, 0));
        row.setOpaque(false);
        try {
            List<Book> books = new SQLiteBookDAO().search("", "All");
            for (int i = 0; i < Math.min(4, books.size()); i++) row.add(bookCard(books.get(i)));
        } catch (SQLException e) {
            row.add(new JLabel("Books are not available right now."));
        }
        row.setAlignmentX(LEFT_ALIGNMENT);
        section.add(row);
        return section;
    }

    private JPanel bookCard(Book b) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new CompoundBorder(new LineBorder(Theme.BORDER, 1, true), new EmptyBorder(16, 16, 16, 16)));
        JLabel cover = new JLabel(ImageUtil.forBook(b, 120, 168));
        JLabel title = new JLabel(Theme.shorten(b.getTitle(), 22));
        title.setFont(Theme.serif(Font.BOLD, 15));
        JLabel author = new JLabel(Theme.shorten(b.getAuthor(), 26));
        author.setForeground(Theme.MUTED);
        author.setFont(Theme.font(Font.ITALIC, 12));
        JLabel price = new JLabel(Theme.peso(b.getFinalPrice()));
        price.setFont(Theme.serif(Font.BOLD, 17));
        price.setForeground(Theme.ACCENT);
        for (JComponent c : new JComponent[]{cover, title, author, price}) c.setAlignmentX(CENTER_ALIGNMENT);
        card.add(cover);
        card.add(Box.createVerticalStrut(10));
        card.add(title);
        card.add(author);
        card.add(Box.createVerticalStrut(6));
        card.add(price);
        return card;
    }

    private JPanel section(String title, String subtitle) {
        JPanel s = new JPanel();
        s.setBackground(Theme.BACKGROUND);
        s.setLayout(new BoxLayout(s, BoxLayout.Y_AXIS));
        s.setBorder(new EmptyBorder(44, 80, 20, 80));
        JLabel t = new JLabel(title);
        t.setFont(Theme.serif(Font.BOLD, 28));
        JLabel sub = new JLabel(subtitle);
        sub.setForeground(Theme.MUTED);
        t.setAlignmentX(LEFT_ALIGNMENT);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        s.add(t);
        s.add(Box.createVerticalStrut(4));
        s.add(sub);
        s.add(Box.createVerticalStrut(22));
        s.setAlignmentX(LEFT_ALIGNMENT);
        return s;
    }

    private JPanel buildFooter() {
        JPanel f = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        f.setBackground(Theme.SIDEBAR);
        f.setBorder(new EmptyBorder(26, 0, 26, 0));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        f.setAlignmentX(LEFT_ALIGNMENT);
        JLabel l = new JLabel("Kuwento Books   |   Store pickup only - pay at the counter");
        l.setForeground(new Color(0xD9C9B4));
        l.setFont(Theme.font(Font.PLAIN, 12));
        f.add(l);
        return f;
    }

    private void openLogin() { dispose(); new LoginFrame().setVisible(true); }
    private void openRegister() { dispose(); new RegisterFrame().setVisible(true); }
}
