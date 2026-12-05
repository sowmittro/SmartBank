package model;

// Bank staff
public class Staff extends User {
    private String designation;
    private String createdAt;

    public Staff() {
        super();
        setRole("STAFF");
        this.designation = "Bank Officer";
    }

    public Staff(String userId, String username, String passwordHash, String fullName, String email, String phone, String designation, String createdAt) {
        super(userId, username, passwordHash, "STAFF", fullName, email, phone);
        this.designation = designation;
        this.createdAt = createdAt;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String getRoleDisplayName() {
        return "Bank Staff";
    }
}
