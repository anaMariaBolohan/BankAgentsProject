package agents;

import jade.core.Agent;
import jade.core.behaviours.OneShotBehaviour;
import behaviours.*;

public class UserAgent extends Agent {

    private String userName;

    protected void setup() {
        Object[] args = getArguments();
        if (args != null && args.length > 0) {
            userName = (String) args[0];
        } else {
            userName = "User-" + (int) (Math.random() * 1000);
        }

        System.out.println("UserAgent " + getAID().getName() + " (" + userName + ") is ready.");

        // Wait for DF to be populated
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Agent is ready for manual commands via GUI
        System.out.println("UserAgent ready for commands.");
    }

    protected void takeDown() {
        System.out.println("UserAgent " + getAID().getName() + " terminating.");
    }
}
