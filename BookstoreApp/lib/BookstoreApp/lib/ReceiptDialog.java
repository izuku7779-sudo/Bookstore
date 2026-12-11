import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;

public class ReceiptDialog extends JDialog {
    private static final int W = 38;

    public ReceiptDialog(Window owner, Sale sale) {
        super(owner, "Official Receipt", ModalityType.APPLICATION_MODAL);
        JTextArea area = new JTextArea(build(sale));
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBackground(new Color(0xFFFEFA));
        area.setBorder(new EmptyBorder(18, 22, 18, 22));

        StyledButton print = new StyledButton("Print", StyledButton.Kind.PRIMARY);
        StyledButton save = new StyledButton("Save as .txt", StyledButton.Kind.NEUTRAL);
        StyledButton close = new StyledButton("Done", StyledButton.Kind.NEUTRAL);
        print.addActionListener(e -> ReceiptTools.print(this, area));
        save.addActionListener(e -> ReceiptTools.save(this, area.getText(), sale.getId()));
        close.addActionListener(e -> dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        south.setBackground(Color.WHITE);
        south.setBorder(new EmptyBorder(6, 0, 14, 0));
        south.add(print);
        south.add(save);
        south.add(close);
        add(new JScrollPane(area), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    public static String build(Sale s) {
        String dbl = "=".repeat(W), sgl = "-".repeat(W);
        StringBuilder sb = new StringBuilder();
        sb.append(dbl).append("\n");
        sb.append(center("KUWENTO BOOKS")).append("\n");
        sb.append(center("Every story has a home")).append("\n");
        sb.append(dbl).append("\n");
        sb.append(" OR No.    : ").append(String.format("%04d", s.getId())).append("\n");
        sb.append(" Date      : ").append(new SimpleDateFormat("MMM dd, yyyy  hh:mm a").format(s.getDate())).append("\n");
        sb.append(" Served by : ").append(s.getCashier()).append("\n");
        sb.append(sgl).append("\n");
        for (SaleLine l : s.getLines()) {
            sb.append(String.format(" %d x %s%n", l.getQuantity(), Theme.shorten(l.getTitle(), 28)));
            sb.append(String.format("%-" + (W - 13) + "s%12s%n", "      @ " + money(l.getUnitPrice()), money(l.getAmount())));
        }
        sb.append(sgl).append("\n");
        if (s.getDiscountAmount() > 0) {
            sb.append(row("Subtotal", money(s.getSubtotal())));
            sb.append(row(Theme.shorten(s.getDiscountName(), 24), "-" + money(s.getDiscountAmount())));
        }
        sb.append(row("AMOUNT DUE", money(s.getTotal())));
        sb.append(row("Cash", money(s.getCash())));
        sb.append(row("Change", money(s.getChange())));
        sb.append(dbl).append("\n");
        sb.append(center("Salamat po! Balik kayo ulit.")).append("\n");
        return sb.toString();
    }

    private static String row(String label, String value) {
        return String.format(" %-" + (W - 14) + "s%12s%n", label, value);
    }

    private static String money(double v) { return String.format("%,.2f", v); }

    private static String center(String s) {
        return " ".repeat(Math.max(0, (W - s.length()) / 2)) + s;
    }
}
