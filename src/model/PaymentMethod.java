package model;

public enum PaymentMethod {
    BANK("Cash / Direct"),
    BKASH("bKash"),
    NAGAD("Nagad"),
    CARD("Card");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean isWallet() {
        return this == BKASH || this == NAGAD;
    }

    @Override
    public String toString() {
        return label;
    }
}
