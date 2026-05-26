package lt.passwordmanager;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;

public class UserManager {
    private final Path dataFolder;
    private final Path usersFile;

    public UserManager(Path dataFolder) throws Exception {
        this.dataFolder = dataFolder;
        this.usersFile = dataFolder.resolve("vartotojai.csv");

        Files.createDirectories(dataFolder);
        if (!Files.exists(usersFile)) {
            Files.writeString(usersFile, "Vartotojas; Druska; SlaptazodzioMaisa\n", StandardCharsets.UTF_8);
        }
    }

    public void register(String username, String password) throws Exception {
        username = cleanUsername(username);

        if (username.isBlank() || password.isBlank()) {
            throw new Exception("Iveskite vartotojo varda ir slaptazodi.");
        }

        if (findLine(username) != null) {
            throw new Exception("Toks vartotojas jau egzistuoja.");
        }

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String saltText = Base64.getEncoder().encodeToString(salt);
        String hash = hashPassword(password, salt);

        String line = username + ";" + saltText + ";" + hash + "\n";
        Files.writeString(usersFile, line, StandardCharsets.UTF_8, java.nio.file.StandardOpenOption.APPEND);

        PasswordFile passwordFile = new PasswordFile(dataFolder, username, password);
        passwordFile.createNewFile();
        passwordFile.closeFile();
    }

    public PasswordFile login(String username, String password) throws Exception {
        username = cleanUsername(username);
        String line = findLine(username);

        if (line == null) {
            throw new Exception("Neteisingas vartotojo vardas arba slaptazodis.");
        }

        String[] values = line.split(";");
        byte[] salt = Base64.getDecoder().decode(values[1]);
        String correctHash = values[2];
        String enteredHash = hashPassword(password, salt);

        if (!MessageDigest.isEqual(
                correctHash.getBytes(StandardCharsets.UTF_8),
                enteredHash.getBytes(StandardCharsets.UTF_8))) {
            throw new Exception("Neteisingas vartotojo vardas arba slaptazodis.");
        }

        PasswordFile passwordFile = new PasswordFile(dataFolder, username, password);
        passwordFile.openFile();
        return passwordFile;
    }

    private String findLine(String username) throws Exception {
        ArrayList<String> lines = new ArrayList<>(Files.readAllLines(usersFile, StandardCharsets.UTF_8));

        for (int i = 1; i < lines.size(); i++) {
            String[] values = lines.get(i).split(";");
            if (values.length == 3 && values[0].equals(username)) {
                return lines.get(i);
            }
        }

        return null;
    }

    private String hashPassword(String password, byte[] salt) throws Exception {
        PBEKeySpec key = new PBEKeySpec(password.toCharArray(), salt, 65536, 256);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] hash = factory.generateSecret(key).getEncoded();
        return Base64.getEncoder().encodeToString(hash);
    }

    private String cleanUsername(String username) {
        return username.trim().toLowerCase().replaceAll("[^a-z0-9_-]", "");
    }
}

