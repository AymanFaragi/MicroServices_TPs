package tp.jms.transaction;

import jakarta.jms.*;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;

public class Inscription {

    // -Ddossier.incomplet=true pour simuler un dossier incomplet
    static final boolean DOSSIER_INCOMPLET = Boolean.getBoolean("dossier.incomplet");

    public static void main(String[] args) throws Exception {
        ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");

        try (Connection connection = factory.createConnection()) {
            Session session = connection.createSession(true, Session.SESSION_TRANSACTED);
            MessageProducer producer = session.createProducer(session.createQueue("scolarite"));

            try {
                producer.send(session.createTextMessage("INSCRIPTION étudiant 2026-0451"));
                System.out.println("send(INSCRIPTION) appelé");
                producer.send(session.createTextMessage("FACTURE 1200 DH étudiant 2026-0451"));
                System.out.println("send(FACTURE) appelé");

                System.out.println("Pause de 10 s : la queue scolarite n'a encore rien reçu");
                Thread.sleep(10000);

                if (DOSSIER_INCOMPLET) {
                    throw new Exception("dossier incomplet");
                }
                session.commit();
                System.out.println("COMMIT : inscription et facture envoyées ensemble");
            } catch (Exception e) {
                session.rollback();
                System.out.println("ROLLBACK : inscription annulée (" + e.getMessage() + ")");
            }
        }
    }
}
