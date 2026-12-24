package atm.util;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PinUtil {

    public static String hashPin(String pin)
            throws GeneralSecurityException {

        if (pin == null || !pin.matches("[0-9]{4}")) {
            throw new IllegalArgumentException(
                "PIN must contain exactly 4 digits"
            );
        }

        SecureRandom random = new SecureRandom();

        byte[] salt = new byte[16];
        random.nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
            pin.toCharArray(),
            salt,
            600000,
            256
        );

        try {
            SecretKeyFactory factory =
                SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256"
                );

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return Base64.getEncoder().encodeToString(salt)
                + ":"
                + Base64.getEncoder().encodeToString(hash);

        } finally {
            spec.clearPassword();
        }
    }
    public static boolean verifyPin(String pin, String storedHash)
        throws GeneralSecurityException {

    if (pin == null || storedHash == null || !pin.matches("[0-9]{4}")) {
        return false;
    }

    String[] parts = storedHash.split(":", -1);

    if (parts.length != 2) {
        return false;
    }

    byte[] salt;
    byte[] originalHash;
    try {
        salt = Base64.getDecoder().decode(parts[0]);
        originalHash = Base64.getDecoder().decode(parts[1]);
    } catch (IllegalArgumentException e) {
        return false;
    }

    PBEKeySpec spec = new PBEKeySpec(
        pin.toCharArray(),
        salt,
        600000,
        256
    );

    try {
        SecretKeyFactory factory =
            SecretKeyFactory.getInstance(
                "PBKDF2WithHmacSHA256"
            );

        byte[] enteredHash =
            factory.generateSecret(spec).getEncoded();

        return MessageDigest.isEqual(
            originalHash,
            enteredHash
        );

    } finally {
        spec.clearPassword();
    }
}
    public static void main(String[] args)
        throws GeneralSecurityException {

    String pin = "1234";

    System.out.println(hashPin(pin));
    System.out.println(hashPin(pin));
}
}