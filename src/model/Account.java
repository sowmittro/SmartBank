package model;

// account status
public class Account {
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_CLOSED = "CLOSED";
    public static final String STATUS_FROZEN = "FROZEN";
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_KYC_REQUIRED = "KYC_REQUIRED";

    private String accountNumber;
    private String customerId;
    private String accountType;
    private double balance;
    private String status;
    private String createdAt;

    public Account() {
        this.status = STATUS_ACTIVE;
        this.balance = 0.0;
    }

    public Account(String accountNumber, String customerId, String accountType, double initialDeposit, String createdAt) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.accountType = accountType;
        this.balance = Math.max(0.0, initialDeposit);
        this.status = STATUS_ACTIVE;
        this.createdAt = createdAt;
    }

    public Account(String accountNumber, String customerId, String accountType,
                   double balance, String status, String createdAt) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.accountType = accountType;
        this.balance = balance;
        this.status = status;
        this.createdAt = createdAt;
    }

    public boolean isActive() {
        return STATUS_ACTIVE.equalsIgnoreCase(this.status);
    }

    public boolean isFrozen() {
        return STATUS_FROZEN.equalsIgnoreCase(this.status);
    }

    public boolean isClosed() {
        return STATUS_CLOSED.equalsIgnoreCase(this.status);
    }

    public boolean isPending() {
        return STATUS_PENDING.equalsIgnoreCase(this.status);
    }

    public boolean isRejected() {
        return STATUS_REJECTED.equalsIgnoreCase(this.status);
    }

    public boolean isKycRequired() {
        return STATUS_KYC_REQUIRED.equalsIgnoreCase(this.status);
    }
}