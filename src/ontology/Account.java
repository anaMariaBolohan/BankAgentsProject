package ontology;

import jade.content.Concept;
import java.io.Serializable;

public class Account implements Concept, Serializable {

    private String accountNumber;
    private float balance;
    private String ownerName;
    private String branchId;

    public Account() {
    }

    public Account(String accountNumber, String ownerName, String branchId, float initialBalance) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.branchId = branchId;
        this.balance = initialBalance;
    }

    // Getters and setters
    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public float getBalance() {
        return balance;
    }

    public void setBalance(float balance) {
        this.balance = balance;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getBranchId() {
        return branchId;
    }

    public void setBranchId(String branchId) {
        this.branchId = branchId;
    }

    public void deposit(float amount) {
        this.balance += amount;
    }

    public boolean withdraw(float amount) {
        if (balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return String.format("Account %s - %s: %.2f RON", accountNumber, ownerName, balance);
    }
}
