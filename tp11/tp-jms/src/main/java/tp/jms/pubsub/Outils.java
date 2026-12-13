package tp.jms.pubsub;

import jakarta.jms.Connection;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;

class Outils {

    static String texte(Message message) {
        try {
            return ((TextMessage) message).getText() + "  (type=" + message.getStringProperty("type") + ")";
        } catch (JMSException e) {
            return "message illisible : " + e.getMessage();
        }
    }

    static void fermer(Connection connection) {
        try {
            connection.close();
        } catch (JMSException ignored) {
        }
    }
}
