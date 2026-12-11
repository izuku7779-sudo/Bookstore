import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class SlipDialog extends JDialog {

    public SlipDialog(Window owner, Reservation r, String heading) {
        super(owner, "Reservation Slip", ModalityType.APPLICATION_MODAL);
        JLabel head = new JLabel(heading);
        head.setFont(Theme.serif(Font.BOLD, 16));
        head.setForeground(Theme.OK);
        head.setBorder(new EmptyBorder(14, 22, 0, 22));

        JTextArea area = new JTextArea(ReservationSlip.build(r));
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setBackground(new Color(0xFFFEFA));
        area.setBorder(new EmptyBorder(14, 22, 14, 22));

        StyledButton print = new StyledButton("Print", StyledButton.Kind.PRIMARY);
        StyledButton save = new StyledButton("Save as .txt", StyledButton.Kind.NEUTRAL);
        StyledButton done = new StyledButton("Done", StyledButton.Kind.NEUTRAL);
        print.addActionListener(e -> ReceiptTools.print(this, area));
        save.addActionListener(e -> ReceiptTools.save(this, area.getText(), r.getId()));
        done.addActionListener(e -> dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        south.setBackground(Color.WHITE);
        south.setBorder(new EmptyBorder(6, 0, 14, 0));
        south.add(print);
        south.add(save);
        south.add(done);
        add(head, BorderLayout.NORTH);
        add(new JScrollPane(area), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }
}
