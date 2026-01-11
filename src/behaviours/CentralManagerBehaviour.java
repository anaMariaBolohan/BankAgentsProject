package behaviours;

import jade.core.Agent;
import jade.core.behaviours.OneShotBehaviour;
import jade.lang.acl.ACLMessage;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;

public class AccountOperationBehaviour extends OneShotBehaviour {

    private Agent agent;
    private String operation;
    private String accountNumber;
    private float amount;
    private String branchId;
    private String ownerName;
    private boolean isCreateAccount; // Flag pentru a distinge operațiile

    // Constructor for CREATE_ACCOUNT (folosește ownerName în loc de accountNumber)
    public AccountOperationBehaviour(Agent agent, String operation, String ownerName, float amount, String branchId) {
        super(agent);
        this.agent = agent;
        this.operation = operation;
        this.ownerName = ownerName;
        this.amount = amount;
        this.branchId = branchId;
        this.isCreateAccount = true;
        this.accountNumber = ""; // Nu avem încă număr de cont
    }

    // Constructor for other operations (DEPOSIT, WITHDRAWAL, CHECK_BALANCE)
    public AccountOperationBehaviour(Agent agent, String operation, String accountNumber, float amount, String branchId, boolean isRegularOperation) {
        super(agent);
        this.agent = agent;
        this.operation = operation;
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.branchId = branchId;
        this.isCreateAccount = false;
        this.ownerName = "";
    }

    // Constructor simplificat pentru LIST_ACCOUNTS și CHECK_BALANCE
    public AccountOperationBehaviour(Agent agent, String operation, String accountOrOwner) {
        super(agent);
        this.agent = agent;
        this.operation = operation;

        if (operation.equals("CREATE_ACCOUNT")) {
            this.ownerName = accountOrOwner;
            this.isCreateAccount = true;
            this.accountNumber = "";
            this.amount = 0;
            this.branchId = "";
        } else if (operation.equals("CHECK_BALANCE") || operation.equals("LIST_ACCOUNTS")) {
            this.accountNumber = accountOrOwner;
            this.isCreateAccount = false;
            this.ownerName = "";
            this.amount = 0;
            this.branchId = "";
        }
    }

    public void action() {
        try {
            // Find CentralManager service
            DFAgentDescription template = new DFAgentDescription();
            ServiceDescription sd = new ServiceDescription();
            sd.setType("central-bank-service");
            template.addServices(sd);

            DFAgentDescription[] results = DFService.search(myAgent, template);

            if (results.length > 0) {
                ACLMessage msg = new ACLMessage(ACLMessage.REQUEST);
                msg.addReceiver(results[0].getName());

                // Build message content based on operation
                String content;
                if (isCreateAccount) {
                    // CREATE_ACCOUNT: name + amount + branch
                    content = operation + ":" + ownerName + ":" + amount + ":" + branchId;
                } else if (operation.equals("LIST_ACCOUNTS")) {
                    // LIST_ACCOUNTS: doar operația
                    content = operation;
                } else if (operation.equals("CHECK_BALANCE")) {
                    // CHECK_BALANCE: account number
                    content = operation + ":" + accountNumber;
                } else {
                    // DEPOSIT/WITHDRAWAL: account + amount + branch
                    content = operation + ":" + accountNumber + ":" + amount + ":" + branchId;
                }

                msg.setContent(content);
                myAgent.send(msg);

                System.out.println("📤 Sent " + operation + " request to CentralManager");

            } else {
                System.out.println("❌ No central bank service found!");
            }
        } catch (FIPAException e) {
            e.printStackTrace();
            System.out.println("❌ Error finding CentralManager: " + e.getMessage());
        }
    }
}
