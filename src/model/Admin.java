package model;

// Admin
public class Admin extends User {
    private String department;

    public Admin() {
        super();
        setRole("ADMIN");
        this.department = "General Administration";
    }

    public Admin(String userId, String username, String passwordHash, String fullName,
                 String email, String phone) {
        super(userId, username, passwordHash, "ADMIN", fullName, email, phone);
        this.department = "General Administration";
    }

    public Admin(String userId, String username, String passwordHash, String fullName,
                 String email, String phone, String department) {
        super(userId, username, passwordHash, "ADMIN", fullName, email, phone);
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String getRoleDisplayName() {
        return "Bank Administrator";
    }
}
