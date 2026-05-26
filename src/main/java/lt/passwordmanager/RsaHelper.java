package lt.passwordmanager;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class RsaHelper {
    private final long p = 257;
    private final long q = 263;
    private final long n = p * q;
    private final long fi = (p - 1) * (q - 1);
    private final long e = chooseExponent();
    private final long d = findD();

    public String encrypt(String password) throws Exception {
        if (password.isBlank()) {
            throw new Exception("Slaptazodis negali buti tuscias.");
        }

        String cipherText = "";
        for (int i = 0; i < password.length(); i++) {
            long encryptedNumber = moduleInPower(password.charAt(i), e, n);
            cipherText = cipherText + encryptedNumber;

            if (i < password.length() - 1) {
                cipherText = cipherText + " ";
            }
        }

        return Base64.getEncoder().encodeToString(cipherText.getBytes(StandardCharsets.UTF_8));
    }

    public String decrypt(String encryptedPassword) {
        String cipherText = new String(
                Base64.getDecoder().decode(encryptedPassword),
                StandardCharsets.UTF_8
        );
        String[] numbers = cipherText.split(" ");
        String password = "";

        for (String number : numbers) {
            long decryptedNumber = moduleInPower(Long.parseLong(number), d, n);
            password = password + (char) decryptedNumber;
        }

        return password;
    }

    private long chooseExponent() {
        long[] numbers = {3, 5, 17, 257, 65537};

        for (long number : numbers) {
            if (number < fi && greatestCommonDivisor(number, fi) == 1) {
                return number;
            }
        }

        return 3;
    }

    private long findD() {
        for (long number = 1; number < fi; number++) {
            if ((e * number) % fi == 1) {
                return number;
            }
        }
        return 1;
    }

    private long greatestCommonDivisor(long first, long second) {
        while (second != 0) {
            long remainder = first % second;
            first = second;
            second = remainder;
        }
        return first;
    }

    private long moduleInPower(long number, long power, long module) {
        long answer = 1;

        for (long i = 0; i < power; i++) {
            answer = (answer * number) % module;
        }

        return answer;
    }
}

