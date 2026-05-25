package part2_intercontainers;

import jade.core.Agent;
import jade.core.ContainerID;
import jade.core.behaviours.OneShotBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;
import jade.core.AID;
import java.util.HashMap;
import java.util.Map;

public class BuyerAgent extends Agent {

    private String[] sellerNames;
    private Map<String, Double> scores = new HashMap<>();
    private int currentSellerIndex = 0;
    private String homeContainer = "Buyer-Container";

    protected void setup() {
        Object[] args = getArguments();
        if (args != null && args.length > 0) {
            sellerNames = new String[args.length];
            for (int i = 0; i < args.length; i++) {
                sellerNames[i] = (String) args[i];
            }
            System.out.println("Buyer ready. Will visit sellers: " +
                java.util.Arrays.toString(sellerNames));
            addBehaviour(new MigrateBehaviour());
        }
    }

    private class MigrateBehaviour extends OneShotBehaviour {
        public void action() {
            System.out.println("Buyer migrating to Seller-Container...");
            addBehaviour(new NegotiateBehaviour());
            doMove(new ContainerID("Seller-Container", null));
        }
    }

    private class NegotiateBehaviour extends OneShotBehaviour {
        public void action() {
            if (currentSellerIndex < sellerNames.length) {
                String sellerName = sellerNames[currentSellerIndex];
                System.out.println("Buyer arrived in Seller-Container. Negotiating with " + sellerName);

                ACLMessage cfp = new ACLMessage(ACLMessage.CFP);
                cfp.addReceiver(new AID(sellerName, AID.ISLOCALNAME));
                cfp.setContent("product-request");
                send(cfp);

                MessageTemplate mt = MessageTemplate.MatchPerformative(ACLMessage.PROPOSE);
                long start = System.currentTimeMillis();
                while (System.currentTimeMillis() - start < 5000) {
                    ACLMessage reply = receive(mt);
                    if (reply != null) {
                        String[] content = reply.getContent().split(",");
                        double price        = Double.parseDouble(content[0]);
                        double deliveryTime = Double.parseDouble(content[1]);
                        double quality      = Double.parseDouble(content[2]);
                        double userRatings  = Double.parseDouble(content[3]);
                        double stock        = Double.parseDouble(content[4]);

                        double score = ProductEvaluator.evaluateProduct(
                            price, deliveryTime, quality, userRatings, stock);

                        scores.put(sellerName, score);
                        System.out.println("Score of " + sellerName + " : " + score);
                        break;
                    }
                    block(500);
                }
                currentSellerIndex++;
                doMove(new ContainerID(homeContainer, null));
            }
        }
    }

    protected void afterMove() {
        System.out.println("Buyer arrived in: " + here().getName());

        if (currentSellerIndex < sellerNames.length) {
            addBehaviour(new MigrateBehaviour());
        } else {
            addBehaviour(new ChooseBestBehaviour());
        }
    }

    private class ChooseBestBehaviour extends OneShotBehaviour {
        public void action() {
            String best = null;
            double bestScore = -1;

            for (Map.Entry<String, Double> entry : scores.entrySet()) {
                if (entry.getValue() > bestScore) {
                    bestScore = entry.getValue();
                    best = entry.getKey();
                }
            }

            System.out.println("=== Best seller: " + best +
                             " with score: " + bestScore + " ===");

            ACLMessage accept = new ACLMessage(ACLMessage.ACCEPT_PROPOSAL);
            accept.addReceiver(new AID(best, AID.ISLOCALNAME));
            accept.setContent("accept-offer");
            send(accept);

            doDelete();
        }
    }

    protected void takeDown() {
        System.out.println("Buyer agent terminated.");
    }
}