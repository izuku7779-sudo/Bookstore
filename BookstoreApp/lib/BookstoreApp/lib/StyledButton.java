import javax.swing.*;
import java.awt.*;

public class StyledButton extends JButton {
    public enum Kind { PRIMARY, OUTLINE, NEUTRAL, GOLD }
    private final Kind kind;

    public StyledButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setFont(Theme.font(Font.BOLD, 13));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(8, 16, 8, 16));
        setForeground(kind == Kind.PRIMARY ? Color.WHITE : kind == Kind.OUTLINE ? Theme.ACCENT : Theme.TEXT);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 1, h = getHeight() - 1;
        boolean pressed = getModel().isArmed();
        if (!isEnabled()) {
            g2.setColor(new Color(0xECE5D8));
            g2.fillRoundRect(0, 0, w, h, 10, 10);
        } else if (kind == Kind.GOLD) {
            g2.setColor(pressed ? new Color(0xB38C38) : Theme.GOLD);
            g2.fillRoundRect(0, 0, w, h, 10, 10);
        } else if (kind == Kind.PRIMARY) {
            g2.setColor(pressed ? Theme.ACCENT_DARK : Theme.ACCENT);
            g2.fillRoundRect(0, 0, w, h, 10, 10);
        } else {
            g2.setColor(pressed ? Theme.SOFT : Color.WHITE);
            g2.fillRoundRect(0, 0, w, h, 10, 10);
            g2.setColor(kind == Kind.OUTLINE ? Theme.ACCENT : Theme.BORDER);
            g2.drawRoundRect(0, 0, w, h, 10, 10);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
