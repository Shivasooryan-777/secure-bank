package com.securebank;

import java.util.Scanner;

import com.securebank.exception.AccountNotFoundException;
import com.securebank.exception.InsufficientFundsException;
import com.securebank.exception.InvalidAmountException;
import com.securebank.model.Account;
import com.securebank.repository.AccountRepository;
import com.securebank.repository.InMemoryAccountRepository;
import com.securebank.service.AccountService;
import com.securebank.service.AccountServiceImpl;

// Rule #2: UI only translates input/output. Zero business logic here.
public class BankConsoleApp {
    private final AccountService accountService;
    private final Scanner scanner;

    // Constructor injection for the UI layer as well.
    public BankConsoleApp(AccountService accountService) {
        this.accountService = accountService;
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
                    case 5 -> closeAccount();
                    case 6 -> {
                        System.out.println("Exiting SecureBank. Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            } 
            // Rule #6: Catch specific exceptions and print clean messages. Never leak stack traces.
            catch (AccountNotFoundException | InsufficientFundsException | InvalidAmountException e) {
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
        System.out.println("5. Close Account");
        System.out.println("6. Exit");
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
        // 1. Create Repository
        AccountRepository repository = new InMemoryAccountRepository();
        // 2. Inject Repository into Service
        AccountService service = new AccountServiceImpl(repository);
        // 3. Inject Service into UI
        BankConsoleApp app = new BankConsoleApp(service);
        
        // 4. Run
        app.run();
    }
}