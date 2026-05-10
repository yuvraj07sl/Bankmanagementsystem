import java.util.*;

abstract class BankAccount {
    protected String accountNumber;
    protected String accountHolderName;
    protected double balance;
    protected ArrayList<String> transactionHistory;

    public BankAccount(String accountNumber, String accountHolderName, double initialBalance) {
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.balance = initialBalance;
        this.transactionHistory = new ArrayList<>();
        this.transactionHistory.add("Account created. Initial Deposit: " + initialBalance);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            String record = "Deposited: " + amount + " | Balance after deposit: " + balance;
            transactionHistory.add(record);
            System.out.println(amount + " deposited successfully. Current balance: " + balance);
        } else {
            System.out.println("Invalid deposit amount.");
        }
    }

    public abstract void withdraw(double amount);

    public void displayAccount() {
        System.out.println("Account Number: " + accountNumber + " | Name: " + accountHolderName + " | Balance: " + balance);
    }

    public void displayTransactionHistory() {
        System.out.println("\n--- Transaction History for " + accountNumber + " ---");
        for (String record : transactionHistory) {
            System.out.println("- " + record);
        }
        System.out.println("----------------------------------------");
    }
}

class SavingsAccount extends BankAccount {
    private static final double MIN_BALANCE = 500.0;

    public SavingsAccount(String accountNumber, String accountHolderName, double initialBalance) {
        super(accountNumber, accountHolderName, initialBalance);
    }

    @Override
    public void withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid withdrawal amount.");
            return;
        }
        if (balance - amount < MIN_BALANCE) {
            System.out.println("Insufficient balance! Savings Account must maintain a minimum balance of " + MIN_BALANCE + ".");
            System.out.println("Current balance: " + balance);
            transactionHistory.add("Failed Withdrawal Attempt: " + amount + " (Insufficient balance)");
        } else {
            balance -= amount;
            String record = "Withdrawn: " + amount + " | Balance after withdrawal: " + balance;
            transactionHistory.add(record);
            System.out.println(amount + " withdrawn successfully. Current balance: " + balance);
        }
    }
    
    @Override
    public void displayAccount() {
        System.out.print("[Savings] ");
        super.displayAccount();
    }
}

class CurrentAccount extends BankAccount {
    private static final double OVERDRAFT_LIMIT = 1000.0;

    public CurrentAccount(String accountNumber, String accountHolderName, double initialBalance) {
        super(accountNumber, accountHolderName, initialBalance);
    }

    @Override
    public void withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid withdrawal amount.");
            return;
        }
        // Allows balance to go negative up to OVERDRAFT_LIMIT
        if (balance + OVERDRAFT_LIMIT < amount) {
            System.out.println("Insufficient balance! Withdrawal exceeds the overdraft limit of " + OVERDRAFT_LIMIT + ".");
            System.out.println("Current balance: " + balance);
            transactionHistory.add("Failed Withdrawal Attempt: " + amount + " (Exceeds overdraft)");
        } else {
            balance -= amount;
            String record = "Withdrawn: " + amount + " | Balance after withdrawal: " + balance;
            transactionHistory.add(record);
            System.out.println(amount + " withdrawn successfully. Current balance: " + balance);
        }
    }

    @Override
    public void displayAccount() {
        System.out.print("[Current] ");
        super.displayAccount();
    }
}

class Bank {
    private HashMap<String, BankAccount> accounts;
    private int accountCounter;

    public Bank() {
        accounts = new HashMap<>();
        accountCounter = 1001; // Auto-generate starting from ACC1001
    }

    public void openAccount(int type, String name, double initialBalance) {
        String accountNumber = "ACC" + accountCounter++;
        BankAccount newAccount = null;

        if (type == 1) { // Savings
            if (initialBalance < 500) {
                System.out.println("Failed: Minimum opening balance for Savings Account is 500.");
                return;
            }
            newAccount = new SavingsAccount(accountNumber, name, initialBalance);
        } else if (type == 2) { // Current
            newAccount = new CurrentAccount(accountNumber, name, initialBalance);
        } else {
            System.out.println("Invalid account type.");
            return;
        }

        accounts.put(accountNumber, newAccount);
        System.out.println("Account created successfully!");
        newAccount.displayAccount();
    }

    public BankAccount getAccount(String accountNumber) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            return null;
        }
        String acc = accountNumber.trim().toUpperCase();
        // If the user just entered numbers (e.g., "1001"), prepend "ACC" for them
        if (acc.matches("\\d+")) {
            acc = "ACC" + acc;
        }
        return accounts.get(acc);
    }

    public void displayAllAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("No accounts found in the bank.");
            return;
        }
        System.out.println("\n--- All Bank Accounts ---");
        for (BankAccount acc : accounts.values()) {
            acc.displayAccount();
        }
        System.out.println("-------------------------");
    }
}

public class Banksystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Bank bank = new Bank();
        
        System.out.println("--- Welcome to Kinetrexa Bank---");
        
        while (true) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Create New Account");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Display Account Details");
            System.out.println("5. Display All Accounts");
            System.out.println("6. View Transaction History");
            System.out.println("7. Exit");
            System.out.print("Choose an option: ");
            
            // Check if input is valid to prevent crashes on non-integer inputs
            if (!sc.hasNextInt()) {
                System.out.println("Invalid input. Please enter a number.");
                sc.next(); // consume the invalid input
                continue;
            }
            int choice = sc.nextInt();
            sc.nextLine(); // Consume newline
            
            switch (choice) {
                case 1:
                    System.out.println("Select Account Type:");
                    System.out.println("1. Savings (Min balance requirement: 500)");
                    System.out.println("2. Current (Overdraft limit: 1000)");
                    System.out.print("Enter choice (1/2): ");
                    
                    if (!sc.hasNextInt()) {
                        System.out.println("Invalid input!");
                        sc.next();
                        break;
                    }
                    int type = sc.nextInt();
                    sc.nextLine(); // Consume newline
                    
                    if (type != 1 && type != 2) {
                        System.out.println("Invalid account type selected.");
                        break;
                    }
                    
                    System.out.print("Enter Account Holder Name: ");
                    String name = sc.nextLine();
                    
                    System.out.print("Enter Initial Deposit: ");
                    if (!sc.hasNextDouble()) {
                        System.out.println("Invalid amount!");
                        sc.next();
                        break;
                    }
                    double initialDeposit = sc.nextDouble();
                    
                    bank.openAccount(type, name, initialDeposit);
                    break;
                    
                case 2:
                    System.out.print("Enter Account Number (e.g., ACC1001): ");
                    String depAccNum = sc.nextLine();
                    BankAccount depAcc = bank.getAccount(depAccNum);
                    if (depAcc != null) {
                        System.out.print("Enter Deposit Amount: ");
                        if (sc.hasNextDouble()) {
                            double depAmount = sc.nextDouble();
                            depAcc.deposit(depAmount);
                        } else {
                            System.out.println("Invalid amount!");
                            sc.next();
                        }
                    } else {
                        System.out.println("Account not found!");
                    }
                    break;
                    
                case 3:
                    System.out.print("Enter Account Number (e.g., ACC1001): ");
                    String withAccNum = sc.nextLine();
                    BankAccount withAcc = bank.getAccount(withAccNum);
                    if (withAcc != null) {
                        System.out.print("Enter Withdrawal Amount: ");
                        if (sc.hasNextDouble()) {
                            double withAmount = sc.nextDouble();
                            withAcc.withdraw(withAmount);
                        } else {
                            System.out.println("Invalid amount!");
                            sc.next();
                        }
                    } else {
                        System.out.println("Account not found!");
                    }
                    break;
                    
                case 4:
                    System.out.print("Enter Account Number (e.g., ACC1001): ");
                    String dispAccNum = sc.nextLine();
                    BankAccount dispAcc = bank.getAccount(dispAccNum);
                    if (dispAcc != null) {
                        dispAcc.displayAccount();
                    } else {
                        System.out.println("Account not found!");
                    }
                    break;
                    
                case 5:
                    bank.displayAllAccounts();
                    break;
                    
                case 6:
                    System.out.print("Enter Account Number  (e.g., ACC1001):");
                    String histAccNum = sc.nextLine();
                    BankAccount histAcc = bank.getAccount(histAccNum);
                    if (histAcc != null) {
                        histAcc.displayTransactionHistory();
                    } else {
                        System.out.println("Account not found!");
                    }
                    break;

                case 7:
                    System.out.println("Exiting... Thanks for using Kinetrexa Bank");
                    sc.close();
                    return; // Exit main method
                    
                default:
                    System.out.println("Invalid choice! Please select between 1 and 7.");
            }
        }
    }
}