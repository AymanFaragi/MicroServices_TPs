package ma.ensakh.messagerie;

import javax.mail.AuthenticationFailedException;
import javax.mail.Flags;
import javax.mail.Folder;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.Part;
import javax.mail.Session;
import javax.mail.Store;
import java.io.IOException;
import java.util.Arrays;
import java.util.Properties;

public class EmailReaderPOP3 {

    private final MailConfig config;

    public EmailReaderPOP3(MailConfig config) {
        this.config = config;
    }

    public void lirePOP3() {
        Store store = null;
        Folder inbox = null;
        try {
            Properties proprietes = new Properties();
            proprietes.put("mail.store.protocol", "pop3s");
            store = Session.getInstance(proprietes).getStore("pop3s");
            store.connect(config.get("pop.host"), Integer.parseInt(config.get("pop.port")),
                    "recent:" + config.get("mail.username"), config.get("mail.password"));
            inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_ONLY);

            int total = inbox.getMessageCount();
            System.out.println("Total : " + total + " messages");
            if (total == 0) {
                return;
            }

            System.out.println("=== 3 premiers messages");
            for (int i = 1; i <= Math.min(3, total); i++) {
                afficher(inbox.getMessage(i));
            }
            System.out.println("=== 3 derniers messages");
            for (int i = Math.max(1, total - 2); i <= total; i++) {
                afficher(inbox.getMessage(i));
            }

            Message dernier = inbox.getMessage(total);
            System.out.println("=== Contenu du dernier message");
            System.out.println(contenu(dernier));

            System.out.println("=== Drapeaux");
            Flags permanents = inbox.getPermanentFlags();
            System.out.println("SEEN pris en charge : " + (permanents.contains(Flags.Flag.SEEN) ? "oui" : "non"));
            dernier.setFlag(Flags.Flag.SEEN, true);
            System.out.println("Après setFlag(SEEN, true) : " + (dernier.isSet(Flags.Flag.SEEN) ? "Lu" : "Non lu")
                    + " (copie locale uniquement)");
        } catch (AuthenticationFailedException e) {
            System.out.println("Erreur : connexion POP3 refusée (" + e.getMessage()
                    + "). Vérifiez que l'accès POP est activé dans Gmail.");
        } catch (MessagingException | IOException e) {
            System.out.println("Erreur POP3 : " + e.getMessage());
        } finally {
            try {
                if (inbox != null && inbox.isOpen()) {
                    inbox.close(false);
                }
                if (store != null) {
                    store.close();
                }
            } catch (MessagingException e) {
                System.out.println("Erreur à la fermeture : " + e.getMessage());
            }
        }
    }

    private static String contenu(Part part) throws MessagingException, IOException {
        String texte = chercher(part, "text/plain");
        return texte != null ? texte : chercher(part, "text/html");
    }

    private static String chercher(Part part, String type) throws MessagingException, IOException {
        if (part.isMimeType(type) && !Part.ATTACHMENT.equalsIgnoreCase(part.getDisposition())) {
            return (String) part.getContent();
        }
        if (part.isMimeType("multipart/*")) {
            Multipart multipart = (Multipart) part.getContent();
            for (int i = 0; i < multipart.getCount(); i++) {
                String trouve = chercher(multipart.getBodyPart(i), type);
                if (trouve != null) {
                    return trouve;
                }
            }
        }
        return null;
    }

    private static void afficher(Message message) throws MessagingException {
        System.out.println("  " + message.getSentDate() + " | " + Arrays.toString(message.getFrom())
                + " | " + message.getSubject());
    }

    public static void main(String[] args) {
        new EmailReaderPOP3(new MailConfig()).lirePOP3();
    }
}
