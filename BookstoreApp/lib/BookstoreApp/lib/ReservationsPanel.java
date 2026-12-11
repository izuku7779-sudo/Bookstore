import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReservationsPanel extends JPanel implements Page {
    private static final String[] FILTERS = {"All", "Reserved", "Ready", "Picked up", "Cancelled"};

    private final ReservationDAO dao = new ReservationDAO();
    private final User staff;
    private final Runnable onChanged;
    private List<Reservation> shown = new ArrayList<>();
    private Reservation current;
    private String filter = "All";
    private final Map<String, PillButton> chips = new LinkedHashMap<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Code", "Customer", "Contact", "Pickup date", "Books", "Est. total", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextArea detail = new JTextArea();
    private final StyledButton ready = new StyledButton("Mark as ready", StyledButton.Kind.NEUTRAL);
    private final StyledButton pickup = new StyledButton("Process pickup & pay", StyledButton.Kind.PRIMARY);
    private final StyledButton cancel = new StyledButton("Cancel reservation", StyledButton.Kind.NEUTRAL);

    public ReservationsPanel(User staff, Runnable onChanged) {
        this.staff = staff;
        this.onChanged = onChanged;
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 20, 28));

        JPanel chipRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chipRow.setOpaque(false);
        for (String f : FILTERS) {
            PillButton chip = new PillButton(f);
            chip.addActionListener(e -> { filter = f; onShow(); });
            chips.put(f, chip);
            chipRow.add(chip);
        }
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JPanel head = Theme.header("Reservations", "Customers reserve online and pick up at the counter. Payment is made at pickup.");
        head.setAlignmentX(LEFT_ALIGNMENT);
        chipRow.setAlignmentX(LEFT_ALIGNMENT);
        top.add(head);
        top.add(Box.createVerticalStrut(12));
        top.add(chipRow);
        add(top, BorderLayout.NORTH);

        Theme.styleTable(table);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                c.setForeground(col == 6 ? MyReservationsPanel.statusColor(shown.get(row)) : Theme.TEXT);
                setHorizontalAlignment(col == 5 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return c;
            }
        });
        int[] widths = {60, 130, 100, 150, 50, 90, 130};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) showSelected(); });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        add(scroll, BorderLayout.CENTER);
        add(buildDetail(), BorderLayout.EAST);
    }

    private JPanel buildDetail() {
        detail.setEditable(false);
        detail.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        detail.setBackground(new Color(0xFFFEFA));
        detail.setBorder(new EmptyBorder(14, 14, 14, 14));
        ready.addActionListener(e -> markReady());
        pickup.addActionListener(e -> processPickup());
        cancel.addActionListener(e -> cancelReservation());
        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 8));
        buttons.setBackground(Color.WHITE);
        buttons.setBorder(new EmptyBorder(10, 14, 14, 14));
        buttons.add(pickup);
        buttons.add(ready);
        buttons.add(cancel);
        JPanel box = new JPanel(new BorderLayout());
        box.setBackground(Color.WHITE);
        box.setBorder(new LineBorder(Theme.BORDER, 1, true));
        box.setPreferredSize(new Dimension(400, 0));
        box.add(new JScrollPane(detail), BorderLayout.CENTER);
        box.add(buttons, BorderLayout.SOUTH);
        return box;
    }

    @Override
    public void onShow() {
        for (Map.Entry<String, PillButton> e : chips.entrySet()) e.getValue().setActive(e.getKey().equals(filter));
        model.setRowCount(0);
        shown = new ArrayList<>();
        current = null;
        detail.setText("Select a reservation to see its details.");
        setButtons(null);
        try {
            for (Reservation r : dao.findAll()) {
                if (!matches(r)) continue;
                shown.add(r);
                model.addRow(new Object[]{r.getCode(), r.getCustomerName(), r.getPhone(), r.getPickupText(),
                        r.getItemCount(), Theme.peso(r.getTotal()), r.getStatusText()});
            }
            if (!shown.isEmpty()) table.setRowSelectionInterval(0, 0);
        } catch (SQLException e) {
            error(e);
        }
    }

    private boolean matches(Reservation r) {
        switch (filter) {
            case "Reserved": return r.getStatus() == ReservationStatus.RESERVED;
            case "Ready": return r.getStatus() == ReservationStatus.READY;
            case "Picked up": return r.getStatus() == ReservationStatus.PICKED_UP;
            case "Cancelled": return r.getStatus() == ReservationStatus.CANCELLED;
            default: return true;
        }
    }

    private void showSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) return;
        current = shown.get(row);
        detail.setText(current.toDetailText());
        detail.setCaretPosition(0);
        setButtons(current);
    }

    private void setButtons(Reservation r) {
        boolean active = r != null && r.getStatus().isActive();
        pickup.setEnabled(active);
        ready.setEnabled(r != null && r.getStatus() == ReservationStatus.RESERVED);
        cancel.setEnabled(active);
    }

    private void markReady() {
        if (current == null) return;
        try { dao.markReady(current.getId()); onShow(); onChanged.run(); } catch (SQLException e) { error(e); }
    }

    private void processPickup() {
        if (current == null) return;
        PickupDialog d = new PickupDialog(SwingUtilities.getWindowAncestor(this), current, staff.getFullName(), dao);
        d.setVisible(true);
        Sale sale = d.getSale();
        if (sale == null) return;
        onShow();
        onChanged.run();
        new ReceiptDialog(SwingUtilities.getWindowAncestor(this), sale).setVisible(true);
    }

    private void cancelReservation() {
        if (current == null) return;
        if (JOptionPane.showConfirmDialog(this, "Cancel reservation " + current.getCode() + "?\nThe books go back in stock.",
                "Cancel reservation", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { dao.cancel(current.getId()); onShow(); onChanged.run(); } catch (SQLException e) { error(e); }
    }

    private void error(Exception e) { JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
}
