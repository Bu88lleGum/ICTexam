package ku.ict.cards;

// Standalone test: no database or external test library is required.
public class ModelTest {
    private static int passed;
    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("Check failed");
        passed++;
    }
    private static void reject(Runnable action) {
        try { action.run(); } catch (IllegalArgumentException e) { passed++; return; }
        throw new AssertionError("Invalid card accepted");
    }
    public static void main(String[] args) {
        CreditCard c = new CreditCard(1, " Demo Alice ", "0042", 1000, "ACTIVE");
        check(new CreditCard("Demo", "0042", 1, "ACTIVE").getId() == 0);
        check(c.getId() == 1); check(c.getHolderName().equals("Demo Alice"));
        check(c.getLastFour().equals("0042")); check(c.getCreditLimit() == 1000);
        check(c.getStatus().equals("ACTIVE")); check(c.toString().contains("**** 0042"));
        reject(() -> new CreditCard(0, "Demo", "0042", 1, "ACTIVE"));
        reject(() -> new CreditCard(1, " ", "0042", 1, "ACTIVE"));
        reject(() -> new CreditCard(1, "Demo", "42", 1, "ACTIVE"));
        reject(() -> new CreditCard(1, "Demo", "0042", -1, "ACTIVE"));
        reject(() -> new CreditCard(1, "Demo", "0042", 1, "UNKNOWN"));
        System.out.println("Model checks passed: " + passed);
    }
}
