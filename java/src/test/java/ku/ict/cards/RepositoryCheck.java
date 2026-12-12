package ku.ict.cards;

// Integration check: exactly the same algorithm is used for both databases.
public class RepositoryCheck {
    public static void main(String[] args) throws Exception {
        try (ICreditCardRepository pg = new PostgresCreditCardRepository(
                Main.env("PG_URL", "jdbc:postgresql://127.0.0.1:5432/bankdb"),
                Main.env("PG_USER", "postgres"), Main.requiredEnv("PG_PASSWORD"))) {
            verify(pg, "PostgreSQL");
        }
        try (ICreditCardRepository mongo = new MongoCreditCardRepository(
                Main.requiredEnv("MONGO_URI"))) {
            verify(mongo, "MongoDB");
        }
    }
    private static void check(boolean ok) { if (!ok) throw new AssertionError("CRUD check failed"); }
    private static void verify(ICreditCardRepository repository, String name) throws Exception {
        CreditCard card = repository.save(new CreditCard("Demo Java Test", "0042", 1000, "ACTIVE"));
        int id = card.getId();
        try {
            check(id > 0);
            CreditCard second = repository.save(new CreditCard("Demo Java Test", "0042", 1000, "ACTIVE"));
            try { check(second.getId() > id); }
            finally { repository.deleteById(second.getId()); }
            CreditCard saved = repository.findById(id);
            check(saved != null && saved.getLastFour().equals("0042"));
            check(repository.findAll().stream().anyMatch(c -> c.getId() == id));
            check(repository.update(new CreditCard(id, "Demo Java Test", "0042", 2000, "BLOCKED")));
            check(repository.findById(id).getCreditLimit() == 2000);
            check(repository.findById(id).getStatus().equals("BLOCKED"));
            check(repository.deleteById(id));
            check(repository.findById(id) == null);
            check(!repository.deleteById(id));
            check(!repository.update(card));
            System.out.println(name + ": CRUD integration checks passed");
        } finally { repository.deleteById(id); }
    }
}
