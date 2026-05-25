package part4;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentController;
import jade.wrapper.ContainerController;

public class MainPart4 {

    public static void main(String[] args) {
        Runtime rt = Runtime.instance();

        Profile p = new ProfileImpl();
        p.setParameter(Profile.MAIN_HOST, "localhost");
        p.setParameter(Profile.MAIN_PORT, "1100");
        p.setParameter(Profile.GUI, "true");

        ContainerController container = rt.createMainContainer(p);

        try {
            AgentController robot1 = container.createNewAgent(
                    "RobotAgent1",
                    "part4.RobotAgent",
                    null
            );
            robot1.start();

            AgentController robot2 = container.createNewAgent(
                    "RobotAgent2",
                    "part4.RobotAgent",
                    null
            );
            robot2.start();

            AgentController planner = container.createNewAgent(
                    "PlannerAgent",
                    "part4.PlannerAgent",
                    null
            );
            planner.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}