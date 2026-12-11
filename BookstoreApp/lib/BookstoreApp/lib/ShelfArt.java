import java.awt.*;

public final class ShelfArt {
    private static final Color[] SPINES = {
        new Color(0x8E2C3A), new Color(0x2F5D50), new Color(0xC9A24B), new Color(0x2E4A6B),
        new Color(0x6A4A7A), new Color(0xA8742A), new Color(0x8E2C3A), new Color(0x2F5D50)};
    private static final int[] HEIGHTS = {150, 190, 130, 170, 200, 140, 180, 120};

    private ShelfArt() { }

    /** @param x left edge, base = y of the shelf, width = total shelf width */
    public static void paint(Graphics2D g2, int x, int base, int width) {
        int cx = x + 12;
        for (int i = 0; i < SPINES.length; i++) {
            int w = 34 + (i % 3) * 6;
            g2.setColor(SPINES[i]);
            g2.fillRoundRect(cx, base - HEIGHTS[i], w, HEIGHTS[i], 4, 4);
            g2.setColor(new Color(255, 255, 255, 70));
            g2.fillRect(cx + 6, base - HEIGHTS[i] + 14, w - 12, 3);
            g2.fillRect(cx + 6, base - 24, w - 12, 3);
            cx += w + 4;
        }
        g2.setColor(Theme.GOLD);
        g2.fillRect(x, base, width, 8);
    }
}
