package utils;

import java.util.Random;
import java.util.UUID;

import org.jasypt.util.password.StrongPasswordEncryptor;

public class AppUtil {
    static Random random = new Random();
    static public StrongPasswordEncryptor encryptor = new StrongPasswordEncryptor();

    public static int generateOTP() {
        return random.nextInt(888888) + 111111;
    }

    public static String getVerificationCode() {
        return UUID.randomUUID().toString();
    }

    public static String encryptPassword(String plainPassword) {
        return encryptor.encryptPassword(plainPassword);
    }

    public static String generateCode() {
        String code = "";
        while (code.length() != 6) {
            int b = random.nextInt(88) + 11;
            if (b < 91 && b > 64) {
                code += (char) b;
            }
        }
        return code;
    }
}
