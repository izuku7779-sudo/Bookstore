import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.sql.SQLException;

/** Cashier takes payment when the customer comes to pick up. Creates the official sale and receipt. */
public class PickupDialog extends JDialog {
    private final Reservation res;
    private final ReservationDAO dao;
    private final String cashierName;
    private Sale sale;

    private final Discount[] discounts = Discount.all();
    private final JRadioButton[] radios = new JRadioButton[discounts.length];
    private final JLabel subtotalLabel = new JLabel();
    private final JLabel discountLabel = new JLabel();
    private final JLabel dueLabel = new JLabel();
    private final JLabel changeLabel = new JLabel(" ");
    private final JTextField cashField = new JTextField();
    private Discount selected = discounts[0];

    public PickupDialog(Window owner, Reservation res, String cashierName, ReservationDAO dao) {
        super(owner, "Process pickup", ModalityType.APPLICATION_MODAL);
        this.res = res;
        this.dao = dao;
        this.cashierName = cashierName;

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(new EmptyBorder(18, 22, 16, 22));
        content.setBackground(Color.WHITE);
        setContentPane(content);

        JLabel title = new JLabel("Pickup  -  " + res.getCode());
        title.setFont(Theme.serif(Font.BOLD, 20));
        JLabel sub = new JLabel(res.getCustomerName() + "   |   Pickup date: " + res.getPickupText());
        sub.setForeground(Theme.MUTED);
        JPanel head = new JPanel(new BorderLayout(0, 2));
        head.setOpaque(false);
        head.add(title, BorderLayout.NORTH);
        head.add(sub, BorderLayout.CENTER);
        content.add(head, BorderLayout.NORTH);

        JTextArea items = new JTextArea(res.toDetailText());
        items.setEditable(false);
        items.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        items.setBackground(new Color(0xFFFEFA));
        items.setBorder(new EmptyBorder(8, 10, 8, 10));
        JScrollPane itemScroll = new JScrollPane(items);
        itemScroll.setPreferredSize(new Dimension(440, 195));
        itemScroll.setBorder(new LineBorder(Theme.BORDER, 1, true));

        JPanel pay = new JPanel();
        pay.setOpaque(false);
        pay.setLayout(new BoxLayout(pay, BoxLayout.Y_AXIS));
        JLabel typeCaption = new JLabel("Customer type (check the ID for discounts)");
        typeCaption.setFont(Theme.font(Font.BOLD, 12));
        typeCaption.setForeground(Theme.MUTED);
        typeCaption.setAlignmentX(LEFT_ALIGNMENT);
        JPanel radioBox = new JPanel(new GridLayout(2, 2));
        radioBox.setOpaque(false);
        radioBox.setAlignmentX(LEFT_ALIGNMENT);
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < discounts.length; i++) {
            Discount d = discounts[i];
            radios[i] = new JRadioButton(d.getName());
            radios[i].setOpaque(false);
            radios[i].setFocusPainted(false);
            radios[i].addActionListener(e -> { selected = d; update(); });
            group.add(radios[i]);
            radioBox.add(radios[i]);
        }
        radios[0].setSelected(true);

        dueLabel.setFont(Theme.serif(Font.BOLD, 26));
        dueLabel.setForeground(Theme.ACCENT);
        Theme.styleField(cashField);
        cashField.setFont(Theme.font(Font.BOLD, 15));
        cashField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateChange(); }
            public void removeUpdate(DocumentEvent e) { updateChange(); }
            public void changedUpdate(DocumentEvent e) { updateChange(); }
        });
        cashField.addActionListener(e -> complete());
        StyledButton exact = new StyledButton("Exact amount", StyledButton.Kind.NEUTRAL);
        exact.setFont(Theme.font(Font.PLAIN, 12));
        exact.addActionListener(e -> cashField.setText(String.format("%.2f", due())));
        changeLabel.setFont(Theme.font(Font.BOLD, 13));

        pay.add(typeCaption);
        pay.add(Box.createVerticalStrut(4));
        pay.add(radioBox);
        pay.add(Box.createVerticalStrut(8));
        pay.add(row("Subtotal", subtotalLabel));
        pay.add(row("Discount", discountLabel));
        pay.add(Box.createVerticalStrut(4));
        pay.add(row("Amount due", dueLabel));
        pay.add(Box.createVerticalStrut(8));
        JLabel cashCaption = new JLabel("Cash received");
        cashCaption.setFont(Theme.font(Font.BOLD, 12));
        cashCaption.setForeground(Theme.MUTED);
        cashCaption.setAlignmentX(LEFT_ALIGNMENT);
        pay.add(cashCaption);
        pay.add(Box.createVerticalStrut(4));
        JPanel cashRow = new JPanel(new BorderLayout(8, 0));
        cashRow.setOpaque(false);
        cashRow.setAlignmentX(LEFT_ALIGNMENT);
        cashRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        cashRow.add(cashField, BorderLayout.CENTER);
        cashRow.add(exact, BorderLayout.EAST);
        pay.add(cashRow);
        pay.add(Box.createVerticalStrut(4));
        changeLabel.setAlignmentX(LEFT_ALIGNMENT);
        pay.add(changeLabel);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(itemScroll, BorderLayout.NORTH);
        center.add(pay, BorderLayout.CENTER);
        content.add(center, BorderLayout.CENTER);

        StyledButton complete = new StyledButton("Complete pickup & print receipt", StyledButton.Kind.PRIMARY);
        StyledButton cancel = new StyledButton("Cancel", StyledButton.Kind.NEUTRAL);
        complete.addActionListener(e -> complete());
        cancel.addActionListener(e -> dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        south.setOpaque(false);
        south.add(cancel);
        south.add(complete);
        content.add(south, BorderLayout.SOUTH);

        update();
        pack();
        setLocationRelativeTo(owner);
    }

    private JPanel row(String label, JLabel value) {
        JLabel l = new JLabel(label);
        l.setForeground(Theme.MUTED);
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.add(l, BorderLayout.WEST);
        p.add(value, BorderLayout.EAST);
        return p;
    }

    private double due() {
        double sub = res.getTotal();
        return Math.round((sub - selected.computeAmount(sub)) * 100.0) / 100.0;
    }

    private void update() {
        double sub = res.getTotal();
        double disc = selected.computeAmount(sub);
        subtotalLabel.setText(Theme.peso(sub));
        discountLabel.setText(disc > 0 ? "-" + Theme.peso(disc) : Theme.peso(0));
        discountLabel.setForeground(disc > 0 ? Theme.OK : Theme.TEXT);
        dueLabel.setText(Theme.peso(due()));
        updateChange();
    }

    private void updateChange() {
        String t = cashField.getText().trim().replace(",", "");
        if (t.isEmpty()) { changeLabel.setText(" "); return; }
        try {
            double cash = Double.parseDouble(t);
            if (cash >= due()) {
                changeLabel.setText("Change: " + Theme.peso(cash - due()));
                changeLabel.setForeground(Theme.OK);
            } else {
                changeLabel.setText("Short by " + Theme.peso(due() - cash));
                changeLabel.setForeground(Theme.DANGER);
            }
        } catch (NumberFormatException e) {
            changeLabel.setText("Enter a valid amount");
            changeLabel.setForeground(Theme.DANGER);
        }
    }

    private void complete() {
        double cash;
        try {
            cash = Double.parseDouble(cashField.getText().trim().replace(",", ""));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter the cash received.");
            return;
        }
        if (cash < due()) {
            JOptionPane.showMessageDialog(this, "Cash received is less than the amount due (" + Theme.peso(due()) + ").");
            return;
        }
        try {
            sale = dao.pickup(res.getId(), cashierName, selected, cash);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public Sale getSale() { return sale; }
}
