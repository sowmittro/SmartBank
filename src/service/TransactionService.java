package service;

import model.Transaction;
import storage.JsonStorage;
import util.DateUtil;
import util.IDGenerator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// store transaction
public class TransactionService {
    private final JsonStorage storage;

    public TransactionService(JsonStorage storage) {
        this.storage = storage;
    }

    public synchronized Transaction recordTransaction(String accountNumber, String type, double amount, String description, String status) {
        String txnId = IDGenerator.generateTransactionId();
        String timestamp = DateUtil.now();

        Transaction txn = new Transaction(txnId, accountNumber, type, amount, timestamp, description, status);
        List<Transaction> transactions = storage.loadTransactions();
        transactions.add(txn);
        storage.saveTransactions(transactions);
        return txn;
    }

    private static boolean isMoneyTransaction(Transaction t) {
        String type = t.getType();
        return Transaction.TYPE_DEPOSIT.equals(type)
                || Transaction.TYPE_WITHDRAW.equals(type)
                || Transaction.TYPE_TRANSFER_IN.equals(type)
                || Transaction.TYPE_TRANSFER_OUT.equals(type);
    }

    public List<Transaction> getTransactionsByAccount(String accountNumber) {
        if (accountNumber == null) return new ArrayList<>();

        List<Transaction> all = storage.loadTransactions();
        List<Transaction> result = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            Transaction t = all.get(i);
            if (accountNumber.equalsIgnoreCase(t.getAccountNumber()) && isMoneyTransaction(t)) {
                result.add(t);
            }
        }
        Collections.reverse(result);
        return result;
    }

    public List<Transaction> getAllTransactions() {
        List<Transaction> copy = new ArrayList<>();
        List<Transaction> tList = storage.loadTransactions();
        for (int i = 0; i < tList.size(); i++) {
            Transaction t = tList.get(i);
            if (isMoneyTransaction(t)) {
                copy.add(t);
            }
        }
        Collections.reverse(copy);
        return copy;
    }

    public List<Transaction> getRecentTransactions(int limit) {
        List<Transaction> all = getAllTransactions();
        if (all.size() <= limit) {
            return all;
        }
        return new ArrayList<>(all.subList(0, limit));
    }
}
