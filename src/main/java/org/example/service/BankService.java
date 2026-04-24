package org.example.service;

import org.example.model.BankAccount;
import org.example.model.Transaction;
import org.example.model.TransactionType;
import org.example.repository.BankRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Optional;

public class BankService {
    private final BankRepository bankRepository;

    public BankService(BankRepository bankRepository) {
        this.bankRepository = bankRepository;
    }

    public BankAccount createAccount(String accountNumber, String ownerName, BigDecimal initialBalance) {
        validateAccountNumber(accountNumber);
        validateOwnerName(ownerName);
        validateAmount(initialBalance);

        if (bankRepository.existsByAccountNumber(accountNumber)) {
            throw new IllegalArgumentException("Konto o podanym numerze juz istnieje.");
        }

        BankAccount account = new BankAccount(accountNumber, ownerName, normalizeAmount(initialBalance));
        if (initialBalance.compareTo(BigDecimal.ZERO) > 0) {
            account.addTransaction(new Transaction(TransactionType.DEPOSIT, normalizeAmount(initialBalance), "Saldo poczatkowe"));
        }
        bankRepository.save(account);
        return account;
    }

    public void deposit(String accountNumber, BigDecimal amount) {
        BankAccount account = getExistingAccount(accountNumber);
        BigDecimal normalizedAmount = normalizeValidatedAmount(amount);
        account.setBalance(account.getBalance().add(normalizedAmount));
        account.addTransaction(new Transaction(TransactionType.DEPOSIT, normalizedAmount, "Wplata na konto"));
    }

    public void withdraw(String accountNumber, BigDecimal amount) {
        BankAccount account = getExistingAccount(accountNumber);
        BigDecimal normalizedAmount = normalizeValidatedAmount(amount);

        if (account.getBalance().compareTo(normalizedAmount) < 0) {
            throw new IllegalArgumentException("Brak wystarczajacych srodkow na koncie.");
        }

        account.setBalance(account.getBalance().subtract(normalizedAmount));
        account.addTransaction(new Transaction(TransactionType.WITHDRAW, normalizedAmount, "Wyplata z konta"));
    }

    public void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new IllegalArgumentException("Nie mozna wykonac przelewu na to samo konto.");
        }

        BankAccount fromAccount = getExistingAccount(fromAccountNumber);
        BankAccount toAccount = getExistingAccount(toAccountNumber);
        BigDecimal normalizedAmount = normalizeValidatedAmount(amount);

        if (fromAccount.getBalance().compareTo(normalizedAmount) < 0) {
            throw new IllegalArgumentException("Brak wystarczajacych srodkow na koncie nadawcy.");
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(normalizedAmount));
        toAccount.setBalance(toAccount.getBalance().add(normalizedAmount));

        fromAccount.addTransaction(new Transaction(
                TransactionType.TRANSFER_OUT,
                normalizedAmount,
                "Przelew do konta " + toAccountNumber
        ));
        toAccount.addTransaction(new Transaction(
                TransactionType.TRANSFER_IN,
                normalizedAmount,
                "Przelew z konta " + fromAccountNumber
        ));
    }

    public Optional<BankAccount> findAccount(String accountNumber) {
        return bankRepository.findByAccountNumber(accountNumber);
    }

    public Collection<BankAccount> getAllAccounts() {
        return bankRepository.findAll();
    }

    private BankAccount getExistingAccount(String accountNumber) {
        validateAccountNumber(accountNumber);
        return bankRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono konta o numerze: " + accountNumber));
    }

    private void validateAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Numer konta nie moze byc pusty.");
        }
    }

    private void validateOwnerName(String ownerName) {
        if (ownerName == null || ownerName.isBlank()) {
            throw new IllegalArgumentException("Imie i nazwisko wlasciciela nie moze byc puste.");
        }
    }

    private BigDecimal normalizeValidatedAmount(BigDecimal amount) {
        validateAmount(amount);
        return normalizeAmount(amount);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Kwota nie moze byc ujemna.");
        }
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
