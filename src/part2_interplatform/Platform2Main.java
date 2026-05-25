package part2_interplatform;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import jade.wrapper.StaleProxyException;

public class Platform2Main {
    public static void main(String[] args) {
        Runtime rt = Runtime.instance();

        Profile p = new ProfileImpl();
        p.setParameter(Profile.MAIN_HOST, "localhost");
        p.setParameter(Profile.MAIN_PORT, "1100");
        p.setParameter(Profile.PLATFORM_ID, "Platform2");
        p.setParameter(Profile.GUI, "true");
        p.setParameter(Profile.MTPS, "jade.mtp.http.MessageTransportProtocol(http://localhost:7778/acc)");

        AgentContainer container = rt.createMainContainer(p);

        try {
            for (int i = 1; i <= 4; i++) {
                AgentController seller = container.createNewAgent(
                        "Seller" + i,
                        SellerAgent.class.getName(),
                        null);
                seller.start();
            }

            AgentController receiver = container.createNewAgent(
                    "MigrationReceiver",
                    MigrationReceiverAgent.class.getName(),
                    null);
            receiver.start();

        } catch (StaleProxyException e) {
            e.printStackTrace();
        }
    }
}