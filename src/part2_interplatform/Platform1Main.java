package part2_interplatform;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import jade.wrapper.StaleProxyException;

/**
 * PLATEFORME 1 — port 1099
 * Contient le BuyerAgent qui va "migrer" vers Platform2.
 *
 *
 * Ce que fait le BuyerAgent :
 *   1. Démarre sur Platform1
 *   2. Envoie son état (liste des vendeurs) au MigrationReceiverAgent sur Platform2
 *   3. Se suicide → simule le départ de Platform1
 *   4. Le MigrationReceiverAgent sur Platform2 prend le relai et négocie
 */
public class Platform1Main {
    public static void main(String[] args) {
        Runtime rt = Runtime.instance();

        Profile p = new ProfileImpl();
        p.setParameter(Profile.MAIN_HOST, "localhost");
        p.setParameter(Profile.MAIN_PORT, "1099");
        p.setParameter(Profile.PLATFORM_ID, "Platform1");
        p.setParameter(Profile.GUI, "true");

        AgentContainer container = rt.createMainContainer(p);

        try {
            // BuyerAgent avec la liste des vendeurs distants
            // Format : "nom@plateforme" pour adresser des agents inter-platform
            String[] sellerNames = {
                "Seller1@Platform2",
                "Seller2@Platform2",
                "Seller3@Platform2",
                "Seller4@Platform2"
            };

            AgentController buyer = container.createNewAgent(
                    "Buyer",
                    BuyerAgent.class.getName(),
                    sellerNames);
            buyer.start();

        } catch (StaleProxyException e) {
            e.printStackTrace();
        }
    }
}
