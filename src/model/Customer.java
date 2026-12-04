package model;

// customer
public class Customer extends User {
    private String address;
    private String accountNumber;
    private String pinHash;
    private transient String initialPin;

    public static final String KYC_NOT_SUBMITTED = "NOT_SUBMITTED";
    public static final String KYC_PENDING = "PENDING";
    public static final String KYC_VERIFIED = "VERIFIED";
    public static final String KYC_REJECTED = "REJECTED";

    private String nidNumber;
    private String kycStatus;
    private String kycSubmittedAt;
    private String kycReviewedAt;
    private String kycRemark;

    public Customer() {
        super();
        setRole("CUSTOMER");
    }

    public Customer(String userId, String username, String passwordHash, String fullName,
                    String email, String phone, String address, String accountNumber) {
        super(userId, username, passwordHash, "CUSTOMER", fullName, email, phone);
        this.address = address;
        this.accountNumber = accountNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getPinHash() {
        return pinHash;
    }

    public void setPinHash(String pinHash) {
        this.pinHash = pinHash;
    }

    public String getInitialPin() {
        return initialPin;
    }

    public void setInitialPin(String initialPin) {
        this.initialPin = initialPin;
    }

    public String getNidNumber() {
        return nidNumber;
    }

    public void setNidNumber(String nidNumber) {
        this.nidNumber = nidNumber;
    }

    public String getKycStatus() {
        return kycStatus == null ? KYC_NOT_SUBMITTED : kycStatus;
    }

    public void setKycStatus(String kycStatus) {
        this.kycStatus = kycStatus;
    }

    public String getKycSubmittedAt() {
        return kycSubmittedAt;
    }

    public void setKycSubmittedAt(String kycSubmittedAt) {
        this.kycSubmittedAt = kycSubmittedAt;
    }

    public String getKycReviewedAt() {
        return kycReviewedAt;
    }

    public void setKycReviewedAt(String kycReviewedAt) {
        this.kycReviewedAt = kycReviewedAt;
    }

    public String getKycRemark() {
        return kycRemark;
    }

    public void setKycRemark(String kycRemark) {
        this.kycRemark = kycRemark;
    }

    @Override
    public String getRoleDisplayName() {
        return "Bank Customer";
    }

    @Override
    public String toString() {
        return "Customer{" +
                "userId='" + getUserId() + '\'' +
                ", fullName='" + getFullName() + '\'' +
                ", accountNumber='" + accountNumber + '\'' +
                ", email='" + getEmail() + '\'' +
                ", phone='" + getPhone() + '\'' +
                '}';
    }
}
