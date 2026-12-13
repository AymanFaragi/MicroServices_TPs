package tp.jms.pubsub;

import jakarta.jms.*;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;

public class Commentateur {
    public static void main(String[] args) throws Exception {
        String[][] evenements = {
                {"0' Coup d'envoi", "DEBUT"},
                {"23' BUT ! 1-0", "BUT"},
                {"41' Carton jaune", "CARTON"},
                {"67' BUT ! 1-1", "BUT"},
                {"90' Fin du match", "FIN"}
        };
        ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");

        try (Connection connection = factory.createConnection()) {
            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            MessageProducer producer = session.createProducer(session.createTopic("match.direct"));

            for (int i = 0; i < evenements.length; i++) {
                TextMessage message = session.createTextMessage(evenements[i][0]);
                message.setStringProperty("type", evenements[i][1]);
                producer.send(message);
                System.out.println("Publié [" + evenements[i][1] + "] : " + evenements[i][0]);
                if (i < evenements.length - 1) {
                    Thread.sleep(2000);
                }
            }
        }
    }
}
