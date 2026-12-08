package com.securebank.service;

import java.util.List;

import com.securebank.exception.AccountNotFoundException;
import com.securebank.exception.InsufficientFundsException;
import com.securebank.exception.InvalidAmountException;
import com.securebank.exception.NoTransactionToReverseException;
import com.securebank.model.Account;
import com.securebank.model.Transaction;
import com.securebank.repository.AccountRepository;
import org.springframework.stereotype.Service;

@Service
public class AccountServiceImpl implements AccountService {
    
    private final AccountRepository accountRepository;

    // Rule #1: Constructor injection only. No field injection.
    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public Account createAccount(String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty");
        }
        Account newAccount = new Account(customerName.trim(), 0.0);
        return accountRepository.save(newAccount);
    }

    @Override
    public Account getAccountById(int accountId) {
        return getAccountOrThrow(accountId);
    }

    @Override
    public Account updateCustomerName(int accountId, String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty");
        }
        Account account = getAccountOrThrow(accountId);
        account.setCustomerName(customerName.trim());
        return accountRepository.save(account);
    }

    @Override
    public void deposit(int accountId, double amount) {
        validateAmount(amount);
        Account account = getAccountOrThrow(accountId);
        account.setBalance(account.getBalance() + amount);
        account.addTransaction(new Transaction(Transaction.Type.DEPOSIT, amount, accountId, null));
        accountRepository.save(account);
    }

    @Override
    public void withdraw(int accountId, double amount) {
        validateAmount(amount);
        Account account = getAccountOrThrow(accountId);
        
        // Rule #2: Business logic lives here, not in the UI.
        if (account.getBalance() < amount) {
            throw new InsufficientFundsException(amount, account.getBalance());
        }
        
        account.setBalance(account.getBalance() - amount);
        account.addTransaction(new Transaction(Transaction.Type.WITHDRAWAL, amount, accountId, null));
        accountRepository.save(account);
    }

    @Override
    public void transfer(int fromAccountId, int toAccountId, double amount) {
        validateAmount(amount);
        if (fromAccountId == toAccountId) {
            throw new IllegalArgumentException("Cannot transfer funds to the same account.");
        }

        // Validate both accounts exist BEFORE mutating either (avoids partial-transfer bug)
        Account fromAccount = getAccountOrThrow(fromAccountId);
        Account toAccount = getAccountOrThrow(toAccountId);

        if (fromAccount.getBalance() < amount) {
            throw new InsufficientFundsException(amount, fromAccount.getBalance());
        }

        double originalFromBalance = fromAccount.getBalance();
        double originalToBalance = toAccount.getBalance();
        boolean fromTxAdded = false;
        boolean toTxAdded = false;

        try {
            fromAccount.setBalance(originalFromBalance - amount);
            fromAccount.addTransaction(new Transaction(Transaction.Type.TRANSFER_OUT, amount, fromAccountId, toAccountId));
            fromTxAdded = true;
            accountRepository.save(fromAccount);

            toAccount.setBalance(originalToBalance + amount);
            toAccount.addTransaction(new Transaction(Transaction.Type.TRANSFER_IN, amount, toAccountId, fromAccountId));
            toTxAdded = true;
            accountRepository.save(toAccount);
        } catch (RuntimeException e) {
            // Manual rollback on failure so both accounts remain untouched
            fromAccount.setBalance(originalFromBalance);
            toAccount.setBalance(originalToBalance);
            if (fromTxAdded) {
                fromAccount.removeLastTransaction();
            }
            if (toTxAdded) {
                toAccount.removeLastTransaction();
            }
            accountRepository.save(fromAccount);
            accountRepository.save(toAccount);
            throw e;
        }
    }

    @Override
    public Transaction reverseLastTransaction(int accountId) {
        Account account = getAccountOrThrow(accountId);
        List<Transaction> history = account.getTransactions();
        if (history.isEmpty()) {
            throw new NoTransactionToReverseException(accountId);
        }

        Transaction last = history.get(history.size() - 1);
        double amount = last.getAmount();

        switch (last.getType()) {
            case DEPOSIT -> {
                if (account.getBalance() < amount) {
                    throw new InsufficientFundsException(amount, account.getBalance());
                }
                account.setBalance(account.getBalance() - amount);
                account.removeLastTransaction();
                accountRepository.save(account);
            }
            case WITHDRAWAL -> {
                account.setBalance(account.getBalance() + amount);
                account.removeLastTransaction();
                accountRepository.save(account);
            }
            case TRANSFER_OUT -> {
                Account targetAccount = getAccountOrThrow(last.getRelatedAccountId());
                if (targetAccount.getBalance() < amount) {
                    throw new InsufficientFundsException(amount, targetAccount.getBalance());
                }
                double origSource = account.getBalance();
                double origTarget = targetAccount.getBalance();
                try {
                    targetAccount.setBalance(origTarget - amount);
                    account.setBalance(origSource + amount);
                    account.removeLastTransaction();
                    accountRepository.save(targetAccount);
                    accountRepository.save(account);
                } catch (RuntimeException e) {
                    account.setBalance(origSource);
                    targetAccount.setBalance(origTarget);
                    throw e;
                }
            }
            case TRANSFER_IN -> {
                Account sourceAccount = getAccountOrThrow(last.getRelatedAccountId());
                if (account.getBalance() < amount) {
                    throw new InsufficientFundsException(amount, account.getBalance());
                }
                double origAccount = account.getBalance();
                double origSource = sourceAccount.getBalance();
                try {
                    account.setBalance(origAccount - amount);
                    sourceAccount.setBalance(origSource + amount);
                    account.removeLastTransaction();
                    accountRepository.save(account);
                    accountRepository.save(sourceAccount);
                } catch (RuntimeException e) {
                    account.setBalance(origAccount);
                    sourceAccount.setBalance(origSource);
                    throw e;
                }
            }
        }
        return last;
    }

    @Override
    public List<Account> findAccountsByCustomerName(String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty");
        }
        return accountRepository.findByCustomerName(customerName);
    }

    @Override
    public double getBalance(int accountId) {
        return getAccountOrThrow(accountId).getBalance();
    }

    @Override
    public double getTotalSystemBalance() {
        return accountRepository.findAll().stream()
                .mapToDouble(Account::getBalance)
                .sum();
    }

    @Override
    public void closeAccount(int accountId) {
        getAccountOrThrow(accountId); // Ensure it exists before closing
        accountRepository.deleteById(accountId);
    }

    // Helper method to enforce Rule #3: Never return raw null.
    private Account getAccountOrThrow(int accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }

    // Helper method to enforce the "Common Trap" avoidance for Week 1.
    private void validateAmount(double amount) {
        if (amount <= 0) {
            throw new InvalidAmountException(amount);
        }
    }
}