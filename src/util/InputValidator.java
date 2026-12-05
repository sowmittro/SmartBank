package util;

import java.util.regex.Pattern;

// input validation and formatting
public class InputValidator {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^\\+?[0-9]{7,15}$");
    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[a-zA-Z0-9_]{3,20}$");

    private InputValidator() {
    }

    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        if (!isNotEmpty(email)) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        if (!isNotEmpty(phone)) return false;
        return PHONE_PATTERN.matcher(phone.trim().replaceAll("\\s+", "")).matches();
    }

    // nid 10 (smart card), 13 or 17 digits
    public static boolean isValidNid(String nid) {
        if (!isNotEmpty(nid)) return false;
        return normalizeNid(nid).matches("^([0-9]{10}|[0-9]{13}|[0-9]{17})$");
    }

    public static String normalizeNid(String nid) {
        return nid == null ? "" : nid.trim().replaceAll("[\\s-]", "");
    }

    public static boolean isValidBdMobile(String number) {
        if (!isNotEmpty(number)) return false;
        String n = number.trim().replaceAll("[\\s-]", "");
        return n.matches("^(\\+?88)?01[3-9][0-9]{8}$");
    }

    // bd mobile num format 11 digits (01XXXXXXXXX)
    public static String normalizeBdMobile(String number) {
        String n = number.trim().replaceAll("[\\s-]", "");
        return n.substring(n.length() - 11);
    }

    public static boolean isValidCardNumber(String cardNumber) {
        if (!isNotEmpty(cardNumber)) return false;
        String digits = cardNumber.replaceAll("[\\s-]", "");
        if (!digits.matches("^[0-9]{13,19}$")) return false;
        int sum = 0;
        boolean alternate = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (alternate) {
                d *= 2;
                if (d > 9) d -= 9;
            }
            sum += d;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }

    public static boolean isValidCardExpiry(String expiry) {
        if (!isNotEmpty(expiry) || !expiry.trim().matches("^(0[1-9]|1[0-2])/[0-9]{2}$")) return false;
        String[] parts = expiry.trim().split("/");
        int month = Integer.parseInt(parts[0]);
        int year = 2000 + Integer.parseInt(parts[1]);
        java.time.YearMonth exp = java.time.YearMonth.of(year, month);
        return !exp.isBefore(java.time.YearMonth.now());
    }

    public static boolean isValidCvv(String cvv) {
        return isNotEmpty(cvv) && cvv.trim().matches("^[0-9]{3,4}$");
    }

    public static boolean isValidWalletPin(String pin) {
        return isNotEmpty(pin) && pin.trim().matches("^[0-9]{4,5}$");
    }

    public static String maskDigits(String value) {
        String digits = value == null ? "" : value.replaceAll("[^0-9]", "");
        if (digits.length() <= 4) return digits;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < digits.length() - 4; i++) sb.append('*');
        return sb.append(digits.substring(digits.length() - 4)).toString();
    }

    public static boolean isValidUsername(String username) {
        if (!isNotEmpty(username)) return false;
        return USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 4;
    }

    public static boolean isPositiveAmount(String amountStr) {
        if (!isNotEmpty(amountStr)) return false;
        try {
            double amount = Double.parseDouble(amountStr.trim());
            return amount > 0.0 && !Double.isInfinite(amount) && !Double.isNaN(amount);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // reject empty, non-numeric and non-positive amount
    public static double parseAmount(String amountStr) throws IllegalArgumentException {
        if (!isPositiveAmount(amountStr)) {
            throw new IllegalArgumentException("Amount must be a valid positive number greater than 0.");
        }
        return Double.parseDouble(amountStr.trim());
    }
}
