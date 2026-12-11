import javax.swing.*;
import java.awt.*;

public class ScrollPanel extends JPanel implements Scrollable {
    public ScrollPanel() { setBackground(Theme.BACKGROUND); }
    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 20; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() {
         return getParent() instanceof JViewport && getParent().getHeight() > getPreferredSize().height;
    }
}
