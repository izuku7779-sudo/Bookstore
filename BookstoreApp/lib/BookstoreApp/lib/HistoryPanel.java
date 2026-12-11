import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class HistoryPanel extends JPanel implements Page {
    private final SaleDAO dao = new SaleDAO();
    private List<Sale> sales = new ArrayList<>();
    private Sale current;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"OR No.", "Date & time", "Cashier", "Total"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextArea preview = new JTextArea("Select a receipt to preview it here.");
    private final JLabel summary = new JLabel(" ");

    public HistoryPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 20, 28));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Theme.header("Sales History", "Every completed sale. Click one to see its receipt."), BorderLayout.WEST);
        summary.setForeground(Theme.MUTED);
        head.add(summary, BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        Theme.styleTable(table);
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(3).setCellRenderer(right);
        table.getColumnModel().getColumn(0).setPreferredWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(190);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) showSelected(); });
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(new LineBorder(Theme.BORDER, 1, true));

        preview.setEditable(false);
        preview.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        preview.setBackground(new Color(0xFFFEFA));
        preview.setBorder(new EmptyBorder(14, 16, 14, 16));
        StyledButton print = new StyledButton("Print", StyledButton.Kind.PRIMARY);
        StyledButton save = new StyledButton("Save as .txt", StyledButton.Kind.NEUTRAL);
        print.addActionListener(e -> { if (current != null) ReceiptTools.print(this, preview); });
        save.addActionListener(e -> { if (current != null) ReceiptTools.save(this, preview.getText(), current.getId()); });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        buttons.setBackground(Color.WHITE);
        buttons.add(print);
        buttons.add(save);
        JPanel previewBox = new JPanel(new BorderLayout());
        previewBox.setBorder(new LineBorder(Theme.BORDER, 1, true));
        previewBox.add(new JScrollPane(preview), BorderLayout.CENTER);
        previewBox.add(buttons, BorderLayout.SOUTH);
        previewBox.setPreferredSize(new Dimension(380, 0));

        add(tableScroll, BorderLayout.CENTER);
        add(previewBox, BorderLayout.EAST);
    }

    @Override
    public void onShow() {
        model.setRowCount(0);
        current = null;
        preview.setText("Select a receipt to preview it here.");
        try {
            sales = dao.findAll();
            double sum = 0;
            SimpleDateFormat fmt = new SimpleDateFormat("MMM dd, yyyy  hh:mm a");
            for (Sale s : sales) {
                sum += s.getTotal();
                model.addRow(new Object[]{String.format("%04d", s.getId()), fmt.format(s.getDate()),
                        s.getCashier(), Theme.peso(s.getTotal())});
            }
            summary.setText(sales.size() + (sales.size() == 1 ? " receipt" : " receipts") + "   |   " + Theme.peso(sum));
            if (!sales.isEmpty()) table.setRowSelectionInterval(0, 0);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        try {
            current = dao.findById(sales.get(row).getId());
            if (current != null) {
                preview.setText(ReceiptDialog.build(current));
                preview.setCaretPosition(0);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
