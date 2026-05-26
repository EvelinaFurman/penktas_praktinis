package lt.passwordmanager;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class PasswordFile {
    private final Path csvFile;
    private final Path encryptedFile;
    private final String loginPassword;
    private final AesHelper aes = new AesHelper();
    private final RsaHelper rsa = new RsaHelper();
    private final ArrayList<PasswordEntry> entries = new ArrayList<>();

    public PasswordFile(Path dataFolder, String username, String loginPassword) {
        this.csvFile = dataFolder.resolve(username + "_slaptazodziai.csv");
        this.encryptedFile = dataFolder.resolve(username + "_slaptazodziai.csv.enc");
        this.loginPassword = loginPassword;
    }

    public void createNewFile() throws Exception {
        Files.writeString(csvFile, "Pavadinimas;Uzsifruotas slaptazodis;URL;Pastabos\n", StandardCharsets.UTF_8);
    }

    public void openFile() throws Exception {
        if (Files.exists(encryptedFile)) {
            aes.decryptFile(encryptedFile, csvFile, loginPassword);
            Files.deleteIfExists(encryptedFile);
        } else if (!Files.exists(csvFile)) {
            createNewFile();
        }

        readEntries();
    }

    public void closeFile() throws Exception {
        saveEntries();
        aes.encryptFile(csvFile, encryptedFile, loginPassword);
        Files.deleteIfExists(csvFile);
    }

    public ArrayList<PasswordEntry> getEntries() {
        return entries;
    }

    public ArrayList<PasswordEntry> search(String text) {
        ArrayList<PasswordEntry> found = new ArrayList<>();

        for (PasswordEntry entry : entries) {
            if (entry.title.toLowerCase().contains(text.toLowerCase())) {
                found.add(entry);
            }
        }

        return found;
    }

    public void add(String title, String password, String url, String notes) throws Exception {
        if (title.isBlank() || password.isBlank()) {
            throw new Exception("Pavadinimas ir slaptazodis yra privalomi.");
        }
        if (findByTitle(title) != null) {
            throw new Exception("Toks pavadinimas jau egzistuoja.");
        }

        String encryptedPassword = rsa.encrypt(password);
        entries.add(new PasswordEntry(title, encryptedPassword, url, notes));
        saveEntries();
    }

    public void update(PasswordEntry entry, String title, String password, String url, String notes) throws Exception {
        if (entry == null) {
            throw new Exception("Pasirinkite irasa.");
        }
        if (title.isBlank()) {
            throw new Exception("Pavadinimas yra privalomas.");
        }

        PasswordEntry otherEntry = findByTitle(title);
        if (otherEntry != null && otherEntry != entry) {
            throw new Exception("Toks pavadinimas jau egzistuoja.");
        }

        entry.title = title;
        entry.url = url;
        entry.notes = notes;

        if (!password.isBlank()) {
            entry.encryptedPassword = rsa.encrypt(password);
        }

        saveEntries();
    }

    public void delete(PasswordEntry entry) throws Exception {
        if (entry == null) {
            throw new Exception("Pasirinkite irasa.");
        }
        entries.remove(entry);
        saveEntries();
    }

    public String showPassword(PasswordEntry entry) throws Exception {
        if (entry == null) {
            throw new Exception("Pasirinkite irasa.");
        }
        return rsa.decrypt(entry.encryptedPassword);
    }

    private PasswordEntry findByTitle(String title) {
        for (PasswordEntry entry : entries) {
            if (entry.title.equalsIgnoreCase(title)) {
                return entry;
            }
        }
        return null;
    }

    private void readEntries() throws Exception {
        entries.clear();
        ArrayList<String> lines = new ArrayList<>(Files.readAllLines(csvFile, StandardCharsets.UTF_8));

        for (int i = 1; i < lines.size(); i++) {
            String[] values = lines.get(i).split(";", -1);
            if (values.length == 4) {
                entries.add(new PasswordEntry(values[0], values[1], values[2], values[3]));
            }
        }
    }

    private void saveEntries() throws Exception {
        ArrayList<String> lines = new ArrayList<>();
        lines.add("Pavadinimas;Uzsifruotas slaptazodis;URL;Pastabos");

        for (PasswordEntry entry : entries) {
            lines.add(clearText(entry.title) + ";"
                    + entry.encryptedPassword + ";"
                    + clearText(entry.url) + ";"
                    + clearText(entry.notes));
        }

        Files.write(csvFile, lines, StandardCharsets.UTF_8);
    }

    private String clearText(String text) {
        return text.replace(";", ",").replace("\n", " ");
    }
}
