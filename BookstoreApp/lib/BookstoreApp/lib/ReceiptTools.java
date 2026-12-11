import javax.swing.*;
import java.awt.Component;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public final class ReceiptTools {
    private ReceiptTools() { }

    public static void print(Component parent, JTextArea area) {
        try {
            area.print();      // opens the normal print dialog
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(parent, "Could not print: " + ex.getMessage());
        }
    }

    public static void save(Component parent, String text, int receiptNo) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("receipt_" + String.format("%04d", receiptNo) + ".txt"));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;
        try {
            Files.write(fc.getSelectedFile().toPath(), text.getBytes(StandardCharsets.UTF_8));
            JOptionPane.showMessageDialog(parent, "Receipt saved.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "Could not save: " + ex.getMessage());
        }
    }
}
