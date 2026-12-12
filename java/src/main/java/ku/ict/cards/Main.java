package ku.ict.cards;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Credit Card Registry | 1. PostgreSQL  2. MongoDB");
            String choice = scanner.nextLine().trim();
            // Only the object creation differs; ClientService is unchanged.
            ICreditCardRepository repository;
            if (choice.equals("1")) {
                repository = new PostgresCreditCardRepository(
                        env("PG_URL", "jdbc:postgresql://localhost:5432/bankdb"),
                        env("PG_USER", "lectureuser"), env("PG_PASSWORD", "lecturepassword"));
            } else if (choice.equals("2")) {
                repository = new MongoCreditCardRepository(env("MONGO_URI",
                        "mongodb://localhost:27017/?serverSelectionTimeoutMS=5000"));
            } else {
                System.out.println("Invalid database choice");
                return;
            }
            try (repository) {
                System.out.println("Connected to " + (choice.equals("1") ? "PostgreSQL" : "MongoDB"));
                ClientService service = new ClientService(repository);
                service.run(scanner);
            }
        } catch (Exception e) {
            System.err.println("Application error: " + e.getMessage());
        }
    }

    static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null ? fallback : value;
    }
}
