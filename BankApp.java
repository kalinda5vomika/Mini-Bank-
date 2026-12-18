import java.math.BigDecimal;
import java.util.*;

public class BankApp {

    // ---- Account: holds balance and history ----
    static class Account {
        private final String id;
        private final String owner;
        private BigDecimal balance = BigDecimal.ZERO;
        private final List<String> history = new ArrayList<>();

        Account(String id, String owner) {
            this.id = id;
            this.owner = owner;
        }

        String getId() { return id; }
        String getOwner() { return owner; }
        BigDecimal getBalance() { return balance; }
        List<String> getHistory() { return history; }

        void deposit(BigDecimal amount) {
            checkPositive(amount);
            balance = balance.add(amount);
            history.add("Deposit   +" + amount);
        }

        void withdraw(BigDecimal amount) {
            checkPositive(amount);
            if (amount.compareTo(balance) > 0) {
                throw new IllegalStateException("Insufficient funds");
            }
            balance = balance.subtract(amount);
            history.add("Withdraw  -" + amount);
        }

        private void checkPositive(BigDecimal amount) {
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Amount must be greater than 0");
            }
        }
    }

    // ---- Bank: manages all accounts ----
    static class Bank {
        private final Map<String, Account> accounts = new HashMap<>();
        private int nextId = 1001;

        Account open(String owner) {
            Account acc = new Account(String.valueOf(nextId++), owner);
            accounts.put(acc.getId(), acc);
            return acc;
        }

        Account find(String id) {
            Account acc = accounts.get(id);
            if (acc == null) throw new NoSuchElementException("Account not found: " + id);
            return acc;
        }

        void transfer(String fromId, String toId, BigDecimal amount) {
            if (fromId.equals(toId)) throw new IllegalArgumentException("Cannot transfer to the same account");
            Account from = find(fromId);
            Account to = find(toId);
            from.withdraw(amount);
            to.deposit(amount);
            from.getHistory().add("  (transfer to " + toId + ")");
            to.getHistory().add("  (transfer from " + fromId + ")");
        }
    }

    // ---- Console menu ----
    public static void main(String[] args) {
        Bank bank = new Bank();
        Scanner in = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Mini Bank ===");
            System.out.println("1) Open account");
            System.out.println("2) Deposit");
            System.out.println("3) Withdraw");
            System.out.println("4) Transfer");
            System.out.println("5) Balance & history");
            System.out.println("0) Exit");
            System.out.print("Choose: ");

            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Owner name: ");
                        Account a = bank.open(in.nextLine().trim());
                        System.out.println("Created account " + a.getId() + " for " + a.getOwner());
                    }
                    case "2" -> {
                        Account a = bank.find(ask(in, "Account ID: "));
                        a.deposit(new BigDecimal(ask(in, "Amount: ")));
                        System.out.println("New balance: " + a.getBalance());
                    }
                    case "3" -> {
                        Account a = bank.find(ask(in, "Account ID: "));
                        a.withdraw(new BigDecimal(ask(in, "Amount: ")));
                        System.out.println("New balance: " + a.getBalance());
                    }
                    case "4" -> {
                        String from = ask(in, "From account ID: ");
                        String to = ask(in, "To account ID: ");
                        bank.transfer(from, to, new BigDecimal(ask(in, "Amount: ")));
                        System.out.println("Transfer complete.");
                    }
                    case "5" -> {
                        Account a = bank.find(ask(in, "Account ID: "));
                        System.out.println(a.getOwner() + " | Balance: " + a.getBalance());
                        a.getHistory().forEach(System.out::println);
                    }
                    case "0" -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: please enter a valid number.");
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static String ask(Scanner in, String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }
}
