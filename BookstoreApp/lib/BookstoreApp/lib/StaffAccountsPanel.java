import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StaffAccountsPanel extends JPanel implements Page {
    private final User admin;
    private final UserDAO dao = new UserDAO();
    private List<User> staff = new ArrayList<>();
    private User editing;      // null = adding a new cashier

    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Username", "Full name", "Role"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JLabel formTitle = new JLabel("Add a new cashier");
    private final JTextField nameField = new JTextField();
    private final JTextField userField = new JTextField();
    private final JPasswordField passField = new JPasswordField();
    private final JPasswordField confirmField = new JPasswordField();
    private final JLabel passHint = new JLabel(" ");
    private final StyledButton delete = new StyledButton("Remove", StyledButton.Kind.NEUTRAL);

    public StaffAccountsPanel(User admin) {
        this.admin = admin;
        setLayout(new BorderLayout(18, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 20, 28));
        add(Theme.header("Staff Accounts", "When a cashier changes, rename the account here or add a new cashier."), BorderLayout.NORTH);

        Theme.styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) load(staff.get(table.getSelectedRow()));
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        add(scroll, BorderLayout.CENTER);
        add(buildForm(), BorderLayout.EAST);
    }

    private JPanel buildForm() {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new CompoundBorder(new LineBorder(Theme.BORDER, 1, true), new EmptyBorder(20, 22, 20, 22)));
        card.setPreferredSize(new Dimension(380, 0));

        formTitle.setFont(Theme.serif(Font.BOLD, 18));
        formTitle.setAlignmentX(LEFT_ALIGNMENT);
        card.add(formTitle);
        card.add(Box.createVerticalStrut(14));
        for (JTextField f : new JTextField[]{nameField, userField, passField, confirmField}) Theme.styleField(f);
        add(card, "Full name (shown on receipts)", nameField);
        add(card, "Username", userField);
        passHint.setFont(Theme.font(Font.PLAIN, 11));
        passHint.setForeground(Theme.MUTED);
        passHint.setAlignmentX(LEFT_ALIGNMENT);
        add(card, "Password", passField);
        add(card, "Confirm password", confirmField);
        card.add(passHint);
        card.add(Box.createVerticalGlue());

        StyledButton save = new StyledButton("Save", StyledButton.Kind.PRIMARY);
        StyledButton fresh = new StyledButton("New cashier", StyledButton.Kind.NEUTRAL);
        save.addActionListener(e -> save());
        fresh.addActionListener(e -> clearForm());
        delete.addActionListener(e -> remove());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(LEFT_ALIGNMENT);
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        buttons.add(save);
        buttons.add(fresh);
        buttons.add(delete);
        card.add(buttons);
        return card;
    }

    private void add(JPanel card, String label, JTextField field) {
        JLabel l = new JLabel(label);
        l.setFont(Theme.font(Font.PLAIN, 12));
        l.setAlignmentX(LEFT_ALIGNMENT);
        field.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        card.add(l);
        card.add(Box.createVerticalStrut(4));
        card.add(field);
        card.add(Box.createVerticalStrut(10));
    }

    @Override
    public void onShow() {
        reload();
        clearForm();
    }

    private void reload() {
        model.setRowCount(0);
        try {
            staff = dao.findStaff();
            for (User u : staff) model.addRow(new Object[]{u.getUsername(), u.getFullName(), u.getRoleLabel()});
        } catch (SQLException e) {
            error(e);
        }
    }

    private void load(User u) {
        editing = u;
        formTitle.setText("Edit  " + u.getUsername());
        nameField.setText(u.getFullName());
        userField.setText(u.getUsername());
        userField.setEditable(false);
        passField.setText("");
        confirmField.setText("");
        passHint.setText("Leave the password empty to keep the current one.");
        delete.setEnabled(!u.isAdmin() && !u.getUsername().equals(admin.getUsername()));
    }

    private void clearForm() {
        editing = null;
        table.clearSelection();
        formTitle.setText("Add a new cashier");
        nameField.setText("");
        userField.setText("");
        userField.setEditable(true);
        passField.setText("");
        confirmField.setText("");
        passHint.setText("New accounts need a password of at least 6 characters.");
        delete.setEnabled(false);
    }

    private void save() {
        String name = nameField.getText().trim();
        String pass = new String(passField.getPassword());
        String error = Validator.name(name);
        boolean wantsPassword = editing == null || !pass.isEmpty();
        if (error == null && wantsPassword) {
            error = Validator.password(pass);
            if (error == null && !pass.equals(new String(confirmField.getPassword()))) error = "Passwords do not match.";
        }
        try {
            if (error == null && editing == null) {
                String username = userField.getText().trim().toLowerCase();
                error = Validator.username(username);
                if (error == null && dao.exists(username)) error = "That username is already taken.";
                if (error == null) dao.create(username, pass, name, User.CASHIER);
            } else if (error == null) {
                dao.updateProfile(editing.getUsername(), name, editing.getPhone(), editing.getEmail());
                if (!pass.isEmpty()) dao.setPassword(editing.getUsername(), pass);
            }
            if (error != null) { JOptionPane.showMessageDialog(this, error); return; }
            boolean self = editing != null && editing.getUsername().equals(admin.getUsername());
            reload();
            clearForm();
            JOptionPane.showMessageDialog(this, self ? "Saved. Your new name shows after you sign in again." : "Saved.");
        } catch (SQLException e) {
            error(e);
        }
    }

    private void remove() {
        if (editing == null || editing.isAdmin()) return;
        if (JOptionPane.showConfirmDialog(this, "Remove the account of " + editing.getFullName() + "?\n"
                + "Past receipts keep their name.", "Remove account", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { dao.delete(editing.getUsername()); reload(); clearForm(); } catch (SQLException e) { error(e); }
    }

    private void error(Exception e) { JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
}
