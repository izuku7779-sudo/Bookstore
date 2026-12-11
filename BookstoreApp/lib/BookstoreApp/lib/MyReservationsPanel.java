import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MyReservationsPanel extends JPanel implements Page {
    private final User user;
    private final ReservationDAO dao;
    private final Runnable onChanged;
    private List<Reservation> mine = new ArrayList<>();
    private Reservation current;

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Code", "Pickup date", "Books", "Est. total", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextArea slip = new JTextArea();
    private final JLabel message = new JLabel(" ");
    private final StyledButton cancel = new StyledButton("Cancel reservation", StyledButton.Kind.NEUTRAL);

    public MyReservationsPanel(User user, ReservationDAO dao, Runnable onChanged) {
        this.user = user;
        this.dao = dao;
        this.onChanged = onChanged;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 20, 28));
        add(Theme.header("My Reservations", "Show your slip to the cashier at the store. Payment is made at pickup."), BorderLayout.NORTH);

        Theme.styleTable(table);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                Reservation r = mine.get(row);
                c.setForeground(col == 4 ? statusColor(r) : Theme.TEXT);
                setHorizontalAlignment(col == 3 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return c;
            }
        });
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) showSelected(); });
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        add(tableScroll, BorderLayout.CENTER);
        add(buildPreview(), BorderLayout.EAST);
    }

    static Color statusColor(Reservation r) {
        if (r.isOverdue() || r.getStatus() == ReservationStatus.CANCELLED) return Theme.DANGER;
        if (r.getStatus() == ReservationStatus.READY) return Theme.OK;
        if (r.getStatus() == ReservationStatus.PICKED_UP) return Theme.MUTED;
        return Theme.ACCENT;
    }

    private JPanel buildPreview() {
        slip.setEditable(false);
        slip.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        slip.setBackground(new Color(0xFFFEFA));
        slip.setBorder(new EmptyBorder(12, 12, 12, 12));
        message.setBorder(new EmptyBorder(10, 14, 6, 14));
        message.setFont(Theme.font(Font.BOLD, 12));

        StyledButton print = new StyledButton("Print slip", StyledButton.Kind.PRIMARY);
        StyledButton save = new StyledButton("Save as .txt", StyledButton.Kind.NEUTRAL);
        print.addActionListener(e -> { if (current != null) ReceiptTools.print(this, slip); });
        save.addActionListener(e -> { if (current != null) ReceiptTools.save(this, slip.getText(), current.getId()); });
        cancel.addActionListener(e -> cancelReservation());
        cancel.setEnabled(false);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        buttons.setBackground(Color.WHITE);
        buttons.add(print);
        buttons.add(save);
        buttons.add(cancel);

        JPanel box = new JPanel(new BorderLayout());
        box.setBackground(Color.WHITE);
        box.setBorder(new LineBorder(Theme.BORDER, 1, true));
        box.setPreferredSize(new Dimension(430, 0));
        box.add(message, BorderLayout.NORTH);
        box.add(new JScrollPane(slip), BorderLayout.CENTER);
        box.add(buttons, BorderLayout.SOUTH);
        return box;
    }

    @Override
    public void onShow() {
        model.setRowCount(0);
        current = null;
        slip.setText("You have no reservations yet.\nBrowse the books and tap Reserve.");
        message.setText(" ");
        cancel.setEnabled(false);
        try {
            mine = dao.findByCustomer(user.getUsername());
            for (Reservation r : mine) {
                model.addRow(new Object[]{r.getCode(), r.getPickupText(), r.getItemCount(),
                        Theme.peso(r.getTotal()), r.getStatusText()});
            }
            if (!mine.isEmpty()) table.setRowSelectionInterval(0, 0);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= mine.size()) return;
        current = mine.get(row);
        slip.setText(ReservationSlip.build(current));
        slip.setCaretPosition(0);
        message.setText("<html><div style='width:330px'>" + current.getCustomerMessage() + "</div></html>");
        message.setForeground(statusColor(current));
        cancel.setEnabled(current.getStatus().isActive());
    }

    private void cancelReservation() {
        if (current == null) return;
        if (JOptionPane.showConfirmDialog(this, "Cancel reservation " + current.getCode() + "?\nThe books go back on the shelf.",
                "Cancel reservation", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            dao.cancel(current.getId());
            onShow();
            onChanged.run();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
