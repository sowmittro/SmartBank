package util;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

// generate unique id and account number
public class IDGenerator {
    private static final Random RANDOM = new Random();
    private static final AtomicLong SEQUENCE = new AtomicLong(System.currentTimeMillis() % 100000);

    private IDGenerator() {
    }

    public static synchronized String generateAccountNumber() {
        int randomPart = 100000 + RANDOM.nextInt(900000);
        long seq = (SEQUENCE.incrementAndGet() % 900) + 100;
        return "10" + seq + randomPart;
    }

    public static synchronized String generateTransactionId() {
        long timestamp = System.currentTimeMillis() % 1000000;
        int random = 1000 + RANDOM.nextInt(9000);
        return "TXN" + timestamp + random;
    }

    public static synchronized String generateAuditId() {
        return "AUD" + SEQUENCE.incrementAndGet() + (100 + RANDOM.nextInt(900));
    }

    public static synchronized String generateStaffId() {
        int random = 1000 + RANDOM.nextInt(9000);
        return "STF-" + random;
    }

    public static synchronized String generateCustomerId() {
        int random = 1000 + RANDOM.nextInt(9000);
        return "SMT-" + random;
    }
}
