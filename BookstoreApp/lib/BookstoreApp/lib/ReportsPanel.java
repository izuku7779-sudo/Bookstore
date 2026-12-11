import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ReportsPanel extends JPanel implements Page {
    private final SaleDAO dao = new SaleDAO();
    private LocalDate date = LocalDate.now();

    private final JLabel dateLabel = new JLabel();
    private final JLabel netSales = valueLabel();
    private final JLabel receipts = valueLabel();
    private final JLabel itemsSold = valueLabel();
    private final JLabel discounts = valueLabel();
    private final JLabel bestLabel = new JLabel();
    private final BarChartPanel chart = new BarChartPanel();
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"#", "Book", "Sold", "Sales"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final StyledButton next = new StyledButton(">", StyledButton.Kind.NEUTRAL);

    public ReportsPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 20, 28));

        StyledButton prev = new StyledButton("<", StyledButton.Kind.NEUTRAL);
        StyledButton today = new StyledButton("Today", StyledButton.Kind.NEUTRAL);
        prev.addActionListener(e -> { date = date.minusDays(1); refresh(); });
        next.addActionListener(e -> { date = date.plusDays(1); refresh(); });
        today.addActionListener(e -> { date = LocalDate.now(); refresh(); });
        dateLabel.setFont(Theme.font(Font.BOLD, 13));
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        nav.setOpaque(false);
        nav.add(prev);
        nav.add(dateLabel);
        nav.add(next);
        nav.add(today);
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Theme.header("Daily Sales Report", "How the store did on the selected day."), BorderLayout.WEST);
        head.add(nav, BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.add(statCard("Total sales", netSales));
        stats.add(statCard("Receipts", receipts));
        stats.add(statCard("Books sold", itemsSold));
        stats.add(statCard("Discounts given", discounts));

        bestLabel.setFont(Theme.serif(Font.BOLD, 15));
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(Theme.SOFT);
        banner.setBorder(new CompoundBorder(new MatteBorder(0, 5, 0, 0, Theme.GOLD), new EmptyBorder(12, 14, 12, 14)));
        banner.add(bestLabel, BorderLayout.CENTER);

        JPanel upper = new JPanel(new BorderLayout(0, 12));
        upper.setOpaque(false);
        upper.add(stats, BorderLayout.NORTH);
        upper.add(banner, BorderLayout.CENTER);

        JTable table = new JTable(model);
        Theme.styleTable(table);
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(2).setCellRenderer(right);
        table.getColumnModel().getColumn(3).setCellRenderer(right);
        table.getColumnModel().getColumn(0).setPreferredWidth(30);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        JScrollPane chartBox = new JScrollPane(chart);
        chartBox.setBorder(new LineBorder(Theme.BORDER, 1, true));

        JPanel lower = new JPanel(new GridLayout(1, 2, 14, 0));
        lower.setOpaque(false);
        lower.add(titled("Top selling books", tableScroll));
        lower.add(titled("Best sellers chart", chartBox));

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(upper, BorderLayout.NORTH);
        center.add(lower, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    @Override public void onShow() { refresh(); }

    private void refresh() {
        dateLabel.setText(date.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")));
        next.setEnabled(date.isBefore(LocalDate.now()));
        model.setRowCount(0);
        try {
            DailyReport r = dao.dailyReport(date.toString());
            netSales.setText(Theme.peso(r.getNetSales()));
            receipts.setText(String.valueOf(r.getReceipts()));
            itemsSold.setText(String.valueOf(r.getItemsSold()));
            discounts.setText(Theme.peso(r.getDiscounts()));
            ItemSales best = r.getBestSeller();
            bestLabel.setText(best == null ? "No sales were recorded on this date."
                    : "Best-selling book: " + best.getTitle() + "  (" + best.getQuantity() + " sold)");
            int rank = 1;
            for (ItemSales i : r.getTopItems()) {
                model.addRow(new Object[]{rank++, i.getTitle(), i.getQuantity(), Theme.peso(i.getRevenue())});
            }
            chart.setData(r.getTopItems());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static JPanel titled(String title, JComponent body) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        JLabel l = new JLabel(title);
        l.setFont(Theme.serif(Font.BOLD, 15));
        p.add(l, BorderLayout.NORTH);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    private static JLabel valueLabel() {
        JLabel l = new JLabel("0");
        l.setFont(Theme.serif(Font.BOLD, 24));
        l.setForeground(Theme.ACCENT);
        return l;
    }

    private static JPanel statCard(String caption, JLabel value) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(new LineBorder(Theme.BORDER, 1, true), new EmptyBorder(12, 14, 12, 14)));
        JLabel c = new JLabel(caption);
        c.setForeground(Theme.MUTED);
        c.setFont(Theme.font(Font.PLAIN, 12));
        p.add(c, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }
}
