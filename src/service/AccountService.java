package service;

import model.Account;
import model.AuditLog;
import model.Customer;
import model.User;
import storage.JsonStorage;
import util.DateUtil;
import util.IDGenerator;

import java.util.ArrayList;
import java.util.List;

// account create, approve, freeze and close
public class AccountService {
    private final JsonStorage storage;
    private final TransactionService transactionService;
    private final AuditService auditService;

    public AccountService(JsonStorage storage, TransactionService transactionService) {
        this.storage = storage;
        this.transactionService = transactionService;
        this.auditService = new AuditService(storage);
    }

    public AuditService getAuditService() {
        return auditService;
    }

    public synchronized Account createAccount(Customer customer, String accountType, double initialDeposit) {
        return createAccount(customer, accountType, initialDeposit, Account.STATUS_ACTIVE);
    }

    public synchronized Account createAccount(Customer customer, String accountType, double initialDeposit, String status) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }
        if (initialDeposit < 0) {
            throw new IllegalArgumentException("Initial deposit cannot be negative.");
        }

        String accountNumber;
        do {
            accountNumber = IDGenerator.generateAccountNumber();
        } while (getAccountByNumber(accountNumber) != null);

        customer.setAccountNumber(accountNumber);
        String createdAt = DateUtil.now();

        Account account = new Account(accountNumber, customer.getUserId(), accountType, initialDeposit, createdAt);
        account.setStatus(status);

        List<Account> accounts = storage.loadAccounts();
        accounts.add(account);
        storage.saveAccounts(accounts);

        List<User> users = storage.loadUsers();
        boolean found = false;
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUserId().equals(customer.getUserId())) {
                users.set(i, customer);
                found = true;
                break;
            }
        }
        if (!found) {
            users.add(customer);
        }
        storage.saveUsers(users);

        if (initialDeposit > 0) {
            transactionService.recordTransaction(
                    accountNumber,
                    model.Transaction.TYPE_DEPOSIT,
                    initialDeposit,
                    "Initial Account Opening Deposit",
                    model.Transaction.STATUS_SUCCESS
            );
        }
        return account;
    }

    public Account getAccountByNumber(String accountNumber) {
        if (accountNumber == null) return null;
        List<Account> accounts = storage.loadAccounts();
        for (int i = 0; i < accounts.size(); i++) {
            Account a = accounts.get(i);
            if (accountNumber.trim().equalsIgnoreCase(a.getAccountNumber())) {
                return a;
            }
        }
        return null;
    }

    public Account getAccountByCustomerId(String customerId) {
        if (customerId == null) return null;
        List<Account> accounts = storage.loadAccounts();
        for (int i = 0; i < accounts.size(); i++) {
            Account a = accounts.get(i);
            if (customerId.equals(a.getCustomerId())) {
                return a;
            }
        }
        return null;
    }

    public Customer getCustomerById(String customerId) {
        if (customerId == null) return null;
        List<User> users = storage.loadUsers();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (customerId.equals(u.getUserId()) && u instanceof Customer) {
                return (Customer) u;
            }
        }
        return null;
    }

    public Customer getCustomerByAccountNumber(String accountNumber) {
        if (accountNumber == null) return null;
        List<User> users = storage.loadUsers();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u instanceof Customer) {
                Customer c = (Customer) u;
                if (accountNumber.trim().equalsIgnoreCase(c.getAccountNumber())) {
                    return c;
                }
            }
        }
        return null;
    }

    public List<Account> getAllAccounts() {
        return storage.loadAccounts();
    }

    public List<Customer> getAllCustomers() {
        List<User> users = storage.loadUsers();
        List<Customer> customers = new ArrayList<>();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u instanceof Customer) {
                customers.add((Customer) u);
            }
        }
        return customers;
    }

    public List<Account> searchAccounts(String query) {
        List<Account> all = getAllAccounts();
        if (query == null || query.trim().isEmpty()) {
            return all;
        }

        String q = query.trim().toLowerCase();
        List<Account> matched = new ArrayList<>();

        for (int i = 0; i < all.size(); i++) {
            Account a = all.get(i);
            if (a.getAccountNumber().toLowerCase().contains(q)) {
                matched.add(a);
                continue;
            }
            Customer c = getCustomerById(a.getCustomerId());
            if (c != null) {
                if (c.getFullName().toLowerCase().contains(q) ||
                    (c.getEmail() != null && c.getEmail().toLowerCase().contains(q)) ||
                    (c.getPhone() != null && c.getPhone().toLowerCase().contains(q))) {
                    matched.add(a);
                }
            }
        }
        return matched;
    }

    public synchronized boolean updateCustomer(String customerId, String fullName, String email, String phone, String address) {
        List<User> users = storage.loadUsers();
        boolean updated = false;

        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u.getUserId().equals(customerId) && u instanceof Customer) {
                Customer c = (Customer) u;
                c.setFullName(fullName);
                c.setEmail(email);
                c.setPhone(phone);
                c.setAddress(address);
                users.set(i, c);
                updated = true;
                break;
            }
        }

        if (updated) {
            storage.saveUsers(users);
        }
        return updated;
    }

    public List<Account> getPendingAccounts() {
        List<Account> pending = new ArrayList<>();
        List<Account> aList = storage.loadAccounts();
        for (int i = 0; i < aList.size(); i++) {
            Account a = aList.get(i);
            if (a.isPending()) {
                pending.add(a);
            }
        }
        return pending;
    }

    public synchronized boolean approveAccount(String accountNumber, User actor) {
        List<Account> accounts = storage.loadAccounts();
        for (int i = 0; i < accounts.size(); i++) {
            Account a = accounts.get(i);
            if (a.getAccountNumber().equalsIgnoreCase(accountNumber)) {
                if (!a.approve()) {
                    return false;
                }
                storage.saveAccounts(accounts);
                auditService.record(actor, AuditLog.ACCOUNT_APPROVED, a.getAccountNumber(),
                        nameOf(a), "Account approved, KYC (NID) required from customer");
                return true;
            }
        }
        return false;
    }

    public synchronized boolean rejectAccount(String accountNumber, String reason, User actor) {
        List<Account> accounts = storage.loadAccounts();
        for (int i = 0; i < accounts.size(); i++) {
            Account a = accounts.get(i);
            if (a.getAccountNumber().equalsIgnoreCase(accountNumber)) {
                if (!a.reject()) {
                    return false;
                }
                storage.saveAccounts(accounts);
                auditService.record(actor, AuditLog.ACCOUNT_REJECTED, a.getAccountNumber(),
                        nameOf(a), reasonText(reason));
                return true;
            }
        }
        return false;
    }

    // customer submit nid kyc
    public synchronized void submitKyc(Customer customer, String nid) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }
        if (!util.InputValidator.isValidNid(nid)) {
            throw new IllegalArgumentException("NID number must be 10, 13 or 17 digits.");
        }
        String cleanNid = util.InputValidator.normalizeNid(nid);

        List<Account> accounts = storage.loadAccounts();
        Account account = null;
        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).getAccountNumber().equalsIgnoreCase(customer.getAccountNumber())) {
                account = accounts.get(i);
                break;
            }
        }
        if (account == null || !account.isKycRequired()) {
            throw new IllegalStateException("KYC cannot be submitted for this account right now.");
        }

        List<User> users = storage.loadUsers();
        Customer stored = null;
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u instanceof Customer) {
                Customer c = (Customer) u;
                if (c.getUserId().equals(customer.getUserId())) {
                    stored = c;
                } else if (cleanNid.equals(c.getNidNumber())) {
                    throw new IllegalArgumentException("This NID number is already used by another customer.");
                }
            }
        }
        if (stored == null) {
            throw new IllegalStateException("Customer record not found.");
        }

        String now = DateUtil.now();
        stored.setNidNumber(cleanNid);
        stored.setKycStatus(Customer.KYC_PENDING);
        stored.setKycSubmittedAt(now);
        stored.setKycReviewedAt(null);
        stored.setKycRemark(null);
        storage.saveUsers(users);

        account.completeKycSubmission();
        storage.saveAccounts(accounts);

        customer.setNidNumber(cleanNid);
        customer.setKycStatus(Customer.KYC_PENDING);
        customer.setKycSubmittedAt(now);
        customer.setKycReviewedAt(null);
        customer.setKycRemark(null);

        auditService.record(customer, AuditLog.KYC_SUBMITTED, account.getAccountNumber(),
                customer.getFullName(), "NID submitted, account activated, KYC waiting for admin review");
    }

    // status pending, verified, rejected
    public List<Customer> getCustomersByKycStatus(String status) {
        List<Customer> result = new ArrayList<>();
        List<User> users = storage.loadUsers();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (!(u instanceof Customer)) continue;
            Customer c = (Customer) u;
            if (Customer.KYC_NOT_SUBMITTED.equals(c.getKycStatus())) continue;
            if (status == null || "ALL".equalsIgnoreCase(status) || status.equalsIgnoreCase(c.getKycStatus())) {
                result.add(c);
            }
        }
        return result;
    }

    public synchronized boolean approveKyc(String customerId, User actor) {
        List<User> users = storage.loadUsers();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u instanceof Customer && u.getUserId().equals(customerId)) {
                Customer c = (Customer) u;
                if (!Customer.KYC_PENDING.equals(c.getKycStatus())) {
                    return false;
                }
                c.setKycStatus(Customer.KYC_VERIFIED);
                c.setKycReviewedAt(DateUtil.now());
                c.setKycRemark(null);
                storage.saveUsers(users);
                auditService.record(actor, AuditLog.KYC_APPROVED, c.getAccountNumber(),
                        c.getFullName(), "KYC verified");
                return true;
            }
        }
        return false;
    }

    // rejected kyc customer must submit again
    public synchronized boolean rejectKyc(String customerId, String reason, User actor) {
        List<User> users = storage.loadUsers();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u instanceof Customer && u.getUserId().equals(customerId)) {
                Customer c = (Customer) u;
                if (!Customer.KYC_PENDING.equals(c.getKycStatus())) {
                    return false;
                }
                c.setKycStatus(Customer.KYC_REJECTED);
                c.setKycReviewedAt(DateUtil.now());
                c.setKycRemark(reasonText(reason));
                storage.saveUsers(users);

                List<Account> accounts = storage.loadAccounts();
                for (int j = 0; j < accounts.size(); j++) {
                    Account a = accounts.get(j);
                    if (a.getAccountNumber().equalsIgnoreCase(c.getAccountNumber())) {
                        if (a.requireKyc()) {
                            storage.saveAccounts(accounts);
                        }
                        break;
                    }
                }
                auditService.record(actor, AuditLog.KYC_REJECTED, c.getAccountNumber(),
                        c.getFullName(), reasonText(reason));
                return true;
            }
        }
        return false;
    }

    private String nameOf(Account a) {
        Customer c = getCustomerById(a.getCustomerId());
        return c != null ? c.getFullName() : "N/A";
    }

    private String reasonText(String reason) {
        return (reason == null || reason.trim().isEmpty()) ? "No reason given" : reason.trim();
    }

    public synchronized boolean closeAccount(String accountNumber, String reason, User actor) {
        List<Account> accounts = storage.loadAccounts();
        Account target = null;

        for (int i = 0; i < accounts.size(); i++) {
            Account a = accounts.get(i);
            if (a.getAccountNumber().equalsIgnoreCase(accountNumber)) {
                if (a.isClosed()) {
                    return false;
                }
                a.closeAccount();
                target = a;
                break;
            }
        }

        if (target != null) {
            storage.saveAccounts(accounts);
            auditService.record(actor, AuditLog.ACCOUNT_CLOSED, target.getAccountNumber(),
                    nameOf(target), reasonText(reason));
            return true;
        }
        return false;
    }

    public synchronized boolean freezeAccount(String accountNumber, String reason, User actor) {
        return changeFreezeState(accountNumber, true, reason, actor);
    }

    public synchronized boolean unfreezeAccount(String accountNumber, String reason, User actor) {
        return changeFreezeState(accountNumber, false, reason, actor);
    }

    // logic for freeze and unfreeze
    private boolean changeFreezeState(String accountNumber, boolean freeze, String reason, User actor) {
        List<Account> accounts = storage.loadAccounts();
        Account target = null;
        boolean changed = false;

        for (int i = 0; i < accounts.size(); i++) {
            Account a = accounts.get(i);
            if (a.getAccountNumber().equalsIgnoreCase(accountNumber)) {
                target = a;
                changed = freeze ? a.freeze() : a.unfreeze();
                break;
            }
        }

        if (changed) {
            storage.saveAccounts(accounts);
            auditService.record(actor,
                    freeze ? AuditLog.ACCOUNT_FROZEN : AuditLog.ACCOUNT_UNFROZEN,
                    target.getAccountNumber(), nameOf(target), reasonText(reason));
        }
        return changed;
    }

    public synchronized boolean setCustomerBlocked(String customerId, boolean blocked, String reason, User actor) {
        List<User> users = storage.loadUsers();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u.getUserId().equals(customerId) && u instanceof Customer) {
                if (u.isBlocked() == blocked) {
                    return false;
                }
                u.setBlocked(blocked);
                storage.saveUsers(users);
                Customer c = (Customer) u;
                auditService.record(actor,
                        blocked ? AuditLog.CUSTOMER_BLOCKED : AuditLog.CUSTOMER_UNBLOCKED,
                        c.getAccountNumber(), c.getFullName(), reasonText(reason));
                return true;
            }
        }
        return false;
    }

    public synchronized void updateAccount(Account account) {
        List<Account> accounts = storage.loadAccounts();
        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).getAccountNumber().equalsIgnoreCase(account.getAccountNumber())) {
                accounts.set(i, account);
                storage.saveAccounts(accounts);
                return;
            }
        }
    }
}
