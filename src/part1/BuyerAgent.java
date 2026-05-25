package part1;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

public class BuyerAgent extends Agent {

    private int maxBidAmount;
    private boolean stopped = false;

    protected void setup() {
        System.out.println(getLocalName() + " started.");

        maxBidAmount = 1000 + (int) (Math.random() * 501);

        System.out.println(getLocalName() + " max bid = " + maxBidAmount);

        addBehaviour(new ReceiveOfferBehaviour());
    }

    private class ReceiveOfferBehaviour extends CyclicBehaviour {
        public void action() {
            ACLMessage msg = receive();

            if (msg != null) {
                String content = msg.getContent();

                if (content.equals("END")) {
                    System.out.println(getLocalName() + ": Auction ended. Stopping.");
                    doDelete();
                    return;
                }

                if (stopped) {
                    System.out.println(getLocalName() + ": Received offer but already stopped.");
                    return;
                }

                int currentPrice = Integer.parseInt(content);

                int increment = 1 + (int) (Math.random() * 10);
                int newBid = currentPrice + increment;

                if (newBid > maxBidAmount) {
                    stopped = true;

                    System.out.println(getLocalName() + ": Reached max bid amount. Stopping bidding.");

                    ACLMessage stopMsg = msg.createReply();
                    stopMsg.setContent("STOP " + getLocalName());
                    send(stopMsg);

                } else {
                    System.out.println(getLocalName() + ": Received offer " + currentPrice + ". Making bid: " + newBid);

                    ACLMessage reply = msg.createReply();
                    reply.setContent(getLocalName() + " " + newBid);
                    send(reply);
                }

            } else {
                block();
            }
        }
    }
}