import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

public class RegisterFrame extends JFrame {
    private final JTextField nameField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField userField = new JTextField();
    private final JPasswordField passField = new JPasswordField();
    private final JPasswordField confirmField = new JPasswordField();
    private final JLabel errorLabel = new JLabel(" ");

    public RegisterFrame() {
        super("Kuwento Books - Create account");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 700);
        setResizable(false);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));
        add(new BrandPanel());
        add(buildForm());
    }

    private JPanel buildForm() {
        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(22, 50, 20, 50));

        StyledButton back = new StyledButton("< Back to home", StyledButton.Kind.NEUTRAL);
        back.setFont(Theme.font(Font.PLAIN, 12));
        back.setMargin(new Insets(3, 10, 3, 10));
        back.addActionListener(e -> { dispose(); new LandingFrame().setVisible(true); });
        JLabel title = new JLabel("Create your account");
        title.setFont(Theme.serif(Font.BOLD, 26));
        JLabel sub = new JLabel("Reserve books online and pick them up at the store.");
        sub.setForeground(Theme.MUTED);

        for (JTextField f : new JTextField[]{nameField, phoneField, emailField, userField, passField, confirmField}) {
            Theme.styleField(f);
        }
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setFont(Theme.font(Font.PLAIN, 12));

        StyledButton create = new StyledButton("Create account", StyledButton.Kind.PRIMARY);
        create.setFont(Theme.font(Font.BOLD, 15));
        create.addActionListener(e -> register());
        getRootPane().setDefaultButton(create);
        StyledButton signIn = new StyledButton("Already have an account? Sign in", StyledButton.Kind.OUTLINE);
        signIn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });

        form.add(left(back));
        form.add(Box.createVerticalStrut(14));
        form.add(left(title));
        form.add(Box.createVerticalStrut(3));
        form.add(left(sub));
        form.add(Box.createVerticalStrut(14));
        addField(form, "Full name", nameField);
        addField(form, "Contact number (for pickup)", phoneField);
        addField(form, "Email (optional)", emailField);
        addField(form, "Username", userField);
        addField(form, "Password (at least 6 characters)", passField);
        addField(form, "Confirm password", confirmField);
        form.add(left(errorLabel));
        form.add(Box.createVerticalStrut(6));
        create.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        signIn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        form.add(left(create));
        form.add(Box.createVerticalStrut(8));
        form.add(left(signIn));
        return form;
    }

    private void addField(JPanel form, String label, JTextField field) {
        JLabel l = new JLabel(label);
        l.setFont(Theme.font(Font.PLAIN, 12));
        form.add(left(l));
        form.add(Box.createVerticalStrut(3));
        form.add(left(field));
        form.add(Box.createVerticalStrut(8));
    }

    private <T extends JComponent> T left(T c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        if (c instanceof JTextField) c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return c;
    }

    private void register() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String username = userField.getText().trim().toLowerCase();
        String pass = new String(passField.getPassword());
        String error = Validator.name(name);
        if (error == null) error = Validator.phone(phone, true);
        if (error == null) error = Validator.email(email);
        if (error == null) error = Validator.username(username);
        if (error == null) error = Validator.password(pass);
        if (error == null && !pass.equals(new String(confirmField.getPassword()))) error = "Passwords do not match.";
        if (error != null) { errorLabel.setText(error); return; }
        try {
            UserDAO dao = new UserDAO();
            if (dao.exists(username)) { errorLabel.setText("That username is already taken."); return; }
            dao.create(username, pass, name, User.CUSTOMER, phone, email);
            dispose();
            new LoginFrame(username, "Account created! Please sign in.").setVisible(true);
        } catch (SQLException ex) {
            errorLabel.setText("Database error: " + ex.getMessage());
        }
    }
}
