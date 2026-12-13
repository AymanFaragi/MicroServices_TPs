package tp.jms.pubsub;

import jakarta.jms.*;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;

public class AlerteButs {
    public static void main(String[] args) throws Exception {
        ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");
        Connection connection = factory.createConnection();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> Outils.fermer(connection)));

        Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
        Topic topic = session.createTopic("match.direct");
        MessageConsumer alertes = session.createConsumer(topic, "type = 'BUT'");
        alertes.setMessageListener(m -> System.out.println("[Alerte but] " + Outils.texte(m)));
        connection.start();

        System.out.println("Alertes buts actives (Ctrl+C pour quitter)");
        Thread.currentThread().join();
    }
}
