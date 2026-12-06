package service;

import model.AuditLog;
import model.Customer;
import model.Transaction;
import model.User;
import storage.JsonStorage;
import util.DateUtil;
import util.IDGenerator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// writes and read audit log
public class AuditService {
    private final JsonStorage storage;

    public AuditService(JsonStorage storage) {
        this.storage = storage;
    }

    public synchronized AuditLog record(User actor, String action, String accountNumber, String targetName, String details) {
        AuditLog log = new AuditLog(
                IDGenerator.generateAuditId(),
                DateUtil.now(),
                action,
                accountNumber != null && !accountNumber.isEmpty() ? accountNumber : "-",
                targetName != null ? targetName : "-",
                actor != null ? actor.getUserId() : "SYSTEM",
                actor != null ? (actor.getFullName() != null ? actor.getFullName() : actor.getUsername()) : "System",
                actor != null ? actor.getRole() : "SYSTEM",
                details != null ? details : "-"
        );
        List<AuditLog> logs = storage.loadAuditLogs();
        logs.add(log);
        storage.saveAuditLogs(logs);
        return log;
    }

    public List<AuditLog> getAll() {
        List<AuditLog> copy = new ArrayList<>(storage.loadAuditLogs());
        Collections.reverse(copy);
        return copy;
    }

    public List<AuditLog> getByUser(String userId, int limit) {
        List<AuditLog> result = new ArrayList<>();
        List<AuditLog> lList = getAll();
        for (int i = 0; i < lList.size(); i++) {
            AuditLog l = lList.get(i);
            if (userId != null && userId.equals(l.getPerformedById())) {
                result.add(l);
                if (result.size() >= limit) break;
            }
        }
        return result;
    }

    public synchronized int migrateLegacyTransactionEvents() {
        List<Transaction> txns = storage.loadTransactions();
        List<Transaction> keep = new ArrayList<>();
        List<AuditLog> logs = storage.loadAuditLogs();
        List<User> users = storage.loadUsers();
        int moved = 0;

        for (int i = 0; i < txns.size(); i++) {
            Transaction t = txns.get(i);
            if (t.getType() != null && t.getType().startsWith("ACCOUNT_")) {
                String name = "-";
                for (int j = 0; j < users.size(); j++) {
                    User u = users.get(j);
                    if (u instanceof Customer && t.getAccountNumber() != null
                            && t.getAccountNumber().equalsIgnoreCase(((Customer) u).getAccountNumber())) {
                        name = u.getFullName();
                        break;
                    }
                }
                logs.add(new AuditLog(IDGenerator.generateAuditId(), t.getDateTime(), t.getType(),
                        t.getAccountNumber(), name, "UNKNOWN", "Unknown (before audit log)", "-",
                        t.getDescription()));
                moved++;
            } else {
                keep.add(t);
            }
        }

        if (moved > 0) {
            storage.saveAuditLogs(logs);
            storage.saveTransactions(keep);
        }
        return moved;
    }
}
