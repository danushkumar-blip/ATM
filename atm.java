import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Transaction Abstract Class
abstract class Transaction {

    static int counter = 1001;

    String transactionId;
    String type;
    double amount;
    String timestamp;

    Transaction(String type, double amount) {
        this.transactionId = "TXN" + counter++;
        this.type = type;
        this.amount = amount;

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        this.timestamp = LocalDateTime.now().format(formatter);
    }

    abstract void display();
}

// Deposit Class
class Deposit extends Transaction {

    Deposit(double amount) {
        super("DEPOSIT", amount);
    }

    @Override
    void display() {
        System.out.println(transactionId + " | " + type
                + " | Rs." + amount + " | " + timestamp);
    }
}

// Withdrawal Class
class Withdrawal extends Transaction {

    Withdrawal(double amount) {
        super("WITHDRAWAL", amount);
    }

    @Override
    void display() {
        System.out.println(transactionId + " | " + type
                + " | Rs." + amount + " | " + timestamp);
    }
}

// Balance Enquiry Class
class BalanceEnquiry extends Transaction {

    BalanceEnquiry(double amount) {
        super("BALANCE ENQUIRY", amount);
    }

    @Override
    void display() {
        System.out.println(transactionId + " | " + type
                + " | Rs." + amount + " | " + timestamp);
    }
}

// Account Class
class Account {

    private String accountNumber;
    private String pin;
    private double balance;

    Account(String accountNumber, String pin, double balance) {
        this.accountNumber = accountNumber;
        this.pin = pin;
        this.balance = balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public boolean validatePin(String enteredPin) {
        return pin.equals(enteredPin);
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        balance += amount;
    }

    public void withdraw(double amount) {
        balance -= amount;
    }
}

// ATM Operations Interface
interface ATMOperations {

    void checkBalance();

    void withdraw(double amount);

    void deposit(double amount);

    void miniStatement();
}

// Authentication Class
class AuthenticationService {

    private int attempts = 0;
    private final int MAX_ATTEMPTS = 3;

    public boolean authenticate(Account account, String enteredPin) {

        if (attempts >= MAX_ATTEMPTS) {
            System.out.println("ATM session is locked!");
            return false;
        }

        if (account.validatePin(enteredPin)) {
            System.out.println("Login successful!");
            return true;
        }

        attempts++;

        System.out.println("Invalid PIN!");

        if (attempts == MAX_ATTEMPTS) {
            System.out.println("Maximum attempts reached.");
            System.out.println("ATM session locked!");
        } else {
            System.out.println("Attempts remaining: "
                    + (MAX_ATTEMPTS - attempts));
        }

        return false;
    }

    public boolean isLocked() {
        return attempts >= MAX_ATTEMPTS;
    }
}

// ATM Class
class ATM implements ATMOperations {

    private Account account;

    private ArrayList<Transaction> transactions =
            new ArrayList<>();

    private final double WITHDRAWAL_LIMIT = 20000;

    ATM(Account account) {
        this.account = account;
    }

    @Override
    public void checkBalance() {

        double balance = account.getBalance();

        System.out.println("Available Balance: Rs." + balance);

        transactions.add(new BalanceEnquiry(balance));
    }

    @Override
    public void withdraw(double amount) {

        try {
            if (amount <= 0) {
                throw new IllegalArgumentException(
                        "Amount must be positive.");
            }

            if (amount > WITHDRAWAL_LIMIT) {
                throw new IllegalArgumentException(
                        "Maximum withdrawal limit is Rs.20000.");
            }

            if (amount > account.getBalance()) {
                throw new IllegalArgumentException(
                        "Insufficient balance.");
            }

            account.withdraw(amount);

            transactions.add(new Withdrawal(amount));

            System.out.println("Withdrawal successful!");
            System.out.println("Remaining Balance: Rs."
                    + account.getBalance());

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    @Override
    public void deposit(double amount) {

        try {
            if (amount <= 0) {
                throw new IllegalArgumentException(
                        "Deposit amount must be positive.");
            }

            account.deposit(amount);

            transactions.add(new Deposit(amount));

            System.out.println("Deposit successful!");
            System.out.println("Updated Balance: Rs."
                    + account.getBalance());

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    @Override
    public void miniStatement() {

        System.out.println("\n========== MINI STATEMENT ==========");

        if (transactions.isEmpty()) {
            System.out.println("No transactions available.");
            return;
        }

        int start = Math.max(0, transactions.size() - 5);

        for (int i = start; i < transactions.size(); i++) {
            transactions.get(i).display();
        }

        System.out.println("====================================");
    }
}

// Main Class
public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // Sample Account
        Account account = new Account(
                "1234567890",
                "1234",
                10000
        );

        AuthenticationService auth =
                new AuthenticationService();

        System.out.println("================================");
        System.out.println("       WELCOME TO JAVA ATM");
        System.out.println("================================");
        System.out.println("This is an ATM Simulation System");

        System.out.print("Enter Account Number: ");
        String accNo = sc.nextLine();

        if (!account.getAccountNumber().equals(accNo)) {
            System.out.println("Invalid Account Number!");
            sc.close();
            return;
        }

        boolean loggedIn = false;

        while (!loggedIn) {

            System.out.print("Enter PIN: ");
            String pin = sc.nextLine();

            loggedIn = auth.authenticate(account, pin);

            if (auth.isLocked()) {
                sc.close();
                return;
            }
        }

        ATM atm = new ATM(account);

        int choice = 0;

        while (choice != 5) {

            System.out.println("\n========== ATM MENU ==========");
            System.out.println("1. Balance Enquiry");
            System.out.println("2. Cash Withdrawal");
            System.out.println("3. Cash Deposit");
            System.out.println("4. Mini Statement");
            System.out.println("5. Exit");
            System.out.println("==============================");

            try {

                System.out.print("Enter your choice: ");
                choice = Integer.parseInt(sc.nextLine());

                switch (choice) {

                    case 1:
                        atm.checkBalance();
                        break;

                    case 2:
                        System.out.print("Enter withdrawal amount: ");

                        double withdrawAmount =
                                Double.parseDouble(sc.nextLine());

                        atm.withdraw(withdrawAmount);
                        break;

                    case 3:
                        System.out.print("Enter deposit amount: ");

                        double depositAmount =
                                Double.parseDouble(sc.nextLine());

                        atm.deposit(depositAmount);
                        break;

                    case 4:
                        atm.miniStatement();
                        break;

                    case 5:
                        System.out.println(
                                "Thank you for using Java ATM!");
                        break;

                    default:
                        System.out.println("Invalid choice!");
                }

            } catch (NumberFormatException e) {
                System.out.println(
                        "Invalid input! Please enter a number.");
            }
        }

        sc.close();
    }
}