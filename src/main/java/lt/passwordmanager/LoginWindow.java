package lt.passwordmanager;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.GridLayout;

public class LoginWindow extends JFrame {
    private final UserManager userManager;
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();

    public LoginWindow(UserManager userManager) {
        this.userManager = userManager;

        setTitle("Prisijungimas");
        setSize(350, 180);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("Vartotojo vardas"));
        panel.add(usernameField);
        panel.add(new JLabel("Slaptazodis"));
        panel.add(passwordField);

        JButton loginButton = new JButton("Prisijungti");
        JButton registerButton = new JButton("Registruotis");
        panel.add(loginButton);
        panel.add(registerButton);

        loginButton.addActionListener(event -> login());
        registerButton.addActionListener(event -> register());

        add(panel);
    }

    private void register() {
        try {
            userManager.register(usernameField.getText(), new String(passwordField.getPassword()));
            JOptionPane.showMessageDialog(this, "Registracija sekminga. Dabar prisijunkite.");
        } catch (Exception exception) {
            showError(exception.getMessage());
        }
    }

    private void login() {
        try {
            PasswordFile passwordFile = userManager.login(
                    usernameField.getText(),
                    new String(passwordField.getPassword())
            );

            dispose();
            new MainWindow(userManager, passwordFile, usernameField.getText()).setVisible(true);
        } catch (Exception exception) {
            showError(exception.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Klaida", JOptionPane.ERROR_MESSAGE);
    }
}

