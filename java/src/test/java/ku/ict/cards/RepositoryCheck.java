package ku.ict.cards;

// Integration check: exactly the same algorithm is used for both databases.
public class RepositoryCheck {
    public static void main(String[] args) throws Exception {
        try (ICreditCardRepository pg = new PostgresCreditCardRepository(
                Main.env("PG_URL", "jdbc:postgresql://localhost:5432/bankdb"),
                Main.env("PG_USER", "lectureuser"), Main.env("PG_PASSWORD", "lecturepassword"))) {
            verify(pg, "PostgreSQL");
        }
        try (ICreditCardRepository mongo = new MongoCreditCardRepository(
                Main.env("MONGO_URI", "mongodb://localhost:27017/?serverSelectionTimeoutMS=5000"))) {
            verify(mongo, "MongoDB");
        }
    }
    private static void check(boolean ok) { if (!ok) throw new AssertionError("CRUD check failed"); }
    private static void verify(ICreditCardRepository repository, String name) throws Exception {
        int id = 1000000 + new java.util.Random().nextInt(1000000000);
        check(repository.findById(id) == null);
        CreditCard card = new CreditCard(id, "Demo Java Test", "0042", 1000, "ACTIVE");
        repository.save(card);
        try {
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
