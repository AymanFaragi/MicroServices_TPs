package tp.jms;

import jakarta.jms.Connection;
import jakarta.jms.ConnectionFactory;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;

public class TestConnexion {
    public static void main(String[] args) throws Exception {
        ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");

        try (Connection connection = factory.createConnection()) {
            System.out.println("Connexion réussie");
            Thread.sleep(15000);
        }
        System.out.println("Connexion fermée");
    }
}
