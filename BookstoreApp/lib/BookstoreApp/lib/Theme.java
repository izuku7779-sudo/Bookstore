import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.util.Enumeration;

public final class Theme {
    public static final Color ACCENT = new Color(0x7B4A2D);          // leather brown
    public static final Color ACCENT_DARK = new Color(0x5E3720);
    public static final Color HEADER_LEFT = new Color(0x6B4028);
    public static final Color HEADER_RIGHT = new Color(0x3B2417);
    public static final Color GOLD = new Color(0xC9A24B);
    public static final Color SOFT = new Color(0xF1E7D6);            // light parchment tint
    public static final Color BACKGROUND = new Color(0xFAF5EC);      // cream paper
    public static final Color BORDER = new Color(0xE4D8C3);
    public static final Color MUTED = new Color(0x7D6B5A);
    public static final Color TEXT = new Color(0x2B2118);
    public static final Color DANGER = new Color(0xC62828);       // red for low stock / errors
    public static final Color OK = new Color(0x2E7D32);
    public static final String PESO = "\u20B1";

    public static final Color SIDEBAR = new Color(0x2F1D12);
    public static final Color SIDEBAR_HOVER = new Color(0x432A1A);

    private Theme() { }

    public static Font serif(int style, int size) { return new Font("Georgia", style, size); }

    /** Page title + subtitle used at the top of every page. */
    public static JPanel header(String title, String subtitle) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(serif(Font.BOLD, 26));
        t.setForeground(TEXT);
        JLabel s = new JLabel(subtitle);
        s.setFont(font(Font.PLAIN, 13));
        s.setForeground(MUTED);
        p.add(t);
        p.add(Box.createVerticalStrut(2));
        p.add(s);
        return p;
    }

    public static void styleTable(JTable t) {
        t.setRowHeight(32);
        t.setFillsViewportHeight(true);
        t.setShowVerticalLines(false);
        t.setGridColor(BORDER);
        t.setSelectionBackground(SOFT);
        t.setSelectionForeground(TEXT);
        t.getTableHeader().setFont(font(Font.BOLD, 12));
        t.getTableHeader().setBackground(SOFT);
        t.getTableHeader().setForeground(TEXT);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    public static Font font(int style, int size) { return new Font("Segoe UI", style, size); }

    public static String peso(double v) { return PESO + String.format("%,.2f", v); }

    public static void applyDefaults() {
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            if (UIManager.get(key) instanceof FontUIResource) {
                UIManager.put(key, new FontUIResource(font(Font.PLAIN, 13)));
            }
        }
    }

    public static void styleField(JTextField f) {
        f.setFont(font(Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true), new EmptyBorder(8, 10, 8, 10)));
    }

    public static String shorten(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "\u2026";
    }
}
