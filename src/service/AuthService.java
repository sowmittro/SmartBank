package service;

import model.Account;
import model.AuditLog;
import model.Customer;
import model.User;
import storage.JsonStorage;
import util.IDGenerator;
import util.InputValidator;
import util.PasswordUtil;
import util.PinUtil;

import java.util.List;

// login, password and pin management
public class AuthService {
    private final JsonStorage storage;
    private final AccountService accountService;
    private final StaffService staffService;

    public AuthService(JsonStorage storage, AccountService accountService) {
        this.storage = storage;
        this.accountService = accountService;
        this.staffService = new StaffService(storage, accountService.getAuditService());
    }

    public StaffService getStaffService() {
        return staffService;
    }

    // credentials are wrong, throws if blocked
    public User login(String username, String password) {
        if (!InputValidator.isNotEmpty(username) || !InputValidator.isNotEmpty(password)) {
            return null;
        }

        List<User> users = storage.loadUsers();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                if (PasswordUtil.verifyPassword(password, u.getPasswordHash())) {
                    if (u.isBlocked()) {
                        if ("STAFF".equalsIgnoreCase(u.getRole())) {
                            throw new IllegalStateException("Your staff account has been deactivated.\nPlease contact the administrator.");
                        }
                        throw new IllegalStateException("Your access has been blocked by the bank.\nPlease contact SmartBank support.");
                    }
                    if (u instanceof Customer) {
                        Account acc = accountService.getAccountByNumber(((Customer) u).getAccountNumber());
                        if (acc != null && acc.isPending()) {
                            throw new IllegalStateException("Your account is waiting for SmartBank verification.");
                        }
                        if (acc != null && acc.isRejected()) {
                            throw new IllegalStateException("Your account request was not approved.\n"
                                    + "Please contact SmartBank support.");
                        }
                    }
                    return u;
                }
                break;
            }
        }
        return null;
    }

    public synchronized Customer registerCustomer(String fullName, String email, String phone,
                                                  String address, String username, String password,
                                                  String accountType, double initialDeposit) {
        if (!InputValidator.isNotEmpty(fullName)) {
            throw new IllegalArgumentException("Full name is required.");
        }
        else if (!InputValidator.isValidEmail(email)) {
            throw new IllegalArgumentException("Valid email address is required.");
        }
        else if (!InputValidator.isValidPhone(phone)) {
            throw new IllegalArgumentException("Valid phone number (11 digits) is required.");
        }
        else if (!InputValidator.isNotEmpty(address)) {
            throw new IllegalArgumentException("Address is required.");
        }
        else if (!InputValidator.isValidUsername(username)) {
            throw new IllegalArgumentException("Username must be 3-20 alphanumeric characters.");
        }
        else if (!InputValidator.isValidPassword(password)) {
            throw new IllegalArgumentException("Password must be at least 4 characters long.");
        }
        else if (initialDeposit < 0) {
            throw new IllegalArgumentException("Initial deposit cannot be negative.");
        }

        List<User> users = storage.loadUsers();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                throw new IllegalArgumentException("Username '" + username + "' is already taken. Please choose another.");
            }
        }

        String userId = IDGenerator.generateCustomerId();
        String passwordHash = PasswordUtil.hashPassword(password);

        Customer customer = new Customer(
                userId,
                username.trim(),
                passwordHash,
                fullName.trim(),
                email.trim(),
                phone.trim(),
                address.trim(),
                ""
        );
        assignNewPin(customer);

        accountService.createAccount(customer, accountType, initialDeposit);

        return customer;
    }

    public synchronized Customer registerPendingCustomer(String fullName, String email, String phone,
                                                         String address, String username, String password,
                                                         String accountType) {
        if (!InputValidator.isNotEmpty(fullName)) {
            throw new IllegalArgumentException("Full name is required.");
        }
        else if (!InputValidator.isValidEmail(email)) {
            throw new IllegalArgumentException("Valid email address is required.");
        }
        else if (!InputValidator.isValidPhone(phone)) {
            throw new IllegalArgumentException("Valid phone number (11 digits) is required.");
        }
        else if (!InputValidator.isNotEmpty(address)) {
            throw new IllegalArgumentException("Address is required.");
        }
        else if (!InputValidator.isValidUsername(username)) {
            throw new IllegalArgumentException("Username must be 3-20 letters, digits or underscore.");
        }
        else if (!InputValidator.isValidPassword(password)) {
            throw new IllegalArgumentException("Password must be at least 4 characters long.");
        }
        else if (!InputValidator.isNotEmpty(accountType)) {
            throw new IllegalArgumentException("Please choose an account type.");
        }

        List<User> uList = storage.loadUsers();
        for (int i = 0; i < uList.size(); i++) {
            User u = uList.get(i);
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                throw new IllegalArgumentException("Username '" + username.trim() + "' is already taken. Please choose another.");
            }
        }

        Customer customer = new Customer(
                IDGenerator.generateCustomerId(),
                username.trim(),
                PasswordUtil.hashPassword(password),
                fullName.trim(),
                email.trim(),
                phone.trim(),
                address.trim(),
                ""
        );
        assignNewPin(customer);

        Account account = accountService.createAccount(customer, accountType, 0.0, Account.STATUS_PENDING);
        accountService.getAuditService().record(null, AuditLog.ACCOUNT_REQUESTED, account.getAccountNumber(),
                customer.getFullName(), "Self-registered " + accountType + " account - awaiting admin verification");
        return customer;
    }

    private void assignNewPin(Customer customer) {
        String pin = PinUtil.generatePin();
        customer.setPinHash(PasswordUtil.hashPassword(pin));
        customer.setInitialPin(pin);
    }

    private Customer findCustomer(List<User> users, String userId) {
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u instanceof Customer && u.getUserId().equals(userId)) {
                return (Customer) u;
            }
        }
        return null;
    }

    public boolean hasPin(String userId) {
        Customer c = findCustomer(storage.loadUsers(), userId);
        return c != null && c.getPinHash() != null && !c.getPinHash().isEmpty();
    }

    public boolean verifyPin(String userId, String pin) {
        if (!PinUtil.isValidPin(pin)) {
            return false;
        }
        Customer c = findCustomer(storage.loadUsers(), userId);
        if (c == null || c.getPinHash() == null || c.getPinHash().isEmpty()) {
            return false;
        }
        return PasswordUtil.verifyPassword(pin, c.getPinHash());
    }

    public synchronized String resetPin(String userId, String accountPassword) {
        List<User> users = storage.loadUsers();
        Customer c = findCustomer(users, userId);
        if (c == null) {
            throw new IllegalArgumentException("Customer not found: " + userId);
        }
        if (!PasswordUtil.verifyPassword(accountPassword, c.getPasswordHash())) {
            throw new IllegalArgumentException("Account password is incorrect.");
        }
        String newPin = PinUtil.generatePin();
        c.setPinHash(PasswordUtil.hashPassword(newPin));
        if (!storage.saveUsers(users)) {
            throw new IllegalStateException("Could not save the new PIN. Please try again.");
        }
        return newPin;
    }

    // Only admin call
    private void requireAdmin(User actor) {
        if (actor == null || !"ADMIN".equalsIgnoreCase(actor.getRole())) {
            throw new IllegalStateException("Only an administrator can reset customer credentials.");
        }
    }

    public synchronized void adminResetCustomerPassword(User actor, String customerId, String newPassword) {
        requireAdmin(actor);
        if (!InputValidator.isValidPassword(newPassword)) {
            throw new IllegalArgumentException("Password must be at least 4 characters long.");
        }
        List<User> users = storage.loadUsers();
        Customer c = findCustomer(users, customerId);
        if (c == null) {
            throw new IllegalArgumentException("Customer not found: " + customerId);
        }
        c.setPasswordHash(PasswordUtil.hashPassword(newPassword));
        if (!storage.saveUsers(users)) {
            throw new IllegalStateException("Could not save the new password. Please try again.");
        }
        accountService.getAuditService().record(actor, AuditLog.CUSTOMER_PASSWORD_RESET, c.getAccountNumber(),
                c.getFullName(), "Login password reset by admin for customer " + c.getUserId());
    }

    public synchronized String adminResetCustomerPin(User actor, String customerId) {
        requireAdmin(actor);
        List<User> users = storage.loadUsers();
        Customer c = findCustomer(users, customerId);
        if (c == null) {
            throw new IllegalArgumentException("Customer not found: " + customerId);
        }
        String newPin = PinUtil.generatePin();
        c.setPinHash(PasswordUtil.hashPassword(newPin));
        if (!storage.saveUsers(users)) {
            throw new IllegalStateException("Could not save the new PIN. Please try again.");
        }
        accountService.getAuditService().record(actor, AuditLog.CUSTOMER_PIN_RESET, c.getAccountNumber(),
                c.getFullName(), "Transaction PIN reset by admin for customer " + c.getUserId());
        return newPin;
    }

    public synchronized boolean changePassword(String userId, String currentPassword, String newPassword) {
        if (!InputValidator.isValidPassword(newPassword)) {
            throw new IllegalArgumentException("New password must be at least 4 characters long.");
        }

        List<User> users = storage.loadUsers();
        User target = null;
        int targetIdx = -1;

        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUserId().equals(userId)) {
                target = users.get(i);
                targetIdx = i;
                break;
            }
        }

        if (target == null) {
            throw new IllegalArgumentException("User not found: " + userId);
        }

        if (!PasswordUtil.verifyPassword(currentPassword, target.getPasswordHash())) {
            throw new IllegalArgumentException("Current password does not match.");
        }

        String newHash = PasswordUtil.hashPassword(newPassword);
        target.setPasswordHash(newHash);
        users.set(targetIdx, target);

        return storage.saveUsers(users);
    }
}
