import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.function.Consumer;


public class CheckoutPanel extends JPanel implements Page {
    private final Cart cart;
    private final SaleDAO saleDao = new SaleDAO();
    private final User user;
    private final Runnable onCartChanged;
    private final Runnable onBrowse;
    private final Consumer<Sale> onSold;

    private final CartItemsPanel itemsPanel;
    private final Discount[] discounts = Discount.all();
    private final JRadioButton[] radios = new JRadioButton[discounts.length];
    private final JLabel subtotalLabel = new JLabel();
    private final JLabel discountLabel = new JLabel();
    private final JLabel dueLabel = new JLabel();
    private final JLabel changeLabel = new JLabel(" ");
    private final JTextField cashField = new JTextField();

    public CheckoutPanel(Cart cart, User user, Runnable onCartChanged, Runnable onBrowse, Consumer<Sale> onSold) {
        this.cart = cart;
        this.user = user;
        this.onCartChanged = onCartChanged;
        this.onBrowse = onBrowse;
        this.onSold = onSold;
        this.itemsPanel = new CartItemsPanel(cart, () -> { updateTotals(); onCartChanged.run(); }, onBrowse);
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 20, 28));

        StyledButton clear = new StyledButton("Empty cart", StyledButton.Kind.NEUTRAL);
        clear.addActionListener(e -> { cart.clear(); resetPayment(); onShow(); onCartChanged.run(); });
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Theme.header("Checkout", "Review the books, choose the customer type, then take payment."), BorderLayout.WEST);
        head.add(clear, BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(itemsPanel, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        add(scroll, BorderLayout.CENTER);
        add(buildPaymentCard(), BorderLayout.EAST);
    }

    private JPanel buildPaymentCard() {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new CompoundBorder(new LineBorder(Theme.BORDER, 1, true), new EmptyBorder(18, 20, 18, 20)));
        card.setPreferredSize(new Dimension(370, 0));

        card.add(caption("Customer type"));
        ButtonGroup group = new ButtonGroup();
        JPanel radioBox = new JPanel(new GridLayout(0, 1, 0, 0));
        radioBox.setOpaque(false);
        for (int i = 0; i < discounts.length; i++) {
            Discount d = discounts[i];
            radios[i] = new JRadioButton(d.getName());
            radios[i].setOpaque(false);
            radios[i].setFocusPainted(false);
            radios[i].addActionListener(e -> { cart.setDiscount(d); updateTotals(); });
            group.add(radios[i]);
            radioBox.add(radios[i]);
        }
        radios[0].setSelected(true);
        card.add(fixed(radioBox, 4 * 26));
        card.add(Box.createVerticalStrut(12));
        card.add(divider());
        card.add(Box.createVerticalStrut(12));

        subtotalLabel.setFont(Theme.font(Font.PLAIN, 13));
        discountLabel.setFont(Theme.font(Font.PLAIN, 13));
        dueLabel.setFont(Theme.serif(Font.BOLD, 28));
        dueLabel.setForeground(Theme.ACCENT);
        card.add(fixed(line(muted("Subtotal"), subtotalLabel), 22));
        card.add(fixed(line(muted("Discount"), discountLabel), 22));
        card.add(Box.createVerticalStrut(8));
        card.add(fixed(line(boldLabel("Amount due"), dueLabel), 42));
        card.add(Box.createVerticalStrut(12));
        card.add(divider());
        card.add(Box.createVerticalStrut(12));

        card.add(caption("Cash received"));
        Theme.styleField(cashField);
        cashField.setFont(Theme.font(Font.BOLD, 16));
        cashField.addActionListener(e -> completeSale());
        cashField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateChange(); }
            public void removeUpdate(DocumentEvent e) { updateChange(); }
            public void changedUpdate(DocumentEvent e) { updateChange(); }
        });
        card.add(fixed(cashField, 44));
        card.add(Box.createVerticalStrut(8));
        JPanel chips = new JPanel(new GridLayout(1, 4, 6, 0));
        chips.setOpaque(false);
        StyledButton exact = chip("Exact");
        exact.addActionListener(e -> addCashAmount(BigDecimal.valueOf(cart.getTotal())));
        chips.add(exact);
        for (int amount : new int[]{100, 500, 1000}) {
            StyledButton c = chip(String.format("%,d", amount));
            c.addActionListener(e -> addCashAmount(BigDecimal.valueOf(amount)));
            chips.add(c);
        }
        card.add(fixed(chips, 32));
        card.add(Box.createVerticalStrut(8));
        changeLabel.setFont(Theme.font(Font.BOLD, 14));
        card.add(fixed(changeLabel, 24));
        card.add(Box.createVerticalGlue());

        StyledButton pay = new StyledButton("Complete Sale", StyledButton.Kind.PRIMARY);
        pay.setFont(Theme.font(Font.BOLD, 16));
        pay.addActionListener(e -> completeSale());
        card.add(fixed(pay, 50));
        return card;
    }

    @Override
    public void onShow() {
        itemsPanel.refresh();
        for (int i = 0; i < discounts.length; i++) {
            if (discounts[i].getName().equals(cart.getDiscount().getName())) radios[i].setSelected(true);
        }
        updateTotals();
    }

    private void updateTotals() {
        subtotalLabel.setText(Theme.peso(cart.getSubtotal()));
        double disc = cart.getDiscountAmount();
        discountLabel.setText(disc > 0 ? "-" + Theme.peso(disc) : Theme.peso(0));
        discountLabel.setForeground(disc > 0 ? Theme.OK : Theme.TEXT);
        dueLabel.setText(Theme.peso(cart.getTotal()));
        updateChange();
    }

    private void updateChange() {
        String text = cashField.getText().trim().replace(",", "");
        if (text.isEmpty() || cart.isEmpty()) { changeLabel.setText(" "); return; }
        try {
            double cash = Double.parseDouble(text);
            double total = cart.getTotal();
            if (cash >= total) {
                changeLabel.setText("Change: " + Theme.peso(cash - total));
                changeLabel.setForeground(Theme.OK);
            } else {
                changeLabel.setText("Short by " + Theme.peso(total - cash));
                changeLabel.setForeground(Theme.DANGER);
            }
        } catch (NumberFormatException e) {
            changeLabel.setText("Enter a valid amount");
            changeLabel.setForeground(Theme.DANGER);
        }
    }

    private void addCashAmount(BigDecimal amount) {
        String text = cashField.getText().trim().replace(",", "");
        try {
            BigDecimal current = text.isEmpty() ? BigDecimal.ZERO : new BigDecimal(text);
            cashField.setText(current.add(amount).setScale(2, RoundingMode.HALF_UP).toPlainString());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please correct the cash amount before adding a bill.");
            cashField.requestFocusInWindow();
        }
    }

    private void resetPayment() {
        cashField.setText("");
        radios[0].setSelected(true);
    }

    private void completeSale() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty.");
            return;
        }
        double total = cart.getTotal();
        double cash;
        try {
            cash = Double.parseDouble(cashField.getText().trim().replace(",", ""));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter the cash received.");
            return;
        }
        if (cash < total) {
            JOptionPane.showMessageDialog(this, "Cash received is less than the amount due (" + Theme.peso(total) + ").");
            return;
        }
        try {
            Sale sale = saleDao.save(user.getFullName(), cart, cash);
            cart.clear();
            resetPayment();
            onCartChanged.run();
            onSold.accept(sale);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
    private JLabel boldLabel(String t) { JLabel l = new JLabel(t); l.setFont(Theme.font(Font.BOLD, 14)); return l; }
    private JComponent divider() {
        JSeparator s = new JSeparator();
        s.setForeground(Theme.BORDER);
        s.setAlignmentX(LEFT_ALIGNMENT);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        return s;
    }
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
    private StyledButton chip(String text) {
        StyledButton b = new StyledButton(text, StyledButton.Kind.NEUTRAL);
        b.setFont(Theme.font(Font.PLAIN, 12));
        b.setMargin(new Insets(2, 4, 2, 4));
        return b;
    }
}
