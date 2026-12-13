package tp.jms.transaction;

import jakarta.jms.*;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;

public class SaisieNotes {
    public static void main(String[] args) throws JMSException {
        ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");

        try (Connection connection = factory.createConnection()) {
            Session session = connection.createSession(true, Session.SESSION_TRANSACTED);
            MessageConsumer consumer = session.createConsumer(session.createQueue("notes"));
            connection.start();

            Message message;
            while ((message = consumer.receive(3000)) != null) {
                String texte = ((TextMessage) message).getText();
                int tentative = message.getIntProperty("JMSXDeliveryCount");
                try {
                    double note = Double.parseDouble(texte);
                    session.commit();
                    System.out.println("Tentative " + tentative + " | note " + note + " -> COMMIT : note enregistrée");
                } catch (NumberFormatException e) {
                    session.rollback();
                    System.out.println("Tentative " + tentative + " | note '" + texte + "' invalide -> ROLLBACK");
                }
            }
            System.out.println("Plus aucune note dans la queue notes.");
        }
    }
}
