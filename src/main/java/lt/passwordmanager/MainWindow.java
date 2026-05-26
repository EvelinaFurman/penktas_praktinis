package lt.passwordmanager;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.security.SecureRandom;
import java.util.ArrayList;

public class MainWindow extends JFrame {
    private final UserManager userManager;
    private final PasswordFile passwordFile;

    private final JTextField searchField = new JTextField();
    private final JTextField titleField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JTextField urlField = new JTextField();
    private final JTextArea notesArea = new JTextArea();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Pavadinimas", "URL", "Pastabos"}, 0);
    private final JTable table = new JTable(tableModel);
    private ArrayList<PasswordEntry> shownEntries = new ArrayList<>();
    private boolean closed;

    public MainWindow(UserManager userManager, PasswordFile passwordFile, String username) {
        this.userManager = userManager;
        this.passwordFile = passwordFile;

        setTitle("Slaptazodziu tvarkykle - " + username);
        setSize(850, 530);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        createWindow();
        showEntries(passwordFile.getEntries());

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent event) {
                closeProgram();
            }
        });
    }

    private void createWindow() {
        JPanel searchPanel = new JPanel(new BorderLayout());
        JButton searchButton = new JButton("Ieskoti");
        JButton logoutButton = new JButton("Atsijungti");
        searchPanel.add(new JLabel(" Ieskoti pagal pavadinima: "), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        JPanel searchButtons = new JPanel();
        searchButtons.add(searchButton);
        searchButtons.add(logoutButton);
        searchPanel.add(searchButtons, BorderLayout.EAST);

        searchButton.addActionListener(event -> showEntries(passwordFile.search(searchField.getText())));
        logoutButton.addActionListener(event -> logout());

        JPanel fields = new JPanel(new GridLayout(5, 2, 5, 5));
        fields.add(new JLabel("Pavadinimas"));
        fields.add(titleField);
        fields.add(new JLabel("Slaptazodis"));
        fields.add(passwordField);
        fields.add(new JLabel("URL / programa"));
        fields.add(urlField);
        fields.add(new JLabel("Pastabos"));
        fields.add(new JScrollPane(notesArea));

        JButton generateButton = new JButton("Generuoti");
        generateButton.addActionListener(event -> passwordField.setText(generatePassword()));
        fields.add(new JLabel(""));
        fields.add(generateButton);

        JPanel buttons = new JPanel();
        JButton addButton = new JButton("Prideti");
        JButton updateButton = new JButton("Atnaujinti");
        JButton deleteButton = new JButton("Istrinti");
        JButton showButton = new JButton("Rodyti slaptazodi");
        JButton copyButton = new JButton("Kopijuoti");

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(showButton);
        buttons.add(copyButton);

        addButton.addActionListener(event -> addEntry());
        updateButton.addActionListener(event -> updateEntry());
        deleteButton.addActionListener(event -> deleteEntry());
        showButton.addActionListener(event -> showPassword());
        copyButton.addActionListener(event -> copyPassword());
        table.getSelectionModel().addListSelectionListener(event -> fillFields());

        JPanel lowerPanel = new JPanel(new BorderLayout());
        lowerPanel.add(fields, BorderLayout.CENTER);
        lowerPanel.add(buttons, BorderLayout.SOUTH);

        add(searchPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(lowerPanel, BorderLayout.SOUTH);
    }

    private void showEntries(ArrayList<PasswordEntry> entries) {
        shownEntries = entries;
        tableModel.setRowCount(0);

        for (PasswordEntry entry : entries) {
            tableModel.addRow(new String[]{entry.title, entry.url, entry.notes});
        }
    }

    private PasswordEntry selectedEntry() {
        int row = table.getSelectedRow();
        if (row == -1) {
            return null;
        }
        return shownEntries.get(row);
    }

    private void fillFields() {
        PasswordEntry entry = selectedEntry();
        if (entry != null) {
            titleField.setText(entry.title);
            passwordField.setText("");
            urlField.setText(entry.url);
            notesArea.setText(entry.notes);
        }
    }

    private void addEntry() {
        try {
            passwordFile.add(titleField.getText(), password(), urlField.getText(), notesArea.getText());
            clearFields();
            showEntries(passwordFile.getEntries());
        } catch (Exception exception) {
            showError(exception.getMessage());
        }
    }

    private void updateEntry() {
        try {
            passwordFile.update(selectedEntry(), titleField.getText(), password(), urlField.getText(), notesArea.getText());
            clearFields();
            showEntries(passwordFile.getEntries());
        } catch (Exception exception) {
            showError(exception.getMessage());
        }
    }

    private void deleteEntry() {
        try {
            passwordFile.delete(selectedEntry());
            clearFields();
            showEntries(passwordFile.getEntries());
        } catch (Exception exception) {
            showError(exception.getMessage());
        }
    }

    private void showPassword() {
        try {
            JOptionPane.showMessageDialog(this, "Slaptazodis: " + passwordFile.showPassword(selectedEntry()));
        } catch (Exception exception) {
            showError(exception.getMessage());
        }
    }

    private void copyPassword() {
        try {
            String password = passwordFile.showPassword(selectedEntry());
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(password), null);
            JOptionPane.showMessageDialog(this, "Slaptazodis nukopijuotas.");
        } catch (Exception exception) {
            showError(exception.getMessage());
        }
    }

    private String password() {
        return new String(passwordField.getPassword());
    }

    private String generatePassword() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
        String generated = "";
        SecureRandom random = new SecureRandom();

        for (int i = 0; i < 12; i++) {
            generated = generated + characters.charAt(random.nextInt(characters.length()));
        }

        return generated;
    }

    private void clearFields() {
        titleField.setText("");
        passwordField.setText("");
        urlField.setText("");
        notesArea.setText("");
        table.clearSelection();
    }

    private void logout() {
        try {
            passwordFile.closeFile();
            closed = true;
            dispose();
            new LoginWindow(userManager).setVisible(true);
        } catch (Exception exception) {
            showError("Nepavyko uzsifruoti failo.");
        }
    }

    private void closeProgram() {
        try {
            if (!closed) {
                passwordFile.closeFile();
            }
            dispose();
        } catch (Exception exception) {
            showError("Nepavyko uzsifruoti failo.");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Klaida", JOptionPane.ERROR_MESSAGE);
    }
}

