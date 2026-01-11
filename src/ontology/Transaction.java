package ontology;

import jade.content.Concept;
import java.io.Serializable;
import java.util.Date;

public class Transaction implements Concept, Serializable {
    private String transactionId;
    private String accountNumber;
    private float amount;
    private String type;
    private String branchId;
    private Date timestamp;
    
    public Transaction() {
        this.timestamp = new Date();
    }
    
    public Transaction(String accountNumber, float amount, String type, String branchId) {
        this.transactionId = "TXN-" + System.currentTimeMillis() + "-" + (int)(Math.random()*1000);
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.type = type;
        this.branchId = branchId;
        this.timestamp = new Date();
    }
    
    // Getters and setters
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    
    public float getAmount() { return amount; }
    public void setAmount(float amount) { this.amount = amount; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public String getBranchId() { return branchId; }
    public void setBranchId(String branchId) { this.branchId = branchId; }
    
    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
    
    @Override
    public String toString() {
        return String.format("%s: %s %.2f RON at %s (%s)", 
            timestamp, type, amount, branchId, accountNumber);
    }
}