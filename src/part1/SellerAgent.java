package part1;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.OneShotBehaviour;
import jade.lang.acl.ACLMessage;
import jade.core.AID;

import java.util.HashSet;
import java.util.Set;

public class SellerAgent extends Agent {

    private String productName = "Phone";

    private int startingPrice = 100;
    private int reservePrice = 800;
    private int currentPrice;

    private int auctionTime = 30000; // 30 seconds
    private long lastBidTime;

    private String winningBuyer = null;

    private int numberOfBuyers = 4;
    private Set<String> stoppedBuyers = new HashSet<>();

    private boolean auctionEnded = false;

    protected void setup() {
        System.out.println("Seller agent " + getLocalName() + " is ready.");

        addBehaviour(new SendStartingPriceBehaviour());
        addBehaviour(new ReceiveBidsBehaviour());
    }

    private class SendStartingPriceBehaviour extends OneShotBehaviour {
        public void action() {
            currentPrice = startingPrice;

            System.out.println("Seller: Product for sale = " + productName);
            System.out.println("Seller: Starting auction with price " + currentPrice);

            ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
            msg.setContent(Integer.toString(currentPrice));

            for (int i = 1; i <= numberOfBuyers; i++) {
                msg.addReceiver(new AID("BuyerAgent" + i, AID.ISLOCALNAME));
            }

            send(msg);

            lastBidTime = System.currentTimeMillis();
        }
    }

    private class ReceiveBidsBehaviour extends CyclicBehaviour {
        public void action() {
            if (auctionEnded) {
                block();
                return;
            }

            ACLMessage msg = receive();

            if (msg != null) {
                String content = msg.getContent();

                if (content.startsWith("STOP")) {
                    String[] parts = content.split(" ");
                    String buyerName = parts[1];

                    stoppedBuyers.add(buyerName);

                    System.out.println("Seller: " + buyerName + " stopped bidding.");

                    if (stoppedBuyers.size() == numberOfBuyers) {
                        System.out.println("Seller: All buyers stopped bidding.");
                        endAuction();
                    }

                    return;
                }

                String[] parts = content.split(" ");

                String buyerName = parts[0];
                int bidAmount = Integer.parseInt(parts[1]);

                if (bidAmount > currentPrice) {
                    currentPrice = bidAmount;
                    winningBuyer = buyerName;
                    lastBidTime = System.currentTimeMillis();

                    System.out.println("Seller: New highest bid " + currentPrice + " from " + buyerName);

                    ACLMessage update = new ACLMessage(ACLMessage.INFORM);
                    update.setContent(Integer.toString(currentPrice));

                    for (int i = 1; i <= numberOfBuyers; i++) {
                        update.addReceiver(new AID("BuyerAgent" + i, AID.ISLOCALNAME));
                    }

                    send(update);
                }

            } else {
                if (System.currentTimeMillis() - lastBidTime > auctionTime) {
                    System.out.println("Seller: Auction time ended.");
                    endAuction();
                } else {
                    block(1000);
                }
            }
        }
    }

    private void endAuction() {
        if (auctionEnded) {
            return;
        }

        auctionEnded = true;

        System.out.println("Seller: Auction ended.");

        if (winningBuyer != null && currentPrice > reservePrice) {
            System.out.println("Product sold: " + productName);
            System.out.println("Winner: " + winningBuyer);
            System.out.println("Final price: " + currentPrice);
        } else if (winningBuyer != null) {
            System.out.println("Product not sold. Reserve price not reached.");
            System.out.println("Highest bid: " + currentPrice + " from " + winningBuyer);
        } else {
            System.out.println("Product not sold. No bids received.");
        }

        ACLMessage endMsg = new ACLMessage(ACLMessage.INFORM);
        endMsg.setContent("END");

        for (int i = 1; i <= numberOfBuyers; i++) {
            endMsg.addReceiver(new AID("BuyerAgent" + i, AID.ISLOCALNAME));
        }

        send(endMsg);

        doDelete();
    }
}