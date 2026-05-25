package part2_interplatform;

import jade.core.Agent;
import jade.core.AID;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.OneShotBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

/**
 * MigrationReceiverAgent — vit sur Platform2 (port 1100).
 *
 * Simule la migration inter-platform :
 *   1. Attend le message d'état du BuyerAgent venant de Platform1
 *   2. Reconstruit l'état reçu (liste des vendeurs)
 *   3. Lance la négociation avec les SellerAgents locaux
 *
 * C'est lui qui "incarne" le BuyerAgent après sa migration.
 */
public class MigrationReceiverAgent extends Agent {

    @Override
    protected void setup() {
        System.out.println("[MigrationReceiver@Platform2] En attente de l'agent migrant...");

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                // Attendre le message de migration
                MessageTemplate mt = MessageTemplate.and(
                        MessageTemplate.MatchPerformative(ACLMessage.REQUEST),
                        MessageTemplate.MatchOntology("AGENT-MIGRATION")
                );

                ACLMessage msg = receive(mt);

                if (msg != null) {
                    System.out.println("[MigrationReceiver@Platform2] Agent reçu de : "
                            + msg.getSender().getName());
                    System.out.println("[MigrationReceiver@Platform2] Reconstruction de l'état...");

                    // ── Désérialiser l'état : reconstruire la liste des vendeurs ──
                    String content = msg.getContent();
                    String[] sellerFullNames = content.split(";");

                    // Construire les AIDs des vendeurs locaux (même plateforme Platform2)
                    AID[] sellerAIDs = new AID[sellerFullNames.length];
                    for (int i = 0; i < sellerFullNames.length; i++) {
                        // "Seller1@Platform2" → on prend juste "Seller1" (local)
                        String localName = sellerFullNames[i].split("@")[0];
                        sellerAIDs[i] = new AID(localName, AID.ISLOCALNAME);
                    }

                    System.out.println("[MigrationReceiver@Platform2] Migration réussie !");
                    System.out.println("[MigrationReceiver@Platform2] Je suis maintenant le BuyerAgent sur Platform2.");

                    // Lancer la négociation
                    addBehaviour(new NegotiationBehaviour(sellerAIDs));
                    removeBehaviour(this); // plus besoin d'attendre
                } else {
                    block();
                }
            }
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Comportement de négociation 
    // ─────────────────────────────────────────────────────────────────────────
    private class NegotiationBehaviour extends OneShotBehaviour {

        private final AID[] sellerAIDs;

        NegotiationBehaviour(AID[] sellerAIDs) {
            this.sellerAIDs = sellerAIDs;
        }

        @Override
        public void action() {
            System.out.println("[MigrationReceiver@Platform2] Envoi CFP à "
                    + sellerAIDs.length + " vendeurs...");

            // Envoyer CFP à tous les vendeurs
            ACLMessage cfp = new ACLMessage(ACLMessage.CFP);
            for (AID seller : sellerAIDs) {
                cfp.addReceiver(seller);
            }
            cfp.setContent("request-offer");
            send(cfp);

            // Collecter toutes les réponses
            MessageTemplate mt      = MessageTemplate.MatchPerformative(ACLMessage.PROPOSE);
            ACLMessage[]    replies = new ACLMessage[sellerAIDs.length];
            int             count   = 0;

            while (count < sellerAIDs.length) {
                ACLMessage reply = blockingReceive(mt);
                if (reply != null) {
                    replies[count++] = reply;
                    System.out.println("[MigrationReceiver@Platform2] Offre de "
                            + reply.getSender().getLocalName()
                            + " → " + reply.getContent());
                }
            }

            // Choisir la meilleure offre
            ACLMessage bestOffer = null;
            double     bestTotal = Double.MAX_VALUE;

            for (ACLMessage reply : replies) {
                String[] parts = reply.getContent().split(",");
                double total   = Double.parseDouble(parts[0]) + Double.parseDouble(parts[1]);
                if (total < bestTotal) {
                    bestTotal = total;
                    bestOffer = reply;
                }
            }

            // Accepter la meilleure, rejeter les autres
            if (bestOffer != null) {
                System.out.printf("[MigrationReceiver@Platform2] Meilleure offre : %s | Total : %.2f%n",
                        bestOffer.getSender().getLocalName(), bestTotal);

                ACLMessage accept = bestOffer.createReply();
                accept.setPerformative(ACLMessage.ACCEPT_PROPOSAL);
                accept.setContent("buy");
                send(accept);

                for (ACLMessage reply : replies) {
                    if (reply != bestOffer) {
                        ACLMessage reject = reply.createReply();
                        reject.setPerformative(ACLMessage.REJECT_PROPOSAL);
                        reject.setContent("rejected");
                        send(reject);
                    }
                }
            }
        }
    }
}
