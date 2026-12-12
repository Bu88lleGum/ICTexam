package ku.ict.cards;

import java.util.List;
import java.util.Scanner;

// The client uses the interface, not a specific database implementation.
public class ClientService {
    private final ICreditCardRepository repository;

    public ClientService(ICreditCardRepository repository) {
        this.repository = repository;
    }

    public void run(Scanner scanner) {
        while (true) {
            System.out.println("\n1. Create  2. Find by ID  3. List  4. Update  5. Delete  0. Exit");
            if (!scanner.hasNextLine()) return;
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        System.out.println("Created: " + repository.save(inputCard(scanner, 0)));
                        break;
                    case "2":
                        CreditCard card = repository.findById(readId(scanner));
                        System.out.println(card == null ? "Not found" : card);
                        break;
                    case "3":
                        List<CreditCard> cards = repository.findAll();
                        if (cards.isEmpty()) System.out.println("No cards");
                        for (CreditCard item : cards) System.out.println(item);
                        break;
                    case "4":
                        int id = readId(scanner);
                        if (repository.findById(id) == null) System.out.println("Not found");
                        else System.out.println(repository.update(inputCard(scanner, id)) ? "Updated" : "Not found");
                        break;
                    case "5":
                        System.out.println(repository.deleteById(readId(scanner)) ? "Deleted" : "Not found");
                        break;
                    case "0": return;
                    default: System.out.println("Choose 0-5");
                }
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private int readId(Scanner scanner) {
        System.out.print("ID: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        if (id <= 0) throw new IllegalArgumentException("ID must be positive");
        return id;
    }

    private CreditCard inputCard(Scanner scanner, int id) {
        System.out.print("Holder name (fictional): ");
        String name = scanner.nextLine();
        System.out.print("Last four digits: ");
        String lastFour = scanner.nextLine().trim();
        System.out.print("Credit limit (whole KZT): ");
        int limit = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Status (ACTIVE/BLOCKED): ");
        String status = scanner.nextLine().trim().toUpperCase(java.util.Locale.ROOT);
        return id == 0 ? new CreditCard(name, lastFour, limit, status)
                : new CreditCard(id, name, lastFour, limit, status);
    }
}
