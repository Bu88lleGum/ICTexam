package ku.ict.cards;

// A fictional credit card record. No full card number, PIN or CVV is stored.
public class CreditCard {
    private final int id;
    private final String holderName;
    private final String lastFour;
    private final int creditLimit;
    private final String status;

    public CreditCard(int id, String holderName, String lastFour, int creditLimit, String status) {
        this(id, holderName, lastFour, creditLimit, status, false);
    }

    // New records have no database ID yet.
    public CreditCard(String holderName, String lastFour, int creditLimit, String status) {
        this(0, holderName, lastFour, creditLimit, status, true);
    }

    private CreditCard(int id, String holderName, String lastFour, int creditLimit, String status, boolean newCard) {
        if (!newCard && id <= 0) throw new IllegalArgumentException("ID must be positive");
        if (holderName == null || holderName.trim().isEmpty() || holderName.trim().length() > 100)
            throw new IllegalArgumentException("Holder name must contain 1-100 characters");
        if (lastFour == null || !lastFour.matches("[0-9]{4}"))
            throw new IllegalArgumentException("Last four must contain exactly four digits");
        if (creditLimit < 0) throw new IllegalArgumentException("Credit limit cannot be negative");
        if (!"ACTIVE".equals(status) && !"BLOCKED".equals(status))
            throw new IllegalArgumentException("Status must be ACTIVE or BLOCKED");
        this.id = id;
        this.holderName = holderName.trim();
        this.lastFour = lastFour;
        this.creditLimit = creditLimit;
        this.status = status;
    }

    public int getId() { return id; }
    public String getHolderName() { return holderName; }
    public String getLastFour() { return lastFour; }
    public int getCreditLimit() { return creditLimit; }
    public String getStatus() { return status; }

    @Override
    public String toString() {
        return id + " | " + holderName + " | **** " + lastFour
                + " | " + creditLimit + " KZT | " + status;
    }
}
