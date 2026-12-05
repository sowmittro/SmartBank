package storage;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import model.*;
import util.DateUtil;
import util.IDGenerator;
import util.PasswordUtil;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// reads and writes data
public class JsonStorage {
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + File.separator + "users.json";
    private static final String ACCOUNTS_FILE = DATA_DIR + File.separator + "accounts.json";
    private static final String TRANSACTIONS_FILE = DATA_DIR + File.separator + "transactions.json";
    private static final String AUDIT_FILE = DATA_DIR + File.separator + "audit.json";

    private final Gson gson;
    private final Object fileLock = new Object();

    public JsonStorage() {
        GsonBuilder builder = new GsonBuilder().setPrettyPrinting();
        builder.registerTypeAdapter(User.class, new JsonDeserializer<User>() {
            @Override
            public User deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                    throws JsonParseException {
                JsonObject jsonObject = json.getAsJsonObject();
                JsonElement roleElement = jsonObject.get("role");
                String role = roleElement != null ? roleElement.getAsString() : "CUSTOMER";

                if ("ADMIN".equalsIgnoreCase(role)) {
                    return context.deserialize(json, Admin.class);
                } else if ("STAFF".equalsIgnoreCase(role)) {
                    return context.deserialize(json, Staff.class);
                } else {
                    return context.deserialize(json, Customer.class);
                }
            }
        });
        this.gson = builder.create();
        initializeFiles();
    }

    public void initializeFiles() {
        synchronized (fileLock) {
            try {
                File dir = new File(DATA_DIR);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                ensureFileExists(USERS_FILE, "[]");
                ensureFileExists(ACCOUNTS_FILE, "[]");
                ensureFileExists(TRANSACTIONS_FILE, "[]");
                ensureFileExists(AUDIT_FILE, "[]");
                seedDefaultAdminIfEmpty();
            } catch (Exception e) {
                System.err.println("Error initializing storage files: " + e.getMessage());
            }
        }
    }

    private void ensureFileExists(String filePath, String defaultContent) throws IOException {
        File file = new File(filePath);
        if (!file.exists() || file.length() == 0) {
            try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                writer.write(defaultContent);
            }
        }
    }

    // add default admin
    private void seedDefaultAdminIfEmpty() {
        List<User> users = loadUsers();
        boolean hasAdmin = false;
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if ("ADMIN".equalsIgnoreCase(u.getRole())) {
                hasAdmin = true;
                break;
            }
        }

        if (!hasAdmin) {
            String adminId = "ADM-001";
            String passwordHash = PasswordUtil.hashPassword("sowmittro119");
            Admin defaultAdmin = new Admin(
                    adminId,
                    "sowmittro",
                    passwordHash,
                    "System Administrator",
                    "admin@smartbank.com",
                    "01700000000",
                    "Headquarters"
            );
            users.add(defaultAdmin);
            saveUsers(users);
            System.out.println("Default system administrator account created.");
        }
    }

    public List<User> loadUsers() {
        synchronized (fileLock) {
            try {
                File file = new File(USERS_FILE);
                if (!file.exists() || file.length() == 0) {
                    return new ArrayList<>();
                }
                try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
                    Type listType = new TypeToken<ArrayList<User>>() {}.getType();
                    List<User> users = gson.fromJson(reader, listType);
                    return users != null ? users : new ArrayList<>();
                }
            } catch (Exception e) {
                System.err.println("Error loading users: " + e.getMessage());
                return new ArrayList<>();
            }
        }
    }

    public boolean saveUsers(List<User> users) {
        synchronized (fileLock) {
            try {
                try (Writer writer = new OutputStreamWriter(new FileOutputStream(USERS_FILE), StandardCharsets.UTF_8)) {
                    gson.toJson(users, writer);
                    return true;
                }
            } catch (Exception e) {
                System.err.println("Error saving users: " + e.getMessage());
                return false;
            }
        }
    }

    public List<Account> loadAccounts() {
        synchronized (fileLock) {
            try {
                File file = new File(ACCOUNTS_FILE);
                if (!file.exists() || file.length() == 0) {
                    return new ArrayList<>();
                }
                try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
                    Type listType = new TypeToken<ArrayList<Account>>() {}.getType();
                    List<Account> accounts = gson.fromJson(reader, listType);
                    return accounts != null ? accounts : new ArrayList<>();
                }
            } catch (Exception e) {
                System.err.println("Error loading accounts: " + e.getMessage());
                return new ArrayList<>();
            }
        }
    }

    public boolean saveAccounts(List<Account> accounts) {
        synchronized (fileLock) {
            try {
                try (Writer writer = new OutputStreamWriter(new FileOutputStream(ACCOUNTS_FILE), StandardCharsets.UTF_8)) {
                    gson.toJson(accounts, writer);
                    return true;
                }
            } catch (Exception e) {
                System.err.println("Error saving accounts: " + e.getMessage());
                return false;
            }
        }
    }

    public List<Transaction> loadTransactions() {
        synchronized (fileLock) {
            try {
                File file = new File(TRANSACTIONS_FILE);
                if (!file.exists() || file.length() == 0) {
                    return new ArrayList<>();
                }
                try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
                    Type listType = new TypeToken<ArrayList<Transaction>>() {}.getType();
                    List<Transaction> transactions = gson.fromJson(reader, listType);
                    return transactions != null ? transactions : new ArrayList<>();
                }
            } catch (Exception e) {
                System.err.println("Error loading transactions: " + e.getMessage());
                return new ArrayList<>();
            }
        }
    }

    public boolean saveTransactions(List<Transaction> transactions) {
        synchronized (fileLock) {
            try {
                try (Writer writer = new OutputStreamWriter(new FileOutputStream(TRANSACTIONS_FILE), StandardCharsets.UTF_8)) {
                    gson.toJson(transactions, writer);
                    return true;
                }
            } catch (Exception e) {
                System.err.println("Error saving transactions: " + e.getMessage());
                return false;
            }
        }
    }

    public List<AuditLog> loadAuditLogs() {
        synchronized (fileLock) {
            try {
                File file = new File(AUDIT_FILE);
                if (!file.exists() || file.length() == 0) {
                    return new ArrayList<>();
                }
                try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
                    Type listType = new TypeToken<ArrayList<AuditLog>>() {}.getType();
                    List<AuditLog> logs = gson.fromJson(reader, listType);
                    return logs != null ? logs : new ArrayList<>();
                }
            } catch (Exception e) {
                System.err.println("Error loading audit logs: " + e.getMessage());
                return new ArrayList<>();
            }
        }
    }

    public boolean saveAuditLogs(List<AuditLog> logs) {
        synchronized (fileLock) {
            try {
                try (Writer writer = new OutputStreamWriter(new FileOutputStream(AUDIT_FILE), StandardCharsets.UTF_8)) {
                    gson.toJson(logs, writer);
                    return true;
                }
            } catch (Exception e) {
                System.err.println("Error saving audit logs: " + e.getMessage());
                return false;
            }
        }
    }
}
