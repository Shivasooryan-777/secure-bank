package com.securebank;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import com.securebank.dto.AccountDTO;
import com.securebank.exception.AccountNotFoundException;
import com.securebank.exception.InsufficientFundsException;
import com.securebank.exception.InvalidAmountException;
import com.securebank.exception.NoTransactionToReverseException;
import com.securebank.model.Account;
import com.securebank.model.Transaction;
import com.securebank.repository.AccountRepository;
import com.securebank.repository.JsonFileAccountRepository;
import com.securebank.service.AccountService;
import com.securebank.service.AccountServiceImpl;
import com.securebank.service.StatementService;
import com.securebank.service.StatementServiceImpl;

// Rule #2: UI only translates input/output. Zero business logic here.
public class BankConsoleApp {
    private final AccountService accountService;
    private final StatementService statementService;
    private final Scanner scanner;

    // Constructor injection for the UI layer as well.
    public BankConsoleApp(AccountService accountService, StatementService statementService) {
        this.accountService = accountService;
        this.statementService = statementService;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        System.out.println("Welcome to SecureBank Console");
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");

            try {
                switch (choice) {
                    case 1 -> createAccount();
                    case 2 -> deposit();
                    case 3 -> withdraw();
                    case 4 -> checkBalance();
                    case 5 -> transfer();
                    case 6 -> reverseLastTransaction();
                    case 7 -> findAccountsByCustomerName();
                    case 8 -> listAccountsSortedById();
                    case 9 -> listAccountsSortedByBalance();
                    case 10 -> viewDateRangeStatement();
                    case 11 -> closeAccount();
                    case 12 -> {
                        System.out.println("Exiting SecureBank. Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            } 
            // Rule #6: Catch specific exceptions and print clean messages. Never leak stack traces.
            catch (AccountNotFoundException | InsufficientFundsException | InvalidAmountException | NoTransactionToReverseException e) {
                System.out.println("Business Error: " + e.getMessage());
            } 
            catch (IllegalArgumentException e) {
                System.out.println("Validation Error: " + e.getMessage());
            } 
            catch (Exception e) {
                System.out.println("An unexpected error occurred. Please contact support.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n--- SecureBank Menu ---");
        System.out.println("1. Create Account");
        System.out.println("2. Deposit Funds");
        System.out.println("3. Withdraw Funds");
        System.out.println("4. Check Balance");
        System.out.println("5. Transfer Funds");
        System.out.println("6. Reverse Last Transaction");
        System.out.println("7. Find Accounts by Customer Name");
        System.out.println("8. List Accounts (Sorted by ID)");
        System.out.println("9. List Accounts (Sorted by Balance)");
        System.out.println("10. View Statement by Date Range");
        System.out.println("11. Close Account");
        System.out.println("12. Exit");
    }

    private void createAccount() {
        System.out.print("Enter customer name: ");
        String name = scanner.nextLine();
        Account account = accountService.createAccount(name);
        System.out.println("Account created successfully! ID: " + account.getId());
    }

    private void deposit() {
        int id = readInt("Enter account ID: ");
        double amount = readDouble("Enter amount to deposit: ");
        accountService.deposit(id, amount);
        System.out.println("Deposit successful. New balance: " + accountService.getBalance(id));
    }

    private void withdraw() {
        int id = readInt("Enter account ID: ");
        double amount = readDouble("Enter amount to withdraw: ");
        accountService.withdraw(id, amount);
        System.out.println("Withdrawal successful. New balance: " + accountService.getBalance(id));
    }

    private void checkBalance() {
        int id = readInt("Enter account ID: ");
        double balance = accountService.getBalance(id);
        System.out.println("Current balance: " + balance);
    }

    private void transfer() {
        int fromId = readInt("Enter source account ID: ");
        int toId = readInt("Enter target account ID: ");
        double amount = readDouble("Enter amount to transfer: ");
        accountService.transfer(fromId, toId, amount);
        System.out.println("Transfer successful!");
        System.out.println("Source balance: " + accountService.getBalance(fromId));
        System.out.println("Target balance: " + accountService.getBalance(toId));
        System.out.println("Total system balance: " + accountService.getTotalSystemBalance());
    }

    private void reverseLastTransaction() {
        int id = readInt("Enter account ID: ");
        Transaction reversed = accountService.reverseLastTransaction(id);
        System.out.println("Reversed transaction: " + reversed.getType() + " of " + reversed.getAmount());
        System.out.println("Updated balance: " + accountService.getBalance(id));
    }

    private void findAccountsByCustomerName() {
        System.out.print("Enter customer name: ");
        String name = scanner.nextLine();
        List<Account> accounts = accountService.findAccountsByCustomerName(name);
        if (accounts.isEmpty()) {
            System.out.println("No accounts found for customer: " + name);
        } else {
            System.out.println("Found " + accounts.size() + " account(s):");
            for (Account account : accounts) {
                System.out.println("  " + AccountDTO.fromEntity(account));
            }
        }
    }

    private void listAccountsSortedById() {
        List<Account> accounts = statementService.getAccountsSortedById();
        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }
        System.out.println("Accounts (Sorted by ID):");
        accounts.forEach(a -> System.out.println("  " + AccountDTO.fromEntity(a)));
    }

    private void listAccountsSortedByBalance() {
        System.out.print("Sort descending? (y/n): ");
        boolean descending = scanner.nextLine().trim().equalsIgnoreCase("y");
        List<Account> accounts = statementService.getAccountsSortedByBalance(descending);
        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }
        System.out.println("Accounts (Sorted by Balance " + (descending ? "DESC" : "ASC") + "):");
        accounts.forEach(a -> System.out.println("  " + AccountDTO.fromEntity(a)));
    }

    private void viewDateRangeStatement() {
        int id = readInt("Enter account ID: ");
        LocalDate fromDate = readDate("Enter start date (yyyy-MM-dd): ");
        LocalDate toDate = readDate("Enter end date (yyyy-MM-dd): ");
        LocalDateTime from = fromDate.atStartOfDay();
        LocalDateTime to = toDate.atTime(LocalTime.MAX);

        List<Transaction> statement = statementService.getStatementByDateRange(id, from, to);
        if (statement.isEmpty()) {
            System.out.println("No transactions found in the given date range.");
        } else {
            System.out.println("Statement for Account " + id + " (" + fromDate + " to " + toDate + "):");
            statement.forEach(tx -> System.out.println("  " + tx));
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please use yyyy-MM-dd (e.g., 2026-12-07).");
            }
        }
    }

    private void closeAccount() {
        int id = readInt("Enter account ID to close: ");
        accountService.closeAccount(id);
        System.out.println("Account " + id + " closed successfully.");
    }

    // Safe input reading methods
    private int readInt(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a valid integer: ");
            scanner.next();
        }
        int val = scanner.nextInt();
        scanner.nextLine(); // consume trailing newline
        return val;
    }

    private double readDouble(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextDouble()) {
            System.out.print("Please enter a valid number: ");
            scanner.next();
        }
        double val = scanner.nextDouble();
        scanner.nextLine(); // consume trailing newline
        return val;
    }

    // Manual Dependency Wiring (The "Main" method)
    public static void main(String[] args) {
        // 1. Create Repository (JSON-backed for Week 4)
        AccountRepository repository = new JsonFileAccountRepository();
        // 2. Inject Repository into Services
        AccountService accountService = new AccountServiceImpl(repository);
        StatementService statementService = new StatementServiceImpl(repository);
        // 3. Inject Services into UI
        BankConsoleApp app = new BankConsoleApp(accountService, statementService);
        
        // 4. Run
        app.run();
    }
}