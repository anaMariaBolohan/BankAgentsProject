package agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import behaviours.RegisterInDFBehaviour;

public class LLMAssistantAgent extends Agent {

    protected void setup() {
        System.out.println("LLMAssistantAgent " + getAID().getName() + " is ready.");

        // Register in DF
        addBehaviour(new RegisterInDFBehaviour(this, "llm-service", "financial-assistant"));

        // Add behaviour to handle requests
        addBehaviour(new CyclicBehaviour(this) {
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    System.out.println("LLMAssistant received: " + msg.getContent());

                    // Simulate LLM response
                    String response = generateLLMResponse(msg.getContent());

                    ACLMessage reply = msg.createReply();
                    reply.setPerformative(ACLMessage.INFORM);
                    reply.setContent(response);
                    send(reply);

                    System.out.println("LLMAssistant sent: " + response);
                } else {
                    block();
                }
            }
        });
    }

    private String generateLLMResponse(String query) {
        // Simulated LLM responses
        if (query.contains("balance") || query.contains("cont")) {
            return "Pentru a verifica soldul, folosiți butonul 'Check Balance' introducând numărul contului.";
        } else if (query.contains("deposit") || query.contains("depunere")) {
            return "Pentru depunere, introduceți numărul contului și suma, apoi apăsați 'Deposit'.";
        } else if (query.contains("withdraw") || query.contains("retragere")) {
            return "Pentru retragere, asigurați-vă că aveți fonduri suficiente. Introduceți suma și apăsați 'Withdraw'.";
        } else if (query.contains("create") || query.contains("deschide")) {
            return "Pentru a deschide un cont, completați numele, depozitul inițial și alegeți filiala, apoi apăsați 'Create Account'.";
        } else if (query.contains("help") || query.contains("ajutor")) {
            return """
                    Sistem bancar - Comenzi disponibile:
                    1. Deschidere cont nou
                    2. Depunere bani
                    3. Retragere bani
                    4. Verificare sold
                    5. Închidere sistem""";
        } else {
            return "Vă pot ajuta cu operațiuni bancare: deschidere cont, depuneri, retrageri, verificare sold. Ce operațiune doriți?";
        }
    }

    protected void takeDown() {
        System.out.println("LLMAssistantAgent " + getAID().getName() + " terminating.");
    }
}
