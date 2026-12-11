package service;

import model.AuditLog;
import model.Staff;
import model.User;
import storage.JsonStorage;
import util.DateUtil;
import util.IDGenerator;
import util.InputValidator;
import util.PasswordUtil;

import java.util.ArrayList;
import java.util.List;

// staff account management
public class StaffService {
    private final JsonStorage storage;
    private final AuditService auditService;

    public StaffService(JsonStorage storage, AuditService auditService) {
        this.storage = storage;
        this.auditService = auditService;
    }

    public List<Staff> getAllStaff() {
        List<Staff> result = new ArrayList<>();
        List<User> uList = storage.loadUsers();
        for (int i = 0; i < uList.size(); i++) {
            User u = uList.get(i);
            if (u instanceof Staff) {
                result.add((Staff) u);
            }
        }
        return result;
    }

    public Staff getStaffById(String staffId) {
        List<Staff> sList = getAllStaff();
        for (int i = 0; i < sList.size(); i++) {
            Staff s = sList.get(i);
            if (s.getUserId().equals(staffId)) {
                return s;
            }
        }
        return null;
    }

    public synchronized Staff createStaff(User actor, String fullName, String email, String phone,
                                          String designation, String username, String password) {
        validateProfile(fullName, email, phone, designation);
        if (!InputValidator.isValidUsername(username)) {
            throw new IllegalArgumentException("Username must be 3-20 alphanumeric characters.");
        }
        else if (!InputValidator.isValidPassword(password)) {
            throw new IllegalArgumentException("Password must be at least 4 characters long.");
        }

        List<User> users = storage.loadUsers();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                throw new IllegalArgumentException("Username '" + username + "' is already taken.");
            }
        }

        Staff staff = new Staff(
                IDGenerator.generateStaffId(),
                username.trim(),
                PasswordUtil.hashPassword(password),
                fullName.trim(),
                email.trim(),
                phone.trim(),
                designation.trim(),
                DateUtil.now()
        );
        users.add(staff);
        storage.saveUsers(users);

        auditService.record(actor, AuditLog.STAFF_CREATED, "-", staff.getFullName(),
                "Created staff " + staff.getUserId() + " (" + staff.getDesignation() + ")");
        return staff;
    }

    public synchronized void updateStaff(User actor, String staffId, String fullName, String email,
                                         String phone, String designation) {
        validateProfile(fullName, email, phone, designation);
        List<User> users = storage.loadUsers();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u instanceof Staff && u.getUserId().equals(staffId)) {
                Staff s = (Staff) u;
                s.setFullName(fullName.trim());
                s.setEmail(email.trim());
                s.setPhone(phone.trim());
                s.setDesignation(designation.trim());
                storage.saveUsers(users);
                auditService.record(actor, AuditLog.STAFF_UPDATED, "-", s.getFullName(),
                        "Updated profile of staff " + s.getUserId());
                return;
            }
        }
        throw new IllegalArgumentException("Staff not found: " + staffId);
    }

    public synchronized boolean setStaffActive(User actor, String staffId, boolean active, String reason) {
        List<User> users = storage.loadUsers();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u instanceof Staff && u.getUserId().equals(staffId)) {
                if (u.isBlocked() == !active) {
                    return false;
                }
                u.setBlocked(!active);
                storage.saveUsers(users);
                String text = (reason == null || reason.trim().isEmpty()) ? "No reason given" : reason.trim();
                auditService.record(actor,
                        active ? AuditLog.STAFF_ACTIVATED : AuditLog.STAFF_DEACTIVATED,
                        "-", u.getFullName(), text);
                return true;
            }
        }
        return false;
    }

    public synchronized void resetPassword(User actor, String staffId, String newPassword) {
        if (!InputValidator.isValidPassword(newPassword)) {
            throw new IllegalArgumentException("Password must be at least 4 characters long.");
        }
        List<User> users = storage.loadUsers();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u instanceof Staff && u.getUserId().equals(staffId)) {
                u.setPasswordHash(PasswordUtil.hashPassword(newPassword));
                storage.saveUsers(users);
                auditService.record(actor, AuditLog.STAFF_PASSWORD_RESET, "-", u.getFullName(),
                        "Password reset for staff " + u.getUserId());
                return;
            }
        }
        throw new IllegalArgumentException("Staff not found: " + staffId);
    }

    private void validateProfile(String fullName, String email, String phone, String designation) {
        if (!InputValidator.isNotEmpty(fullName)) {
            throw new IllegalArgumentException("Full name is required.");
        }
        else if (!InputValidator.isNotEmpty(designation)) {
            throw new IllegalArgumentException("Designation is required.");
        }
        else if (!InputValidator.isValidEmail(email)) {
            throw new IllegalArgumentException("Valid email address is required.");
        }
        else if (!InputValidator.isValidPhone(phone)) {
            throw new IllegalArgumentException("Valid phone number (11 digits) is required.");
        }
    }
}
