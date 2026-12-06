import gui.LoginFrame;
import javax.swing.*;
import service.AccountService;
import service.AuthService;
import service.BankService;
import service.TransactionService;
import storage.JsonStorage;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("System look and feel unavailable: " + e.getMessage());
        }

        JsonStorage storage = new JsonStorage();
        TransactionService transactionService = new TransactionService(storage);
        AccountService accountService = new AccountService(storage, transactionService);
        BankService bankService = new BankService(accountService, transactionService);
        AuthService authService = new AuthService(storage, accountService);

        accountService.getAuditService().migrateLegacyTransactionEvents();

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(bankService, authService);
            loginFrame.setVisible(true);
        });
    }
}
