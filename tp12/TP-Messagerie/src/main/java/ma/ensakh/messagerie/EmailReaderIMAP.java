package ma.ensakh.messagerie;

import com.sun.mail.imap.IMAPFolder;

import javax.mail.AuthenticationFailedException;
import javax.mail.Flags;
import javax.mail.Folder;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.Part;
import javax.mail.Session;
import javax.mail.Store;
import javax.mail.search.FlagTerm;
import javax.mail.search.SubjectTerm;
import java.io.IOException;
import java.util.Arrays;
import java.util.Properties;

public class EmailReaderIMAP {

    private final MailConfig config;

    public EmailReaderIMAP(MailConfig config) {
        this.config = config;
    }

    private Store connecter() throws MessagingException {
        Properties proprietes = new Properties();
        proprietes.put("mail.store.protocol", "imaps");
        proprietes.put("mail.imaps.peek", "true");
        Store store = Session.getInstance(proprietes).getStore("imaps");
        store.connect(config.get("imap.host"), Integer.parseInt(config.get("imap.port")),
                config.get("mail.username"), config.get("mail.password"));
        return store;
    }

    private interface Traitement {
        void executer(Folder dossier) throws MessagingException, IOException;
    }

    private void avecDossier(String nom, int mode, Traitement traitement) {
        Store store = null;
        Folder dossier = null;
        try {
            store = connecter();
            dossier = store.getFolder(nom);
            dossier.open(mode);
            traitement.executer(dossier);
        } catch (AuthenticationFailedException e) {
            System.out.println("Erreur : connexion IMAP refusée (" + e.getMessage() + ")");
        } catch (MessagingException | IOException e) {
            System.out.println("Erreur IMAP : " + e.getMessage());
        } finally {
            fermer(dossier, store);
        }
    }

    private static void fermer(Folder dossier, Store store) {
        try {
            if (dossier != null && dossier.isOpen()) {
                dossier.close(false);
            }
            if (store != null) {
                store.close();
            }
        } catch (MessagingException e) {
            System.out.println("Erreur à la fermeture : " + e.getMessage());
        }
    }

    public void listerMessages(int nombre) {
        avecDossier("INBOX", Folder.READ_ONLY, inbox -> {
            int total = inbox.getMessageCount();
            System.out.println("Total : " + total + " messages, non lus : " + inbox.getUnreadMessageCount());
            for (int i = total; i > Math.max(0, total - nombre); i--) {
                afficher(inbox.getMessage(i));
            }
        });
    }

    public void lireDernier() {
        avecDossier("INBOX", Folder.READ_ONLY, inbox -> {
            Message message = inbox.getMessage(inbox.getMessageCount());
            afficher(message);
            System.out.println(getEmailContent(message));
        });
    }

    public void piecesDuMessage(String objet) {
        avecDossier("INBOX", Folder.READ_ONLY, inbox -> {
            Message[] trouves = inbox.search(new SubjectTerm(objet));
            if (trouves.length == 0) {
                System.out.println("Aucun message avec l'objet : " + objet);
                return;
            }
            Message message = trouves[trouves.length - 1];
            afficher(message);
            listerPiecesJointes(message);
        });
    }

    public void changerEtat() {
        avecDossier("INBOX", Folder.READ_WRITE, inbox -> {
            Message[] nonLus = inbox.search(new FlagTerm(new Flags(Flags.Flag.SEEN), false));
            if (nonLus.length == 0) {
                System.out.println("Aucun message non lu");
                return;
            }
            Message message = nonLus[nonLus.length - 1];
            System.out.println("Message : " + message.getSubject());
            System.out.println("Avant : " + etat(message));
            message.setFlag(Flags.Flag.SEEN, true);
            System.out.println("Après marquage lu : " + etat(message));
            message.setFlag(Flags.Flag.SEEN, false);
            System.out.println("Après marquage non lu : " + etat(message));
        });
    }

    public void rechercher(String mot) {
        avecDossier("INBOX", Folder.READ_ONLY, inbox -> {
            Message[] trouves = inbox.search(new SubjectTerm(mot));
            System.out.println(trouves.length + " message(s) dont l'objet contient « " + mot + " » :");
            for (Message message : trouves) {
                afficher(message);
            }
            Message[] nonLus = inbox.search(new FlagTerm(new Flags(Flags.Flag.SEEN), false));
            System.out.println(nonLus.length + " message(s) non lu(s), les 5 plus récents :");
            for (int i = nonLus.length - 1; i >= Math.max(0, nonLus.length - 5); i--) {
                afficher(nonLus[i]);
            }
        });
    }

    public void listerDossiers() {
        Store store = null;
        Folder envoyes = null;
        try {
            store = connecter();
            String nomEnvoyes = null;
            System.out.println("Dossiers du compte :");
            for (Folder dossier : store.getDefaultFolder().list("*")) {
                System.out.println("  " + dossier.getFullName());
                if (Arrays.asList(((IMAPFolder) dossier).getAttributes()).contains("\\Sent")) {
                    nomEnvoyes = dossier.getFullName();
                }
            }
            if (nomEnvoyes == null) {
                System.out.println("Dossier des messages envoyés introuvable");
                return;
            }
            envoyes = store.getFolder(nomEnvoyes);
            envoyes.open(Folder.READ_ONLY);
            Message dernier = envoyes.getMessage(envoyes.getMessageCount());
            System.out.println("Dernier message de " + nomEnvoyes + " : " + dernier.getSubject());
        } catch (MessagingException e) {
            System.out.println("Erreur IMAP : " + e.getMessage());
        } finally {
            fermer(envoyes, store);
        }
    }

    public static String getEmailContent(Part part) throws MessagingException, IOException {
        if (part.isMimeType("text/plain") || part.isMimeType("text/html")) {
            return (String) part.getContent();
        }
        if (part.isMimeType("multipart/*")) {
            Multipart multipart = (Multipart) part.getContent();
            StringBuilder contenu = new StringBuilder();
            for (int i = 0; i < multipart.getCount(); i++) {
                Part sousPartie = multipart.getBodyPart(i);
                if (Part.ATTACHMENT.equalsIgnoreCase(sousPartie.getDisposition())) {
                    continue;
                }
                if (part.isMimeType("multipart/alternative") && sousPartie.isMimeType("text/plain")) {
                    return getEmailContent(sousPartie);
                }
                contenu.append(getEmailContent(sousPartie));
            }
            return contenu.toString();
        }
        return "";
    }

    public static void listerPiecesJointes(Message message) throws MessagingException, IOException {
        if (!message.isMimeType("multipart/*")) {
            System.out.println("Aucune pièce jointe");
            return;
        }
        Multipart multipart = (Multipart) message.getContent();
        for (int i = 0; i < multipart.getCount(); i++) {
            Part partie = multipart.getBodyPart(i);
            if (Part.ATTACHMENT.equalsIgnoreCase(partie.getDisposition())) {
                System.out.println("Pièce jointe : " + partie.getFileName());
            }
        }
    }

    private static void afficher(Message message) throws MessagingException {
        System.out.println("  [" + etat(message) + "] " + message.getSentDate() + " | "
                + Arrays.toString(message.getFrom()) + " | " + message.getSubject());
    }

    private static String etat(Message message) throws MessagingException {
        return message.isSet(Flags.Flag.SEEN) ? "Lu" : "Non lu";
    }

    public static void main(String[] args) {
        EmailReaderIMAP lecteur = new EmailReaderIMAP(new MailConfig());
        String test = args.length > 0 ? args[0] : "tous";
        if (test.equals("tous") || test.equals("boite")) {
            System.out.println("=== Boîte de réception (3.1, 3.2)");
            lecteur.listerMessages(5);
        }
        if (test.equals("tous") || test.equals("contenu")) {
            System.out.println("=== Contenu du message le plus récent (3.3)");
            lecteur.lireDernier();
        }
        if (test.equals("tous") || test.equals("pieces")) {
            System.out.println("=== Pièces jointes (3.4)");
            lecteur.piecesDuMessage("jointe");
        }
        if (test.equals("tous") || test.equals("etat")) {
            System.out.println("=== Changement d'état (3.5)");
            lecteur.changerEtat();
        }
        if (test.equals("tous") || test.equals("recherche")) {
            System.out.println("=== Recherche (3.6)");
            lecteur.rechercher("Test");
        }
        if (test.equals("tous") || test.equals("dossiers")) {
            System.out.println("=== Dossiers (3.7)");
            lecteur.listerDossiers();
        }
    }
}
