package tp.jms.pubsub;

import jakarta.jms.*;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;

public class Supporter {
    public static void main(String[] args) throws Exception {
        String nom = args.length > 0 ? args[0] : "Supporter-" + ProcessHandle.current().pid();

        ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");
        Connection connection = factory.createConnection();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> Outils.fermer(connection)));

        Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
        Topic topic = session.createTopic("match.direct");
        MessageConsumer consumer = session.createConsumer(topic);
        consumer.setMessageListener(m -> System.out.println("[" + nom + "] " + Outils.texte(m)));
        connection.start();

        System.out.println(nom + " suit le match (Ctrl+C pour quitter)");
        Thread.currentThread().join();
    }
}
