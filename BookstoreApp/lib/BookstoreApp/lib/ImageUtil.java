import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.List;

public final class ImageUtil {
    private static final File IMAGE_DIR = new File("images");
    private static final Map<String, ImageIcon> CACHE = new HashMap<>();

    private ImageUtil() { }

    public static ImageIcon forBook(Book b, int w, int h) {
        String path = b.getImagePath();
        String key = (path == null || path.isEmpty() ? "ph:" + b.getTitle() : path) + "|" + w + "x" + h;
        ImageIcon cached = CACHE.get(key);
        if (cached != null) return cached;
        ImageIcon icon = fromPath(path, w, h);
        if (icon == null) icon = new ImageIcon(placeholder(b.getTitle(), w, h));
        CACHE.put(key, icon);
        return icon;
    }

    /** @return the scaled photo, or null if the file is missing or unreadable. */
    public static ImageIcon fromPath(String path, int w, int h) {
        if (path == null || path.isEmpty()) return null;
        try {
            File f = new File(path);
            if (!f.exists()) return null;
            BufferedImage img = ImageIO.read(f);
            return img == null ? null : new ImageIcon(cover(img, w, h));
        } catch (IOException e) {
            return null;
        }
    }

     public static String importImage(File src) throws IOException {
        IMAGE_DIR.mkdirs();
        String name = System.currentTimeMillis() + "_" + src.getName().replaceAll("[^A-Za-z0-9._-]", "_");
        File dest = new File(IMAGE_DIR, name);
        Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return dest.getPath();
    }

    private static BufferedImage cover(BufferedImage src, int w, int h) {
        double scale = Math.max((double) w / src.getWidth(), (double) h / src.getHeight());
        int sw = (int) Math.round(src.getWidth() * scale), sh = (int) Math.round(src.getHeight() * scale);
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, (w - sw) / 2, (h - sh) / 2, sw, sh, null);
        g.dispose();
        return out;
    }

    private static BufferedImage placeholder(String title, int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Color[][] covers = {
            {new Color(0x8E2C3A), new Color(0x5A1824)},   // burgundy
            {new Color(0x2F5D50), new Color(0x1B3A31)},   // forest green
            {new Color(0x2E4A6B), new Color(0x1B2D45)},   // navy
            {new Color(0xA8742A), new Color(0x6E4A18)},   // ochre
            {new Color(0x6A4A7A), new Color(0x402A4E)},   // plum
            {new Color(0x7B4A2D), new Color(0x4A2B18)},   // leather
        };
        Color[] pick = covers[Math.abs(title.hashCode()) % covers.length];
        g.setPaint(new GradientPaint(0, 0, pick[0], w, h, pick[1]));
        g.fillRect(0, 0, w, h);
        g.setColor(new Color(0, 0, 0, 50));
        int spine = Math.max(6, w / 14);
        g.fillRect(0, 0, spine, h);
        g.setColor(Color.WHITE);
        int size = Math.max(11, w / 9);
        g.setFont(Theme.serif(Font.BOLD, size));
        FontMetrics fm = g.getFontMetrics();
        // shrink the font until the longest word fits on the cover
        while (size > 8 && widest(title, fm) > w - spine - 16) {
            g.setFont(Theme.serif(Font.BOLD, --size));
            fm = g.getFontMetrics();
        }
        List<String> lines = wrap(title, fm, w - spine - 16);
        int y = (h - lines.size() * fm.getHeight()) / 2 + fm.getAscent();
        for (String line : lines) {
            g.drawString(line, spine + (w - spine - fm.stringWidth(line)) / 2, y);
            y += fm.getHeight();
        }
        g.dispose();
        return img;
    }

    private static int widest(String text, FontMetrics fm) {
        int max = 0;
        for (String word : text.split(" ")) max = Math.max(max, fm.stringWidth(word));
        return max;
    }

    private static List<String> wrap(String text, FontMetrics fm, int maxW) {
        List<String> lines = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String word : text.split(" ")) {
            String test = cur.length() == 0 ? word : cur + " " + word;
            if (fm.stringWidth(test) > maxW && cur.length() > 0) {
                lines.add(cur.toString());
                cur = new StringBuilder(word);
            } else {
                cur = new StringBuilder(test);
            }
        }
        if (cur.length() > 0) lines.add(cur.toString());
        return lines;
    }
}
