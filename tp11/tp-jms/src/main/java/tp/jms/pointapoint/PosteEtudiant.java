package tp.jms.pointapoint;

import jakarta.jms.*;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;

public class PosteEtudiant {
    public static void main(String[] args) throws JMSException {
        ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");

        try (Connection connection = factory.createConnection()) {
            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            MessageProducer producer = session.createProducer(session.createQueue("impressions"));

            for (int i = 1; i <= 6; i++) {
                TextMessage document = session.createTextMessage("Document " + i + " : Rapport_" + i + ".pdf");
                producer.send(document);
                System.out.println("Envoyé : " + document.getText());
            }
        }
    }
}
