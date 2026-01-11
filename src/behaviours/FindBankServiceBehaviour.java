package behaviours;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;

public class FindBankServiceBehaviour extends CyclicBehaviour {

    public FindBankServiceBehaviour(Agent agent) {
        super(agent);
    }

    public void action() {
        try {
            DFAgentDescription template = new DFAgentDescription();
            ServiceDescription sd = new ServiceDescription();
            sd.setType("bank-service");
            template.addServices(sd);

            DFAgentDescription[] results = DFService.search(myAgent, template);

            if (results.length > 0) {
                System.out.println("Found bank services:");
                for (DFAgentDescription result : results) {
                    System.out.println("  - " + result.getName().getLocalName());
                }
            }

            // Wait before next search
            Thread.sleep(10000);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
