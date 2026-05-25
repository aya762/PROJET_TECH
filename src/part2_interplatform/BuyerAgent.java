package part2_interplatform;

import jade.core.Agent;
import jade.core.AID;
import jade.core.behaviours.OneShotBehaviour;
import jade.lang.acl.ACLMessage;

/**
 * BuyerAgent — vit sur Platform1 (port 1099).
 *
 * Simule la migration inter-platform :
 *   1. Construit son "état" (liste des vendeurs cibles)
 *   2. L'envoie au MigrationReceiverAgent sur Platform2
 *   3. Se suicide → Platform1 n'a plus de BuyerAgent
 *
 * Le MigrationReceiverAgent sur Platform2 reprend alors le travail.
 */
public class BuyerAgent extends Agent {

    private String[] sellerNames;

    @Override
    protected void setup() {
        Object[] args = getArguments();
        if (args == null || args.length == 0) {
            System.out.println("[BuyerAgent@Platform1] Aucun vendeur — arrêt.");
            doDelete();
            return;
        }

        sellerNames = new String[args.length];
        for (int i = 0; i < args.length; i++) {
            sellerNames[i] = (String) args[i];
        }

        System.out.println("[BuyerAgent@Platform1] Démarré. Préparation de la migration vers Platform2...");

        addBehaviour(new OneShotBehaviour() {
            @Override
            public void action() {
                // ── Construire l'AID du MigrationReceiverAgent sur Platform2 ──
                // Format JADE inter-platform : nom@platformID:adresse
                AID receiverAID = new AID("MigrationReceiver@Platform2", AID.ISGUID);
                receiverAID.addAddresses("http://localhost:7778/acc"); // adresse JADE Platform2

                // ── Sérialiser l'état dans le contenu du message ──────────────
                // On envoie la liste des vendeurs séparés par ";"
                StringBuilder state = new StringBuilder();
                for (int i = 0; i < sellerNames.length; i++) {
                    state.append(sellerNames[i]);
                    if (i < sellerNames.length - 1) state.append(";");
                }

                ACLMessage migrate = new ACLMessage(ACLMessage.REQUEST);
                migrate.addReceiver(receiverAID);
                migrate.setContent(state.toString());
                migrate.setOntology("AGENT-MIGRATION");
                migrate.setConversationId("migration-" + System.currentTimeMillis());

                send(migrate);

                System.out.println("[BuyerAgent@Platform1] État envoyé à MigrationReceiver@Platform2");
                System.out.println("[BuyerAgent@Platform1] Départ de Platform1 (suicide)...");

                // ── Se suicider = simuler le "départ" de Platform1 ───────────
                doDelete();
            }
        });
    }

    @Override
    protected void takeDown() {
        System.out.println("[BuyerAgent@Platform1] Agent supprimé de Platform1. Migration effectuée !");
    }
}
