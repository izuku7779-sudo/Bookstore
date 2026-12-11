import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ReservePanel extends JPanel implements Page {
    private final Cart cart;
    private final User user;
    private final ReservationDAO dao;
    private final Runnable onCartChanged;
    private final Consumer<Reservation> onReserved;

    private final CartItemsPanel itemsPanel;
    private final List<LocalDate> dates = new ArrayList<>();
    private final JComboBox<String> dateBox = new JComboBox<>();
    private final JTextField phoneField = new JTextField();
    private final JLabel countLabel = new JLabel();
    private final JLabel totalLabel = new JLabel();

    public ReservePanel(Cart cart, User user, ReservationDAO dao, Runnable onCartChanged,
                        Runnable onBrowse, Consumer<Reservation> onReserved) {
        this.cart = cart;
        this.user = user;
        this.dao = dao;
        this.onCartChanged = onCartChanged;
        this.onReserved = onReserved;
        this.itemsPanel = new CartItemsPanel(cart, () -> { updateSummary(); onCartChanged.run(); }, onBrowse);
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 20, 28));

        add(Theme.header("Reserve Books", "Store pickup only. No delivery, and nothing to pay online."), BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(itemsPanel, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        add(scroll, BorderLayout.CENTER);
        add(buildCard(), BorderLayout.EAST);

        LocalDate today = LocalDate.now();
        for (int i = 0; i < 7; i++) {
            LocalDate d = today.plusDays(i);
            dates.add(d);
            dateBox.addItem((i == 0 ? "Today  -  " : i == 1 ? "Tomorrow  -  " : "") + d.format(DateTimeFormatter.ofPattern("EEE, MMM d")));
        }
        dateBox.setSelectedIndex(1);
    }

    private JPanel buildCard() {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new CompoundBorder(new LineBorder(Theme.BORDER, 1, true), new EmptyBorder(18, 20, 18, 20)));
        card.setPreferredSize(new Dimension(370, 0));

        JLabel info = new JLabel("<html><b>Store pickup only</b><br>Your books are set aside for you. Pay at the counter when you pick them up.</html>");
        info.setOpaque(true);
        info.setBackground(Theme.SOFT);
        info.setBorder(new EmptyBorder(10, 12, 10, 12));
        info.setFont(Theme.font(Font.PLAIN, 12));

        dateBox.setBackground(Color.WHITE);
        Theme.styleField(phoneField);

        countLabel.setFont(Theme.font(Font.PLAIN, 13));
        totalLabel.setFont(Theme.serif(Font.BOLD, 28));
        totalLabel.setForeground(Theme.ACCENT);
        JLabel note = new JLabel("<html>Senior / PWD / student discounts are applied by the cashier with a valid ID.</html>");
        note.setFont(Theme.font(Font.PLAIN, 11));
        note.setForeground(Theme.MUTED);

        StyledButton reserve = new StyledButton("Reserve Books", StyledButton.Kind.PRIMARY);
        reserve.setFont(Theme.font(Font.BOLD, 16));
        reserve.addActionListener(e -> reserve());

        card.add(fixed(info, 70));
        card.add(Box.createVerticalStrut(16));
        card.add(caption("Pickup date"));
        card.add(fixed(dateBox, 36));
        card.add(Box.createVerticalStrut(12));
        card.add(caption("Contact number"));
        card.add(fixed(phoneField, 42));
        card.add(Box.createVerticalStrut(16));
        card.add(fixed(line(muted("Books reserved"), countLabel), 22));
        card.add(Box.createVerticalStrut(6));
        card.add(fixed(line(bold("Estimated total"), totalLabel), 44));
        card.add(Box.createVerticalStrut(4));
        card.add(fixed(note, 34));
        card.add(Box.createVerticalGlue());
        card.add(fixed(reserve, 50));
        return card;
    }

    @Override
    public void onShow() {
        itemsPanel.refresh();
        if (phoneField.getText().trim().isEmpty()) phoneField.setText(user.getPhone());
        updateSummary();
    }

    private void updateSummary() {
        countLabel.setText(String.valueOf(cart.getCount()));
        totalLabel.setText(Theme.peso(cart.getSubtotal()));
    }

    private void reserve() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your reservation is empty. Add some books first.");
            return;
        }
        String phone = phoneField.getText().trim();
        String error = Validator.phone(phone, true);
        if (error != null) { JOptionPane.showMessageDialog(this, error); return; }
        try {
            Reservation r = dao.create(user, phone, dates.get(dateBox.getSelectedIndex()), cart);
            cart.clear();
            onCartChanged.run();
            onReserved.accept(r);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Could not reserve", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JLabel caption(String t) {
        JLabel l = new JLabel(t);
        l.setFont(Theme.font(Font.BOLD, 12));
        l.setForeground(Theme.MUTED);
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setBorder(new EmptyBorder(0, 0, 6, 0));
        return l;
    }
    private JLabel muted(String t) { JLabel l = new JLabel(t); l.setForeground(Theme.MUTED); return l; }
    private JLabel bold(String t) { JLabel l = new JLabel(t); l.setFont(Theme.font(Font.BOLD, 14)); return l; }
    private JPanel line(JComponent left, JComponent right) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(left, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }
    private <T extends JComponent> T fixed(T c, int h) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
        c.setPreferredSize(new Dimension(100, h));
        return c;
    }
}
