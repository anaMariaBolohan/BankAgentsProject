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

    // Constructor for CREATE_ACCOUNT
    public AccountOperationBehaviour(Agent agent, String operation, String ownerName, float amount, String branchId) {
        super(agent);
        this.agent = agent;
        this.operation = operation;
        this.ownerName = ownerName;
        this.amount = amount;
        this.branchId = branchId;
    }

    // Constructor for other operations
    public AccountOperationBehaviour(Agent agent, String operation, String accountNumber, float amount, String branchId) {
        super(agent);
        this.agent = agent;
        this.operation = operation;
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.branchId = branchId;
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
                if (operation.equals("CREATE_ACCOUNT")) {
                    content = operation + ":" + ownerName + ":" + amount + ":" + branchId;
                } else if (operation.equals("LIST_ACCOUNTS")) {
                    content = operation;
                } else {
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
