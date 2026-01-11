package agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;
import behaviours.RegisterInDFBehaviour;
import behaviours.AccountOperationBehaviour;
import behaviours.ShutdownBehaviour;

import java.util.Scanner;

public class UserGUIAgent extends Agent {

    private Scanner scanner = new Scanner(System.in);
    private String currentAccount = "";
    private String lastUsedBranch = "";

    protected void setup() {
        System.out.println("\n=======================================");
        System.out.println("  🏦 BANKING SYSTEM - USER INTERFACE");
        System.out.println("=======================================");
        System.out.println("UserGUIAgent " + getAID().getName() + " is ready.\n");

        printMenu();

        // Register in DF
        addBehaviour(new RegisterInDFBehaviour(this, "gui-service", "user-gui-service"));

        // Add message receiving behaviour
        addBehaviour(new CyclicBehaviour(this) {
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    processResponse(msg.getContent());
                } else {
                    block();
                }
            }
        });

        // Add input reading behaviour
        addBehaviour(new CyclicBehaviour(this) {
            public void action() {
                if (scanner.hasNextLine()) {
                    String command = scanner.nextLine().trim();
                    processCommand(command);
                } else {
                    block();
                }
            }
        });
    }

    private void printMenu() {
        System.out.println("📋 AVAILABLE COMMANDS:");
        System.out.println("1. Create Account");
        System.out.println("2. Deposit Money");
        System.out.println("3. Withdraw Money");
        System.out.println("4. Check Balance");
        System.out.println("5. List All Accounts");
        System.out.println("6. Shutdown System");
        System.out.println("\nEnter command number (1-6):");
    }

    private void processResponse(String content) {
        System.out.println("\n" + "=".repeat(50));

        if (content.startsWith("ACCOUNT_CREATED:")) {
            String[] parts = content.split(":");
            if (parts.length >= 4) {
                String accountNumber = parts[1];
                String balance = parts[2];
                String ownerName = parts[3];

                currentAccount = accountNumber;

                System.out.println("✅ ACCOUNT CREATED SUCCESSFULLY!");
                System.out.println("   └─ Account Holder: " + ownerName);
                System.out.println("   └─ Account Number: " + accountNumber);
                System.out.println("   └─ Initial Balance: " + balance + " RON");
                System.out.println("   └─ Branch: " + lastUsedBranch);
                System.out.println("\n⚠️  IMPORTANT: Save your account number for future transactions!");
                System.out.println("   Account saved as current: " + accountNumber);
            }
        } else if (content.startsWith("DEPOSIT_SUCCESS:")) {
            String[] parts = content.split(":");
            System.out.println("✅ DEPOSIT SUCCESSFUL!");
            System.out.println("   └─ New Balance: " + parts[1] + " RON");
        } else if (content.startsWith("WITHDRAWAL_SUCCESS:")) {
            String[] parts = content.split(":");
            System.out.println("✅ WITHDRAWAL SUCCESSFUL!");
            System.out.println("   └─ New Balance: " + parts[1] + " RON");
        } else if (content.startsWith("BALANCE:")) {
            String[] parts = content.split(":");
            if (parts.length >= 3) {
                System.out.println("💰 ACCOUNT BALANCE");
                System.out.println("   └─ Account Holder: " + parts[2]);
                System.out.println("   └─ Current Balance: " + parts[1] + " RON");
            } else {
                System.out.println("💰 Current Balance: " + parts[1] + " RON");
            }
        } else if (content.startsWith("ACCOUNTS_LIST:")) {
            String accountsStr = content.substring(14);
            System.out.println("📋 ALL ACCOUNTS IN SYSTEM");
            System.out.println("=".repeat(50));

            if (accountsStr.isEmpty() || accountsStr.equals(";")) {
                System.out.println("   No accounts found.");
            } else {
                String[] accList = accountsStr.split(";");
                int count = 1;
                for (String acc : accList) {
                    if (!acc.isEmpty()) {
                        String[] parts = acc.split(",");
                        if (parts.length >= 4) {
                            System.out.println(count + ". Account: " + parts[0]);
                            System.out.println("   Owner: " + parts[1]);
                            System.out.println("   Balance: " + parts[2] + " RON");
                            System.out.println("   Branch: " + parts[3]);
                            System.out.println("   " + "-".repeat(40));
                            count++;
                        }
                    }
                }
                System.out.println("Total accounts: " + (count - 1));
            }
        } else if (content.startsWith("NO_ACCOUNTS:")) {
            System.out.println("ℹ️  " + content.substring(12));
        } else if (content.startsWith("ERROR:")) {
            System.out.println("❌ ERROR: " + content.substring(6));
        } else {
            System.out.println("📨 Response: " + content);
        }

        System.out.println("=".repeat(50));
        System.out.println("\nEnter next command number (1-6):");
    }

    private void processCommand(String command) {
        try {
            int cmd = Integer.parseInt(command);
            switch (cmd) {
                case 1:
                    createAccount();
                    break;
                case 2:
                    deposit();
                    break;
                case 3:
                    withdraw();
                    break;
                case 4:
                    checkBalance();
                    break;
                case 5:
                    listAccounts();
                    break;
                case 6:
                    shutdown();
                    break;
                default:
                    System.out.println("❌ Invalid command. Please enter a number between 1 and 6:");
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Please enter a valid number (1-6):");
        }
    }

    private void createAccount() {
        try {
            System.out.print("\n👤 Enter full name: ");
            String name = scanner.nextLine().trim();

            System.out.print("💰 Enter initial deposit (RON): ");
            float amount = Float.parseFloat(scanner.nextLine().trim());

            System.out.println("\n🏦 Choose branch:");
            System.out.println("   1. Central Branch (BRANCH-001)");
            System.out.println("   2. North Branch (BRANCH-002)");
            System.out.println("   3. South Branch (BRANCH-003)");
            System.out.print("   Enter choice (1-3): ");

            int branch = Integer.parseInt(scanner.nextLine().trim());
            String branchId;

            switch (branch) {
                case 1:
                    branchId = "BRANCH-001";
                    lastUsedBranch = "Central Branch";
                    break;
                case 2:
                    branchId = "BRANCH-002";
                    lastUsedBranch = "North Branch";
                    break;
                case 3:
                    branchId = "BRANCH-003";
                    lastUsedBranch = "South Branch";
                    break;
                default:
                    System.out.println("❌ Invalid branch selection. Using Central Branch.");
                    branchId = "BRANCH-001";
                    lastUsedBranch = "Central Branch";
            }

            System.out.println("\n⏳ Sending account creation request...");
            addBehaviour(new AccountOperationBehaviour(this, "CREATE_ACCOUNT", name, amount, branchId));

        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input. Please enter valid numbers.");
        }
    }

    private void deposit() {
        try {
            System.out.print("\n📝 Enter account number: ");
            String account = scanner.nextLine().trim();

            if (account.isEmpty() && !currentAccount.isEmpty()) {
                System.out.print("   Use current account " + currentAccount + "? (yes/no): ");
                String useCurrent = scanner.nextLine().trim().toLowerCase();
                if (useCurrent.equals("yes") || useCurrent.equals("y")) {
                    account = currentAccount;
                }
            }

            if (account.isEmpty()) {
                System.out.println("❌ Account number is required.");
                return;
            }

            System.out.print("💰 Enter deposit amount (RON): ");
            float amount = Float.parseFloat(scanner.nextLine().trim());

            System.out.println("\n🏦 Choose branch for deposit:");
            System.out.println("   1. Central Branch");
            System.out.println("   2. North Branch");
            System.out.println("   3. South Branch");
            System.out.print("   Enter choice (1-3): ");

            int branch = Integer.parseInt(scanner.nextLine().trim());
            String branchId;

            switch (branch) {
                case 1:
                    branchId = "BRANCH-001";
                    break;
                case 2:
                    branchId = "BRANCH-002";
                    break;
                case 3:
                    branchId = "BRANCH-003";
                    break;
                default:
                    System.out.println("❌ Invalid branch. Using Central Branch.");
                    branchId = "BRANCH-001";
            }

            System.out.println("\n⏳ Processing deposit...");
            addBehaviour(new AccountOperationBehaviour(this, "DEPOSIT", account, amount, branchId));

        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input. Please enter valid numbers.");
        }
    }

    private void withdraw() {
        try {
            System.out.print("\n📝 Enter account number: ");
            String account = scanner.nextLine().trim();

            if (account.isEmpty() && !currentAccount.isEmpty()) {
                System.out.print("   Use current account " + currentAccount + "? (yes/no): ");
                String useCurrent = scanner.nextLine().trim().toLowerCase();
                if (useCurrent.equals("yes") || useCurrent.equals("y")) {
                    account = currentAccount;
                }
            }

            if (account.isEmpty()) {
                System.out.println("❌ Account number is required.");
                return;
            }

            System.out.print("💰 Enter withdrawal amount (RON): ");
            float amount = Float.parseFloat(scanner.nextLine().trim());

            System.out.println("\n🏦 Choose branch for withdrawal:");
            System.out.println("   1. Central Branch");
            System.out.println("   2. North Branch");
            System.out.println("   3. South Branch");
            System.out.print("   Enter choice (1-3): ");

            int branch = Integer.parseInt(scanner.nextLine().trim());
            String branchId;

            switch (branch) {
                case 1:
                    branchId = "BRANCH-001";
                    break;
                case 2:
                    branchId = "BRANCH-002";
                    break;
                case 3:
                    branchId = "BRANCH-003";
                    break;
                default:
                    System.out.println("❌ Invalid branch. Using Central Branch.");
                    branchId = "BRANCH-001";
            }

            System.out.println("\n⏳ Processing withdrawal...");
            addBehaviour(new AccountOperationBehaviour(this, "WITHDRAWAL", account, amount, branchId));

        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input. Please enter valid numbers.");
        }
    }

    private void checkBalance() {
        try {
            System.out.print("\n📝 Enter account number: ");
            String account = scanner.nextLine().trim();

            if (account.isEmpty() && !currentAccount.isEmpty()) {
                System.out.print("   Use current account " + currentAccount + "? (yes/no): ");
                String useCurrent = scanner.nextLine().trim().toLowerCase();
                if (useCurrent.equals("yes") || useCurrent.equals("y")) {
                    account = currentAccount;
                }
            }

            if (account.isEmpty()) {
                System.out.println("❌ Account number is required.");
                return;
            }

            System.out.println("\n⏳ Checking balance...");
            addBehaviour(new AccountOperationBehaviour(this, "CHECK_BALANCE", account, 0, ""));

        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input.");
        }
    }

    private void listAccounts() {
        System.out.println("\n⏳ Requesting list of all accounts...");
        addBehaviour(new AccountOperationBehaviour(this, "LIST_ACCOUNTS", "", 0, ""));
    }

    private void shutdown() {
        System.out.print("\n⚠️  Are you sure you want to shutdown the entire banking system? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (confirm.equals("yes") || confirm.equals("y")) {
            System.out.println("🛑 Shutting down system...");
            addBehaviour(new ShutdownBehaviour(this));
        } else {
            System.out.println("Shutdown cancelled.");
        }
    }

    protected void takeDown() {
        System.out.println("\n=======================================");
        System.out.println("  UserGUIAgent terminating.");
        System.out.println("=======================================");
        scanner.close();
    }
}
