package behaviours;

import jade.core.Agent;
import jade.core.behaviours.OneShotBehaviour;
import jade.lang.acl.ACLMessage;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;

public class ShutdownBehaviour extends OneShotBehaviour {

    public ShutdownBehaviour(Agent agent) {
        super(agent);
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
                msg.setContent("SHUTDOWN");
                myAgent.send(msg);
                System.out.println("Shutdown signal sent to CentralManager");
            }
        } catch (FIPAException e) {
            e.printStackTrace();
        }
    }
}
