
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;

public class MainContainer {

    public static void main(String[] args) {
        System.out.println("=== Banking System Starting ===");
        System.out.println("If port 1099 is busy, trying 1100...");

        int port = 1099;
        boolean started = false;

        // Încearcă porturi diferite
        while (!started && port < 1105) {
            try {
                System.out.println("Trying port " + port + "...");

                Runtime rt = Runtime.instance();
                Profile p = new ProfileImpl();
                p.setParameter(Profile.MAIN_HOST, "localhost");
                p.setParameter(Profile.MAIN_PORT, String.valueOf(port));
                p.setParameter(Profile.GUI, "true");

                AgentContainer mc = rt.createMainContainer(p);

                System.out.println("✓ Successfully started on port " + port);

                // Crează agenții
                createAgents(mc);

                System.out.println("=== Banking System Ready ===");
                System.out.println("Open: http://localhost:" + port);

                started = true;

            } catch (Exception e) {
                System.out.println("✗ Port " + port + " failed: " + e.getMessage());
                port++;
            }
        }

        if (!started) {
            System.err.println("Failed to start on any port!");
        }
    }

    private static void createAgents(AgentContainer mc) throws Exception {
        System.out.println("Creating agents...");

        // Central Manager
        mc.createNewAgent("CentralManager", "agents.CentralManagerAgent", null).start();
        Thread.sleep(500);

        // Branches
        String[][] branches = {
            {"BRANCH-001", "Central Branch"},
            {"BRANCH-002", "North Branch"},
            {"BRANCH-003", "South Branch"}
        };

        for (int i = 0; i < branches.length; i++) {
            String agentName = "Branch" + (i + 1);
            mc.createNewAgent(agentName, "agents.BranchAgent",
                    new Object[]{branches[i][0], branches[i][1]}).start();
            Thread.sleep(300);
        }

        // Other agents
        mc.createNewAgent("LLMAssistant", "agents.LLMAssistantAgent", null).start();
        Thread.sleep(200);

        mc.createNewAgent("User", "agents.UserAgent", null).start();
        Thread.sleep(200);

        mc.createNewAgent("BankGUI", "agents.UserGUIAgent", null).start();

        System.out.println("✓ All agents created!");
    }
}
