package tp.jms.pointapoint;

import jakarta.jms.*;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;

public class Imprimante implements MessageListener {

    private final String nom;

    public Imprimante(String nom) {
        this.nom = nom;
    }

    @Override
    public void onMessage(Message message) {
        try {
            System.out.println("[" + nom + "] imprime : " + ((TextMessage) message).getText());
        } catch (JMSException e) {
            System.out.println("[" + nom + "] message illisible : " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        String nom = args.length > 0 ? args[0] : "Imprimante-" + ProcessHandle.current().pid();

        ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");
        Connection connection = factory.createConnection();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> fermer(connection)));

        Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
        MessageConsumer consumer = session.createConsumer(session.createQueue("impressions"));
        consumer.setMessageListener(new Imprimante(nom));
        connection.start();

        System.out.println(nom + " en attente de documents (Ctrl+C pour quitter)");
        Thread.currentThread().join();
    }

    static void fermer(Connection connection) {
        try {
            connection.close();
        } catch (JMSException ignored) {
        }
    }
}
