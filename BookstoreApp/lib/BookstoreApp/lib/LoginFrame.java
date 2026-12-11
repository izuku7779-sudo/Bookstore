import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

/** Sign in (customers, cashiers and admins all use this screen). */
public class LoginFrame extends JFrame {
    private final JTextField userField = new JTextField();
    private final JPasswordField passField = new JPasswordField();
    private final JLabel errorLabel = new JLabel(" ");

    public LoginFrame() { this("", null); }

    public LoginFrame(String prefillUsername, String notice) {
        super("Kuwento Books - Sign in");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 580);
        setResizable(false);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));
        add(new BrandPanel());
        add(buildForm(notice));
        userField.setText(prefillUsername);
        if (!prefillUsername.isEmpty()) SwingUtilities.invokeLater(() -> passField.requestFocusInWindow());
    }

    private JPanel buildForm(String notice) {
        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(26, 54, 24, 54));

        StyledButton back = linkButton("< Back to home");
        back.addActionListener(e -> { dispose(); new LandingFrame().setVisible(true); });
        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(Theme.serif(Font.BOLD, 28));
        JLabel sub = new JLabel("Sign in to your Kuwento Books account.");
        sub.setForeground(Theme.MUTED);
        JLabel ok = new JLabel(notice == null ? " " : notice);
        ok.setForeground(Theme.OK);
        ok.setFont(Theme.font(Font.BOLD, 12));

        Theme.styleField(userField);
        Theme.styleField(passField);
        passField.setEchoChar('\u2022');
        JCheckBox show = new JCheckBox("Show password");
        show.setBackground(Color.WHITE);
        show.setFocusPainted(false);
        show.addActionListener(e -> passField.setEchoChar(show.isSelected() ? (char) 0 : '\u2022'));
        errorLabel.setForeground(Theme.DANGER);

        StyledButton login = new StyledButton("Sign in", StyledButton.Kind.PRIMARY);
        login.setFont(Theme.font(Font.BOLD, 15));
        login.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(login);

        StyledButton create = new StyledButton("New here? Create a customer account", StyledButton.Kind.OUTLINE);
        create.addActionListener(e -> { dispose(); new RegisterFrame().setVisible(true); });

        JLabel hint = new JLabel("");
        hint.setForeground(Theme.MUTED);
        hint.setFont(Theme.font(Font.PLAIN, 11));

        form.add(left(back));
        form.add(Box.createVerticalStrut(18));
        form.add(left(welcome));
        form.add(Box.createVerticalStrut(4));
        form.add(left(sub));
        form.add(Box.createVerticalStrut(6));
        form.add(left(ok));
        form.add(Box.createVerticalStrut(10));
        form.add(left(new JLabel("Username")));
        form.add(Box.createVerticalStrut(6));
        form.add(left(userField));
        form.add(Box.createVerticalStrut(14));
        form.add(left(new JLabel("Password")));
        form.add(Box.createVerticalStrut(6));
        form.add(left(passField));
        form.add(left(show));
        form.add(Box.createVerticalStrut(2));
        form.add(left(errorLabel));
        form.add(Box.createVerticalStrut(8));
        login.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        create.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        form.add(left(login));
        form.add(Box.createVerticalStrut(10));
        form.add(left(create));
        form.add(Box.createVerticalGlue());
        form.add(left(hint));
        return form;
    }

    private StyledButton linkButton(String text) {
        StyledButton b = new StyledButton(text, StyledButton.Kind.NEUTRAL);
        b.setFont(Theme.font(Font.PLAIN, 12));
        b.setMargin(new Insets(3, 10, 3, 10));
        return b;
    }

    private <T extends JComponent> T left(T c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        if (c instanceof JTextField) c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return c;
    }

    private void doLogin() {
        try {
            User u = new UserDAO().login(userField.getText().trim().toLowerCase(), new String(passField.getPassword()));
            if (u == null) {
                errorLabel.setText("Wrong username or password.");
                return;
            }
            dispose();
            new MainFrame(u).setVisible(true);
        } catch (SQLException ex) {
            errorLabel.setText("Database error: " + ex.getMessage());
        }
    }
}
