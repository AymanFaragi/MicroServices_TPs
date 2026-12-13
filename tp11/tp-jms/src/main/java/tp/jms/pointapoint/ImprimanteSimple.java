package tp.jms.pointapoint;

import jakarta.jms.*;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;

public class ImprimanteSimple {
    public static void main(String[] args) throws JMSException {
        ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");

        try (Connection connection = factory.createConnection()) {
            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            MessageConsumer consumer = session.createConsumer(session.createQueue("impressions"));
            connection.start();

            Message message;
            while ((message = consumer.receive(5000)) != null) {
                System.out.println("Impression : " + ((TextMessage) message).getText());
            }
            System.out.println("Aucun document depuis 5 secondes, arrêt de l'imprimante.");
        }
    }
}
