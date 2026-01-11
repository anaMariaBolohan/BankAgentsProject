package behaviours;

import jade.core.Agent;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;

public class RegisterInDFBehaviour extends jade.core.behaviours.OneShotBehaviour {

    private Agent agent;
    private String serviceType;
    private String serviceName;

    public RegisterInDFBehaviour(Agent agent, String serviceType, String serviceName) {
        super(agent);
        this.agent = agent;
        this.serviceType = serviceType;
        this.serviceName = serviceName;
    }

    public void action() {
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(agent.getAID());

        ServiceDescription sd = new ServiceDescription();
        sd.setType(serviceType);
        sd.setName(serviceName);
        dfd.addServices(sd);

        try {
            DFService.register(agent, dfd);
            System.out.println(agent.getLocalName() + " registered service: " + serviceName);
        } catch (FIPAException e) {
            e.printStackTrace();
        }
    }
}
