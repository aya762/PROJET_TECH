package part4;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

public class RobotAgent extends Agent {

    @Override
    protected void setup() {
        System.out.println(getLocalName() + " started and waiting for a distributed plan.");

        addBehaviour(new ReceivePlanBehaviour());
    }

    private class ReceivePlanBehaviour extends CyclicBehaviour {

        @Override
        public void action() {
            ACLMessage msg = receive();

            if (msg != null) {
                String plan = msg.getContent();

                System.out.println("\n" + getLocalName() + " received its sub-plan:");
                System.out.println(plan);

                String[] actions = plan.split(";");

                System.out.println(getLocalName() + " starts executing its distributed plan.");

                for (String action : actions) {
                    System.out.println(getLocalName() + " executes: " + action);

                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }

                System.out.println(getLocalName() + " finished its plan.");
                System.out.println(getLocalName() + " remains alive for JADE interface capture.");

            } else {
                block();
            }
        }
    }
}