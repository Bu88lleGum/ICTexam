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
                        env("PG_URL", "jdbc:postgresql://127.0.0.1:5432/bankdb"),
                        env("PG_USER", "postgres"), requiredEnv("PG_PASSWORD"));
            } else if (choice.equals("2")) {
                repository = new MongoCreditCardRepository(requiredEnv("MONGO_URI"));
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
        return value == null || value.isBlank() ? fallback : value;
    }

    static String requiredEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("Set " + name + " in IntelliJ Environment variables");
        return value;
    }
}
