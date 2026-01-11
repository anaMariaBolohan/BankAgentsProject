package agents;

import jade.core.Agent;
import behaviours.*;

public class CentralManagerAgent extends Agent {

    protected void setup() {
        System.out.println("CentralManagerAgent " + getAID().getName() + " is ready.");

        // Register in DF
        addBehaviour(new RegisterInDFBehaviour(this, "central-bank-service", "central-bank-service"));

        // Add main behaviour
        addBehaviour(new CentralManagerBehaviour(this));
    }

    protected void takeDown() {
        System.out.println("CentralManagerAgent " + getAID().getName() + " terminating.");
    }
}
