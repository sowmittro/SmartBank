package util;

import java.security.SecureRandom;

// transaction pin
public class PinUtil {
    public static final int PIN_LENGTH = 4;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PinUtil() {
    }

    // random 4 digit pin
    public static String generatePin() {
        return String.format("%04d", RANDOM.nextInt(10000));
    }

    public static boolean isValidPin(String pin) {
        return pin != null && pin.matches("^[0-9]{" + PIN_LENGTH + "}$");
    }
}
