import javax.swing.*;
import java.sql.SQLException;

public class Index {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.applyDefaults();
            try {
                Database.init();
                new LandingFrame().setVisible(true);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                        "Could not open the database. Is the sqlite-jdbc jar in the lib folder?\n" + e.getMessage(),
                        "Database error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
