import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class CartItemsPanel extends ScrollPanel {
    private final Cart cart;
    private final Runnable onChanged;
    private final Runnable onBrowse;

    public CartItemsPanel(Cart cart, Runnable onChanged, Runnable onBrowse) {
        this.cart = cart;
        this.onChanged = onChanged;
        this.onBrowse = onBrowse;
        setBackground(Color.WHITE);
    }

    public void refresh() {
        removeAll();
        if (cart.isEmpty()) {
            setLayout(new GridBagLayout());
            JPanel empty = new JPanel();
            empty.setOpaque(false);
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            JLabel msg = new JLabel("Your cart is empty.");
            msg.setFont(Theme.serif(Font.BOLD, 18));
            msg.setAlignmentX(CENTER_ALIGNMENT);
            JLabel sub = new JLabel("Add some books from the shelf first.");
            sub.setForeground(Theme.MUTED);
            sub.setAlignmentX(CENTER_ALIGNMENT);
            StyledButton go = new StyledButton("Browse books", StyledButton.Kind.OUTLINE);
            go.setAlignmentX(CENTER_ALIGNMENT);
            go.addActionListener(e -> onBrowse.run());
            empty.add(msg);
            empty.add(Box.createVerticalStrut(4));
            empty.add(sub);
            empty.add(Box.createVerticalStrut(14));
            empty.add(go);
            add(empty);
        } else {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            for (CartItem ci : cart.getItems()) {
                JPanel row = itemRow(ci);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
                add(row);
            }
            add(Box.createVerticalGlue());
        }
        revalidate();
        repaint();
    }

    private void changed() {
        refresh();
        onChanged.run();
    }

    private JPanel itemRow(CartItem ci) {
        Book b = ci.getBook();
        JPanel row = new JPanel(new BorderLayout(14, 0));
        row.setBackground(Color.WHITE);
        row.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, new Color(0xF0E8DA)), new EmptyBorder(12, 16, 12, 16)));
        row.add(new JLabel(ImageUtil.forBook(b, 48, 66)), BorderLayout.WEST);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(Theme.shorten(b.getTitle(), 36));
        name.setFont(Theme.serif(Font.BOLD, 15));
        JLabel sub = new JLabel(Theme.peso(ci.getUnitPrice()) + " each   |   " + b.getFormat());
        sub.setFont(Theme.font(Font.PLAIN, 12));
        sub.setForeground(Theme.MUTED);
        text.add(Box.createVerticalGlue());
        text.add(name);
        text.add(Box.createVerticalStrut(3));
        text.add(sub);
        text.add(Box.createVerticalGlue());
        row.add(text, BorderLayout.CENTER);

        int id = b.getId();
        StyledButton minus = small("\u2212");
        StyledButton plus = small("+");
        StyledButton remove = small("\u00D7");
        minus.addActionListener(e -> { cart.change(id, -1); changed(); });
        plus.addActionListener(e -> { cart.change(id, 1); changed(); });
        remove.addActionListener(e -> { cart.remove(id); changed(); });
        JLabel qty = new JLabel(String.valueOf(ci.getQuantity()), SwingConstants.CENTER);
        qty.setPreferredSize(new Dimension(34, 28));
        qty.setBorder(new LineBorder(Theme.BORDER, 1, true));
        JLabel total = new JLabel(Theme.peso(ci.getSubtotal()), SwingConstants.RIGHT);
        total.setFont(Theme.font(Font.BOLD, 14));
        total.setPreferredSize(new Dimension(100, 28));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        controls.setOpaque(false);
        controls.add(minus);
        controls.add(qty);
        controls.add(plus);
        controls.add(total);
        controls.add(remove);
        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        right.add(controls);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    private StyledButton small(String text) {
        StyledButton b = new StyledButton(text, StyledButton.Kind.NEUTRAL);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setPreferredSize(new Dimension(30, 28));
        return b;
    }
}
