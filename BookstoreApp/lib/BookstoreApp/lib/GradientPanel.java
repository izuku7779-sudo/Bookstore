import javax.swing.*;
import java.awt.*;

public class GradientPanel extends JPanel {
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(new GradientPaint(0, 0, Theme.HEADER_LEFT, getWidth(), getHeight(), Theme.HEADER_RIGHT));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
