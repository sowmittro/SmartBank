package model;

import util.InputValidator;

public class PaymentDetails {
    private final PaymentMethod method;
    private final String walletNumber;
    private final String walletPin;
    private final String cardNumber;
    private final String cardHolder;
    private final String cardExpiry;
    private final String cardCvv;

    private PaymentDetails(PaymentMethod method, String walletNumber, String walletPin, String cardNumber, String cardHolder, String cardExpiry, String cardCvv) {
        this.method = method;
        this.walletNumber = walletNumber;
        this.walletPin = walletPin;
        this.cardNumber = cardNumber;
        this.cardHolder = cardHolder;
        this.cardExpiry = cardExpiry;
        this.cardCvv = cardCvv;
    }

    public static PaymentDetails bank() {
        return new PaymentDetails(PaymentMethod.BANK, null, null, null, null, null, null);
    }

    public static PaymentDetails walletSource(PaymentMethod method, String number, String pin) {
        return new PaymentDetails(method, number, pin, null, null, null, null);
    }

    public static PaymentDetails cardSource(String number, String holder, String expiry, String cvv) {
        return new PaymentDetails(PaymentMethod.CARD, null, null, number, holder, expiry, cvv);
    }

    public static PaymentDetails walletRecipient(PaymentMethod method, String number) {
        return new PaymentDetails(method, number, null, null, null, null, null);
    }

    public static PaymentDetails cardRecipient(String number, String holder) {
        return new PaymentDetails(PaymentMethod.CARD, null, null, number, holder, null, null);
    }

    public void validateAsSource() {
        switch (method) {
            case BKASH:
            case NAGAD:
                requireWalletNumber();
                if (!InputValidator.isValidWalletPin(walletPin)) {
                    throw new IllegalArgumentException(method.getLabel() + " PIN must be 4 or 5 digits.");
                }
                break;
            case CARD:
                requireCardNumber();
                if (!InputValidator.isNotEmpty(cardHolder)) {
                    throw new IllegalArgumentException("Cardholder name is required.");
                }
                if (!InputValidator.isValidCardExpiry(cardExpiry)) {
                    throw new IllegalArgumentException("Card expiry must be a future date in MM/YY format.");
                }
                if (!InputValidator.isValidCvv(cardCvv)) {
                    throw new IllegalArgumentException("CVV must be 3 or 4 digits.");
                }
                break;
            default:
                break;
        }
    }

    public void validateAsRecipient() {
        switch (method) {
            case BKASH:
            case NAGAD:
                requireWalletNumber();
                break;
            case CARD:
                requireCardNumber();
                if (!InputValidator.isNotEmpty(cardHolder)) {
                    throw new IllegalArgumentException("Cardholder name is required.");
                }
                break;
            default:
                throw new IllegalArgumentException("Choose bKash, Nagad or Card for an external transfer.");
        }
    }

    private void requireWalletNumber() {
        if (!InputValidator.isValidBdMobile(walletNumber)) {
            throw new IllegalArgumentException("Enter a valid " + method.getLabel() + " mobile number (e.g. 01712345678).");
        }
    }

    private void requireCardNumber() {
        if (!InputValidator.isValidCardNumber(cardNumber)) {
            throw new IllegalArgumentException("Card number is not valid. Please check the digits.");
        }
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public String maskedReference() {
        switch (method) {
            case BKASH:
            case NAGAD: {
                String n = InputValidator.normalizeBdMobile(walletNumber);
                return method.getLabel() + " " + n.substring(0, 4) + "****" + n.substring(8);
            }
            case CARD:
                return "Card " + InputValidator.maskDigits(cardNumber);
            default:
                return method.getLabel();
        }
    }
}
