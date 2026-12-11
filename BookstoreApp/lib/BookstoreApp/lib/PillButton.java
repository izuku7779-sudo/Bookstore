import javax.swing.*;
import java.awt.*;

public class PillButton extends JButton {
    private boolean active;

    public PillButton(String text) {
        super(text);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setFont(Theme.font(Font.PLAIN, 13));
        setMargin(new Insets(6, 18, 6, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setActive(false);
    }

    public void setActive(boolean active) {
        this.active = active;
        setForeground(active ? Color.WHITE : Theme.TEXT);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 1, h = getHeight() - 1;
        g2.setColor(active ? Theme.ACCENT : Color.WHITE);
        g2.fillRoundRect(0, 0, w, h, h, h);
        if (!active) {
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, w, h, h, h);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
