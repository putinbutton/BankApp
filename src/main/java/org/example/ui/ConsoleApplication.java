package org.example.ui;

import org.example.model.BankAccount;
import org.example.model.Transaction;
import org.example.repository.BankRepository;
import org.example.service.BankService;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Scanner;

public class ConsoleApplication {
    private final Scanner scanner = new Scanner(System.in);
    private final BankService bankService = new BankService(new BankRepository());

    public void start() {
        seedDemoData();
        boolean running = true;

        while (running) {
            printMenu();
            String option = scanner.nextLine();

            try {
                switch (option) {
                    case "1" -> createAccount();
                    case "2" -> deposit();
                    case "3" -> withdraw();
                    case "4" -> transfer();
                    case "5" -> showAccountDetails();
                    case "6" -> listAccounts();
                    case "7" -> running = false;
                    default -> System.out.println("Niepoprawna opcja. Sprobuj ponownie.");
                }
            } catch (IllegalArgumentException exception) {
                System.out.println("Blad: " + exception.getMessage());
            }

            System.out.println();
        }

        System.out.println("Dziekujemy za skorzystanie z Bank App.");
    }

    private void printMenu() {
        System.out.println("===== BANK APP =====");
        System.out.println("1. Utworz konto");
        System.out.println("2. Wplata");
        System.out.println("3. Wyplata");
        System.out.println("4. Przelew");
        System.out.println("5. Pokaz szczegoly konta");
        System.out.println("6. Lista wszystkich kont");
        System.out.println("7. Wyjscie");
        System.out.print("Wybierz opcje: ");
    }

    private void createAccount() {
        System.out.print("Podaj numer konta: ");
        String accountNumber = scanner.nextLine().trim();

        System.out.print("Podaj imie i nazwisko wlasciciela: ");
        String ownerName = scanner.nextLine().trim();

        BigDecimal initialBalance = readAmount("Podaj saldo poczatkowe: ");

        BankAccount account = bankService.createAccount(accountNumber, ownerName, initialBalance);
        System.out.println("Utworzono konto: " + account);
    }

    private void deposit() {
        System.out.print("Podaj numer konta: ");
        String accountNumber = scanner.nextLine().trim();
        BigDecimal amount = readAmount("Podaj kwote wplaty: ");

        bankService.deposit(accountNumber, amount);
        System.out.println("Wplata wykonana poprawnie.");
    }

    private void withdraw() {
        System.out.print("Podaj numer konta: ");
        String accountNumber = scanner.nextLine().trim();
        BigDecimal amount = readAmount("Podaj kwote wyplaty: ");

        bankService.withdraw(accountNumber, amount);
        System.out.println("Wyplata wykonana poprawnie.");
    }

    private void transfer() {
        System.out.print("Podaj numer konta nadawcy: ");
        String fromAccount = scanner.nextLine().trim();

        System.out.print("Podaj numer konta odbiorcy: ");
        String toAccount = scanner.nextLine().trim();

        BigDecimal amount = readAmount("Podaj kwote przelewu: ");

        bankService.transfer(fromAccount, toAccount, amount);
        System.out.println("Przelew wykonany poprawnie.");
    }

    private void showAccountDetails() {
        System.out.print("Podaj numer konta: ");
        String accountNumber = scanner.nextLine().trim();

        Optional<BankAccount> accountOptional = bankService.findAccount(accountNumber);
        if (accountOptional.isEmpty()) {
            System.out.println("Nie znaleziono konta.");
            return;
        }

        BankAccount account = accountOptional.get();
        System.out.println("Numer konta: " + account.getAccountNumber());
        System.out.println("Wlasciciel: " + account.getOwnerName());
        System.out.println("Saldo: " + account.getBalance() + " PLN");
        System.out.println("Historia transakcji:");

        if (account.getTransactions().isEmpty()) {
            System.out.println("Brak transakcji.");
            return;
        }

        for (Transaction transaction : account.getTransactions()) {
            System.out.println(transaction);
        }
    }

    private void listAccounts() {
        if (bankService.getAllAccounts().isEmpty()) {
            System.out.println("Brak zapisanych kont.");
            return;
        }

        for (BankAccount account : bankService.getAllAccounts()) {
            System.out.println(account);
        }
    }

    private BigDecimal readAmount(String prompt) {
        System.out.print(prompt);
        String value = scanner.nextLine().trim().replace(",", ".");

        try {
            return new BigDecimal(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Podana kwota ma niepoprawny format.");
        }
    }

    private void seedDemoData() {
        bankService.createAccount("100001", "Jan Kowalski", new BigDecimal("1500.00"));
        bankService.createAccount("100002", "Anna Nowak", new BigDecimal("2200.00"));
    }
}
