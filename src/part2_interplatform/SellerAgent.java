package part2_interplatform;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

/**
 * SellerAgent — vit sur Platform2 (port 1100).
 * Répond aux CFP et confirme les commandes.
 */
public class SellerAgent extends Agent {

    private double price;
    private double deliveryPrice;
    private int    deliveryTime;

    @Override
    protected void setup() {
        price         = 100 + Math.random() * 50;
        deliveryPrice = 10  + Math.random() * 20;
        deliveryTime  = 1   + (int)(Math.random() * 5);

        System.out.printf("[%s@Platform2] Prêt — Prix: %.2f | Livraison: %.2f | Délai: %d j%n",
                getLocalName(), price, deliveryPrice, deliveryTime);

        // Répondre aux CFP
        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                MessageTemplate mt  = MessageTemplate.MatchPerformative(ACLMessage.CFP);
                ACLMessage      msg = receive(mt);
                if (msg != null) {
                    ACLMessage reply = msg.createReply();
                    reply.setPerformative(ACLMessage.PROPOSE);
                    reply.setContent(price + "," + deliveryPrice + "," + deliveryTime);
                    send(reply);
                    System.out.println("[" + getLocalName() + "@Platform2] Proposition envoyée.");
                } else {
                    block();
                }
            }
        });

        // Confirmer les commandes acceptées
        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                MessageTemplate mt  = MessageTemplate.MatchPerformative(ACLMessage.ACCEPT_PROPOSAL);
                ACLMessage      msg = receive(mt);
                if (msg != null) {
                    System.out.println("[" + getLocalName() + "@Platform2] Commande confirmée !");
                    ACLMessage confirm = msg.createReply();
                    confirm.setPerformative(ACLMessage.INFORM);
                    confirm.setContent("order-confirmed");
                    send(confirm);
                } else {
                    block();
                }
            }
        });
    }
}
