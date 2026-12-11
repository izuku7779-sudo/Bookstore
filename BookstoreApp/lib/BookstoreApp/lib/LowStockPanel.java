import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/** Books that are almost sold out. */
public class LowStockPanel extends JPanel implements Page {
    private final BookDAO dao;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Code", "Title", "Category", "Format", "Copies left"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JLabel summary = new JLabel(" ");

    public LowStockPanel(BookDAO dao) {
        this.dao = dao;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 20, 28));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Theme.header("Low Stock", "Books with " + Book.LOW_STOCK_LEVEL
                + " or fewer copies left. An admin can restock them in Manage Books."), BorderLayout.WEST);
        summary.setFont(Theme.font(Font.BOLD, 13));
        summary.setForeground(Theme.DANGER);
        head.add(summary, BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        JTable table = new JTable(model);
        Theme.styleTable(table);
        DefaultTableCellRenderer red = new DefaultTableCellRenderer();
        red.setForeground(Theme.DANGER);
        table.setDefaultRenderer(Object.class, red);
        table.setDefaultRenderer(Integer.class, red);
        table.getColumnModel().getColumn(1).setPreferredWidth(260);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        add(scroll, BorderLayout.CENTER);
    }

    @Override
    public void onShow() {
        model.setRowCount(0);
        try {
            java.util.List<Book> books = dao.findLowStock(Book.LOW_STOCK_LEVEL);
            for (Book b : books) {
                model.addRow(new Object[]{b.getCode(), b.getTitle(), b.getCategory(), b.getFormat(), b.getStock()});
            }
            summary.setText(books.isEmpty() ? "All books are well stocked" : books.size() + " need restocking");
            summary.setForeground(books.isEmpty() ? Theme.OK : Theme.DANGER);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
