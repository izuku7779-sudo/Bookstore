import javax.swing.*;
import java.awt.*;

public class BrandPanel extends JPanel {
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, new Color(0x432A1A), 0, getHeight(), Theme.SIDEBAR));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(Theme.GOLD);
        g2.setFont(Theme.font(Font.BOLD, 12));
        g2.drawString("O N L I N E   R E S E R V A T I O N", 44, 70);
        g2.setColor(Color.WHITE);
        g2.setFont(Theme.serif(Font.BOLD, 40));
        g2.drawString("Kuwento", 44, 118);
        g2.drawString("Books", 44, 164);
        g2.setColor(new Color(0xD9C9B4));
        g2.setFont(Theme.serif(Font.ITALIC, 15));
        g2.drawString("Every story has a home.", 44, 198);
        ShelfArt.paint(g2, 24, getHeight() - 46, getWidth() - 48);
        g2.dispose();
    }
}
