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

    // kyc approve
    public boolean approve() {
        if (!isPending()) {
            return false;
        }
        this.status = STATUS_KYC_REQUIRED;
        return true;
    }

    public boolean completeKycSubmission() {
        if (!isKycRequired()) {
            return false;
        }
        this.status = STATUS_ACTIVE;
        return true;
    }

    // kyc required
    public boolean requireKyc() {
        if (!isActive()) {
            return false;
        }
        this.status = STATUS_KYC_REQUIRED;
        return true;
    }

    // kyc rejected
    public boolean reject() {
        if (!isPending()) {
            return false;
        }
        this.status = STATUS_REJECTED;
        return true;
    }

    public boolean deposit(double amount) {
        if (!isActive() || amount <= 0) {
            return false;
        }
        this.balance += amount;
        return true;
    }

    public boolean withdraw(double amount) {
        if (!isActive() || amount <= 0 || amount > this.balance) {
            return false;
        }
        this.balance -= amount;
        return true;
    }

    public void closeAccount() {
        this.status = STATUS_CLOSED;
    }

    // freeze account
    public boolean freeze() {
        if (!isActive()) {
            return false;
        }
        this.status = STATUS_FROZEN;
        return true;
    }

    public boolean unfreeze() {
        if (!isFrozen()) {
            return false;
        }
        this.status = STATUS_ACTIVE;
        return true;
    }

    public String getBlockedReason() {
        if (isFrozen()) return "frozen";
        if (isClosed()) return "closed";
        if (isPending()) return "pending admin verification";
        if (isKycRequired()) return "waiting for KYC verification";
        if (isRejected()) return "rejected";
        return null;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Account{" +
                "accountNumber='" + accountNumber + '\'' +
                ", customerId='" + customerId + '\'' +
                ", accountType='" + accountType + '\'' +
                ", balance=" + balance +
                ", status='" + status + '\'' +
                '}';
    }
}
