package service;

import model.Account;
import model.PaymentDetails;
import model.PaymentMethod;
import model.Transaction;

import java.util.List;

// deposit and withdrawal operation
public class BankService {
    private final AccountService accountService;
    private final TransactionService transactionService;

    public BankService(AccountService accountService, TransactionService transactionService) {
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    // updates the balance and records the transaction
    public synchronized boolean deposit(String accountNumber, double amount, String description) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }

        Account account = accountService.getAccountByNumber(accountNumber);
        if (account == null) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }

        else if (!account.isActive()) {
            throw new IllegalStateException("Cannot deposit: this account is " + account.getBlockedReason() + ".");
        }

        boolean success = account.deposit(amount);
        if (success) {
            accountService.updateAccount(account);
            String desc = (description != null && !description.trim().isEmpty())
                    ? description.trim()
                    : "Cash Deposit";
            transactionService.recordTransaction(
                    accountNumber,
                    Transaction.TYPE_DEPOSIT,
                    amount,
                    desc,
                    Transaction.STATUS_SUCCESS
            );
            return true;
        } else {
            transactionService.recordTransaction(
                    accountNumber,
                    Transaction.TYPE_DEPOSIT,
                    amount,
                    "Failed Deposit Attempt",
                    Transaction.STATUS_FAILED
            );
            return false;
        }
    }

    public synchronized boolean depositVia(String accountNumber, double amount,
                                           PaymentDetails source, String note) {
        if (source == null || source.getMethod() == PaymentMethod.BANK) {
            return deposit(accountNumber, amount, note);
        }
        source.validateAsSource();

        String desc = "Deposit via " + source.maskedReference();
        if (note != null && !note.trim().isEmpty()) {
            desc += " (" + note.trim() + ")";
        }
        return deposit(accountNumber, amount, desc);
    }

    public synchronized boolean transferExternal(String senderAccountNum, double amount,
                                                 PaymentDetails recipient, String note) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero.");
        }
        else if (recipient == null) {
            throw new IllegalArgumentException("Recipient details are required.");
        }
        recipient.validateAsRecipient();

        Account sender = accountService.getAccountByNumber(senderAccountNum);
        if (sender == null) {
            throw new IllegalArgumentException("Sender account not found: " + senderAccountNum);
        }
        else if (!sender.isActive()) {
            throw new IllegalStateException("Your account is " + sender.getBlockedReason() + ". Transfer not permitted.");
        }

        String dest = recipient.maskedReference();
        if (sender.getBalance() < amount) {
            transactionService.recordTransaction(
                    senderAccountNum,
                    Transaction.TYPE_TRANSFER_OUT,
                    amount,
                    "Transfer to " + dest + " rejected: Insufficient funds",
                    Transaction.STATUS_FAILED
            );
            throw new IllegalArgumentException(
                    String.format("Insufficient balance for transfer. Available: Tk %.2f, Transfer: Tk %.2f",
                            sender.getBalance(), amount)
            );
        }

        if (!sender.withdraw(amount)) {
            throw new IllegalStateException("Internal error deducting from sender account.");
        }
        accountService.updateAccount(sender);

        String desc = "Transfer to " + dest;
        if (note != null && !note.trim().isEmpty()) {
            desc += " (" + note.trim() + ")";
        }
        transactionService.recordTransaction(
                senderAccountNum,
                Transaction.TYPE_TRANSFER_OUT,
                amount,
                desc,
                Transaction.STATUS_SUCCESS
        );
        return true;
    }

    public synchronized boolean withdraw(String accountNumber, double amount, String description) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }

        Account account = accountService.getAccountByNumber(accountNumber);
        if (account == null) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }

        else if (!account.isActive()) {
            throw new IllegalStateException("Cannot withdraw: this account is " + account.getBlockedReason() + ".");
        }

        else if (account.getBalance() < amount) {
            transactionService.recordTransaction(
                    accountNumber,
                    Transaction.TYPE_WITHDRAW,
                    amount,
                    "Withdrawal rejected: Insufficient balance",
                    Transaction.STATUS_FAILED
            );
            throw new IllegalArgumentException(
                    String.format("Insufficient balance. Available: Tk %.2f, Requested: Tk %.2f",
                            account.getBalance(), amount)
            );
        }

        boolean success = account.withdraw(amount);
        if (success) {
            accountService.updateAccount(account);
            String desc = (description != null && !description.trim().isEmpty())
                    ? description.trim()
                    : "Cash Withdrawal";
            transactionService.recordTransaction(
                    accountNumber,
                    Transaction.TYPE_WITHDRAW,
                    amount,
                    desc,
                    Transaction.STATUS_SUCCESS
            );
            return true;
        } else {
            transactionService.recordTransaction(
                    accountNumber,
                    Transaction.TYPE_WITHDRAW,
                    amount,
                    "Failed Withdrawal Attempt",
                    Transaction.STATUS_FAILED
            );
            return false;
        }
    }

    public synchronized boolean transfer(String senderAccountNum, String receiverAccountNum,
                                         double amount, String description) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero.");
        }

        else if (senderAccountNum == null || receiverAccountNum == null ||
            senderAccountNum.trim().equalsIgnoreCase(receiverAccountNum.trim())) {
            throw new IllegalArgumentException("Cannot transfer money to the same account.");
        }

        Account sender = accountService.getAccountByNumber(senderAccountNum);
        if (sender == null) {
            throw new IllegalArgumentException("Sender account not found: " + senderAccountNum);
        }
        else if (!sender.isActive()) {
            throw new IllegalStateException("Your account is " + sender.getBlockedReason() + ". Transfer not permitted.");
        }

        Account receiver = accountService.getAccountByNumber(receiverAccountNum);
        if (receiver == null) {
            transactionService.recordTransaction(
                    senderAccountNum,
                    Transaction.TYPE_TRANSFER_OUT,
                    amount,
                    "Transfer rejected: Receiver account " + receiverAccountNum + " not found",
                    Transaction.STATUS_FAILED
            );
            throw new IllegalArgumentException("Receiver account not found: " + receiverAccountNum);
        }
        else if (!receiver.isActive()) {
            transactionService.recordTransaction(
                    senderAccountNum,
                    Transaction.TYPE_TRANSFER_OUT,
                    amount,
                    "Transfer rejected: Receiver account is " + receiver.getBlockedReason(),
                    Transaction.STATUS_FAILED
            );
            throw new IllegalStateException("Receiver account is " + receiver.getBlockedReason() + ". Transfer not permitted.");
        }

        else if (sender.getBalance() < amount) {
            transactionService.recordTransaction(
                    senderAccountNum,
                    Transaction.TYPE_TRANSFER_OUT,
                    amount,
                    "Transfer rejected: Insufficient funds (Available: " + sender.getBalance() + ")",
                    Transaction.STATUS_FAILED
            );
            throw new IllegalArgumentException(
                    String.format("Insufficient balance for transfer. Available: Tk %.2f, Transfer: Tk %.2f",
                            sender.getBalance(), amount)
            );
        }

        boolean senderDeducted = sender.withdraw(amount);
        if (!senderDeducted) {
            throw new IllegalStateException("Internal error deducting from sender account.");
        }

        boolean receiverAdded = receiver.deposit(amount);
        if (!receiverAdded) {
            sender.deposit(amount);
            throw new IllegalStateException("Internal error depositing to receiver account. Rollback performed.");
        }

        accountService.updateAccount(sender);
        accountService.updateAccount(receiver);

        String note = (description != null && !description.trim().isEmpty()) ? description.trim() : "Funds Transfer";

        transactionService.recordTransaction(
                senderAccountNum,
                Transaction.TYPE_TRANSFER_OUT,
                amount,
                "Transfer to A/C " + receiverAccountNum + " (" + note + ")",
                Transaction.STATUS_SUCCESS
        );

        transactionService.recordTransaction(
                receiverAccountNum,
                Transaction.TYPE_TRANSFER_IN,
                amount,
                "Transfer from A/C " + senderAccountNum + " (" + note + ")",
                Transaction.STATUS_SUCCESS
        );

        return true;
    }

    public double getTotalBankBalance() {
        List<Account> accounts = accountService.getAllAccounts();
        double total = 0.0;
        for (int i = 0; i < accounts.size(); i++) {
            Account a = accounts.get(i);
            total += a.getBalance();
        }
        return total;
    }

    public int getTotalCustomers() {
        return accountService.getAllCustomers().size();
    }

    public int getTotalAccounts() {
        return accountService.getAllAccounts().size();
    }

    public int getTotalActiveAccounts() {
        int count = 0;
        List<Account> aList = accountService.getAllAccounts();
        for (int i = 0; i < aList.size(); i++) {
            Account a = aList.get(i);
            if (a.isActive()) {
                count++;
            }
        }
        return count;
    }

    public AccountService getAccountService() {
        return accountService;
    }

    public TransactionService getTransactionService() {
        return transactionService;
    }
}
