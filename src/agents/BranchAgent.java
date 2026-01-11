package agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import behaviours.*;

public class BranchAgent extends Agent {

    private String branchId;
    private String branchName;

    protected void setup() {
        Object[] args = getArguments();
        if (args != null && args.length > 0) {
            branchId = (String) args[0];
            branchName = (String) args[1];
        } else {
            branchId = "BRANCH-" + (int) (Math.random() * 1000);
            branchName = "Branch " + branchId;
        }

        System.out.println("BranchAgent " + getAID().getName() + " (" + branchName + ") is ready.");

        // Register in DF
        addBehaviour(new RegisterInDFBehaviour(this, "bank-service", "branch-" + branchId));

        // Add behaviour to handle user requests
        addBehaviour(new CyclicBehaviour(this) {
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    String content = msg.getContent();
                    System.out.println(branchName + " received: " + content);

                    // Forward to CentralManager
                    ACLMessage forward = new ACLMessage(ACLMessage.REQUEST);
                    forward.addReceiver(msg.getSender());
                    forward.setContent(content + ":" + branchId);
                    send(forward);
                } else {
                    block();
                }
            }
        });
    }

    protected void takeDown() {
        System.out.println("BranchAgent " + getAID().getName() + " terminating.");
    }
}
