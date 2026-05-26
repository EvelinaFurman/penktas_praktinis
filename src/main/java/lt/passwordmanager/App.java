package lt.passwordmanager;

import javax.swing.SwingUtilities;
import java.nio.file.Path;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UserManager userManager = new UserManager(Path.of("data"));
                new LoginWindow(userManager).setVisible(true);
            } catch (Exception exception) {
                System.out.println("Nepavyko paleisti programos.");
            }
        });
    }
}

