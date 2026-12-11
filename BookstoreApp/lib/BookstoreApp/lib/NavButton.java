import javax.swing.*;
import java.awt.*;

public class NavButton extends JButton {
    private boolean selected;

    public NavButton(String text) {
        super(text);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setHorizontalAlignment(SwingConstants.LEFT);
        setFont(Theme.font(Font.PLAIN, 14));
        setMargin(new Insets(0, 26, 0, 10));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setAlignmentX(LEFT_ALIGNMENT);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        setPreferredSize(new Dimension(230, 44));
        setSelectedItem(false);
    }

    public void setSelectedItem(boolean selected) {
        this.selected = selected;
        setForeground(selected ? Color.WHITE : new Color(0xD9C9B4));
        setFont(Theme.font(selected ? Font.BOLD : Font.PLAIN, 14));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        if (selected || getModel().isRollover()) {
            g2.setColor(Theme.SIDEBAR_HOVER);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
        if (selected) {
            g2.setColor(Theme.GOLD);
            g2.fillRect(0, 0, 5, getHeight());
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
