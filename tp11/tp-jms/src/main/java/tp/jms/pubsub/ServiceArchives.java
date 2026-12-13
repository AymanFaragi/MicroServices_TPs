package tp.jms.pubsub;

import jakarta.jms.*;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;

public class ServiceArchives {
    public static void main(String[] args) throws Exception {
        ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");
        Connection connection = factory.createConnection();
        connection.setClientID("archives");
        Runtime.getRuntime().addShutdownHook(new Thread(() -> Outils.fermer(connection)));

        Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
        Topic topic = session.createTopic("match.direct");
        MessageConsumer archives = session.createDurableSubscriber(topic, "abo-archives");
        archives.setMessageListener(m -> System.out.println("[Archives] " + Outils.texte(m)));
        connection.start();

        System.out.println("Service d'archives connecté (Ctrl+C pour quitter)");
        Thread.currentThread().join();
    }
}
