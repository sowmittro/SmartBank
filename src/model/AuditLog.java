package model;

public class AuditLog {
    public static final String ACCOUNT_CREATED = "ACCOUNT_CREATED";
    public static final String CUSTOMER_UPDATED = "CUSTOMER_UPDATED";
    public static final String ACCOUNT_FROZEN = "ACCOUNT_FROZEN";
    public static final String ACCOUNT_UNFROZEN = "ACCOUNT_UNFROZEN";
    public static final String CUSTOMER_BLOCKED = "CUSTOMER_BLOCKED";
    public static final String CUSTOMER_UNBLOCKED = "CUSTOMER_UNBLOCKED";
    public static final String ACCOUNT_CLOSED = "ACCOUNT_CLOSED";
    public static final String ACCOUNT_REQUESTED = "ACCOUNT_REQUESTED";
    public static final String ACCOUNT_APPROVED = "ACCOUNT_APPROVED";
    public static final String ACCOUNT_REJECTED = "ACCOUNT_REJECTED";
    public static final String STAFF_CREATED = "STAFF_CREATED";
    public static final String STAFF_UPDATED = "STAFF_UPDATED";
    public static final String STAFF_ACTIVATED = "STAFF_ACTIVATED";
    public static final String STAFF_DEACTIVATED = "STAFF_DEACTIVATED";
    public static final String STAFF_PASSWORD_RESET = "STAFF_PASSWORD_RESET";
    public static final String CUSTOMER_PASSWORD_RESET = "CUSTOMER_PASSWORD_RESET";
    public static final String CUSTOMER_PIN_RESET = "CUSTOMER_PIN_RESET";
    public static final String KYC_SUBMITTED = "KYC_SUBMITTED";
    public static final String KYC_APPROVED = "KYC_APPROVED";
    public static final String KYC_REJECTED = "KYC_REJECTED";

    public static final String[] ALL_ACTIONS = {
            ACCOUNT_CREATED, CUSTOMER_UPDATED, ACCOUNT_FROZEN, ACCOUNT_UNFROZEN,
            CUSTOMER_BLOCKED, CUSTOMER_UNBLOCKED, ACCOUNT_CLOSED,
            ACCOUNT_REQUESTED, ACCOUNT_APPROVED, ACCOUNT_REJECTED,
            STAFF_CREATED, STAFF_UPDATED, STAFF_ACTIVATED, STAFF_DEACTIVATED, STAFF_PASSWORD_RESET,
            CUSTOMER_PASSWORD_RESET, CUSTOMER_PIN_RESET,
            KYC_SUBMITTED, KYC_APPROVED, KYC_REJECTED
    };

    private String logId;
    private String dateTime;
    private String action;
    private String accountNumber;
    private String targetName;
    private String performedById;
    private String performedByName;
    private String performedByRole;
    private String details;

    public AuditLog() {
    }

    public AuditLog(String logId, String dateTime, String action, String accountNumber, String targetName,
                    String performedById, String performedByName, String performedByRole, String details) {
        this.logId = logId;
        this.dateTime = dateTime;
        this.action = action;
        this.accountNumber = accountNumber;
        this.targetName = targetName;
        this.performedById = performedById;
        this.performedByName = performedByName;
        this.performedByRole = performedByRole;
        this.details = details;
    }

    public String getLogId() { return logId; }
    public String getDateTime() { return dateTime; }
    public String getAction() { return action; }
    public String getAccountNumber() { return accountNumber; }
    public String getTargetName() { return targetName; }
    public String getPerformedById() { return performedById; }
    public String getPerformedByName() { return performedByName; }
    public String getPerformedByRole() { return performedByRole; }
    public String getDetails() { return details; }
}
