package lt.passwordmanager;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

public class AesHelper {
    public void encryptFile(Path csvFile, Path encryptedFile, String password) throws Exception {
        String text = Files.readString(csvFile, StandardCharsets.UTF_8);
        SecretKeySpec key = createKey(password);

        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));
        byte[] encryptedText = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));

        String result = Base64.getEncoder().encodeToString(iv)
                + ":"
                + Base64.getEncoder().encodeToString(encryptedText);

        Files.writeString(encryptedFile, result, StandardCharsets.UTF_8);
    }

    public void decryptFile(Path encryptedFile, Path csvFile, String password) throws Exception {
        String text = Files.readString(encryptedFile, StandardCharsets.UTF_8);
        String[] parts = text.split(":", 2);

        if (parts.length != 2) {
            throw new Exception("Netinkamas uzsifruoto failo formatas.");
        }

        byte[] iv = Base64.getDecoder().decode(parts[0]);
        byte[] encryptedText = Base64.getDecoder().decode(parts[1]);
        SecretKeySpec key = createKey(password);

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));
        byte[] plainText = cipher.doFinal(encryptedText);

        Files.write(csvFile, plainText);
    }

    private SecretKeySpec createKey(String password) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
        byte[] key = Arrays.copyOf(hash, 16);
        return new SecretKeySpec(key, "AES");
    }
}

