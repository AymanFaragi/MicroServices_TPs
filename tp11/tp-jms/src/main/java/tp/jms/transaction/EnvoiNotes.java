package tp.jms.transaction;

import jakarta.jms.*;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;

public class EnvoiNotes {
    public static void main(String[] args) throws JMSException {
        ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");

        try (Connection connection = factory.createConnection()) {
            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            MessageProducer producer = session.createProducer(session.createQueue("notes"));

            for (String note : new String[]{"15.5", "12", "abc"}) {
                producer.send(session.createTextMessage(note));
                System.out.println("Note envoyée : " + note);
            }
        }
    }
}
