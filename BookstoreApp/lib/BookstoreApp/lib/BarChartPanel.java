import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Simple horizontal bar chart of the best-selling books. */
public class BarChartPanel extends JPanel {
    private List<ItemSales> data = new ArrayList<>();

    public BarChartPanel() { setBackground(Color.WHITE); }

    public void setData(List<ItemSales> items) {
        data = items.size() > 5 ? items.subList(0, 5) : items;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (data.isEmpty()) {
            g2.setFont(Theme.font(Font.PLAIN, 13));
            g2.setColor(Theme.MUTED);
            String msg = "No sales to chart";
            g2.drawString(msg, (getWidth() - g2.getFontMetrics().stringWidth(msg)) / 2, getHeight() / 2);
            g2.dispose();
            return;
        }
        int max = 1;
        for (ItemSales i : data) max = Math.max(max, i.getQuantity());
        int pad = 18, barMax = getWidth() - pad * 2 - 70, y = pad;
        for (ItemSales i : data) {
            g2.setFont(Theme.font(Font.PLAIN, 12));
            g2.setColor(Theme.TEXT);
            g2.drawString(Theme.shorten(i.getTitle(), 32), pad, y + 12);
            int w = Math.max(6, (int) ((double) barMax * i.getQuantity() / max));
            g2.setPaint(new GradientPaint(pad, 0, Theme.GOLD, pad + w, 0, Theme.ACCENT));
            g2.fillRoundRect(pad, y + 20, w, 16, 8, 8);
            g2.setFont(Theme.font(Font.BOLD, 12));
            g2.setColor(Theme.ACCENT);
            g2.drawString(i.getQuantity() + " sold", pad + w + 8, y + 33);
            y += 52;
        }
        g2.dispose();
    }
}
