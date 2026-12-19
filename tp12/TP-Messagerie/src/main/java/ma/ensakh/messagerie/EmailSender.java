package ma.ensakh.messagerie;

import javax.activation.DataHandler;
import javax.activation.FileDataSource;
import javax.mail.AuthenticationFailedException;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.io.File;
import java.util.Properties;

public class EmailSender {

    private final MailConfig config;

    public EmailSender(MailConfig config) {
        this.config = config;
    }

    private Session creerSession() {
        Properties proprietes = new Properties();
        proprietes.put("mail.smtp.host", config.get("smtp.host"));
        proprietes.put("mail.smtp.port", config.get("smtp.port"));
        proprietes.put("mail.smtp.auth", "true");
        proprietes.put("mail.smtp.starttls.enable", "true");
        String utilisateur = config.get("mail.username");
        String motDePasse = config.get("mail.password");
        return Session.getInstance(proprietes, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(utilisateur, motDePasse);
            }
        });
    }

    public boolean envoyerTexte(String destinataires, String objet, String contenu) {
        return envoyerTexte(destinataires, null, objet, contenu);
    }

    public boolean envoyerTexte(String destinataires, String copie, String objet, String contenu) {
        return envoyer(destinataires, copie, objet, message -> message.setText(contenu, "utf-8"));
    }

    public boolean envoyerHtml(String destinataires, String objet, String html) {
        return envoyer(destinataires, null, objet, message -> message.setContent(html, "text/html; charset=utf-8"));
    }

    public boolean envoyerAvecPiece(String destinataires, String objet, String contenu, String cheminFichier) {
        File fichier = new File(cheminFichier);
        if (!fichier.isFile()) {
            System.out.println("Erreur : fichier introuvable (" + cheminFichier + "), aucun email envoyé");
            return false;
        }
        return envoyer(destinataires, null, objet, message -> {
            MimeBodyPart texte = new MimeBodyPart();
            texte.setText(contenu, "utf-8");
            MimeBodyPart piece = new MimeBodyPart();
            piece.setDataHandler(new DataHandler(new FileDataSource(fichier)));
            piece.setFileName(fichier.getName());
            MimeMultipart multipart = new MimeMultipart();
            multipart.addBodyPart(texte);
            multipart.addBodyPart(piece);
            message.setContent(multipart);
        });
    }

    private interface Contenu {
        void remplir(MimeMessage message) throws MessagingException;
    }

    private boolean envoyer(String destinataires, String copie, String objet, Contenu contenu) {
        try {
            MimeMessage message = new MimeMessage(creerSession());
            message.setFrom(new InternetAddress(config.get("mail.username")));
            message.setRecipients(Message.RecipientType.TO, adresses(destinataires));
            if (copie != null && !copie.isBlank()) {
                message.setRecipients(Message.RecipientType.CC, adresses(copie));
            }
            message.setSubject(objet, "utf-8");
            contenu.remplir(message);
            Transport.send(message);
            System.out.println("Email envoyé avec succès : " + objet);
            return true;
        } catch (AddressException e) {
            System.out.println("Erreur : adresse invalide (" + e.getRef() + ")");
        } catch (AuthenticationFailedException e) {
            System.out.println("Erreur : authentification refusée, vérifiez mail.username et mail.password");
        } catch (MessagingException e) {
            System.out.println("Erreur d'envoi : " + e.getMessage());
        }
        return false;
    }

    private static InternetAddress[] adresses(String liste) throws AddressException {
        InternetAddress[] adresses = InternetAddress.parse(liste, true);
        for (InternetAddress adresse : adresses) {
            adresse.validate();
        }
        return adresses;
    }

    public static void main(String[] args) {
        MailConfig config = new MailConfig();
        EmailSender sender = new EmailSender(config);
        String destinataire = config.get("mail.recipient");
        String test = args.length > 0 ? args[0] : "tous";

        switch (test) {
            case "texte" -> sender.envoyerTexte(destinataire, "Test texte",
                    "Bonjour, ceci est un email texte envoyé par le service de scolarité.");
            case "cc" -> sender.envoyerTexte(args[1], args[2], "Test TO et CC",
                    "Message envoyé à deux destinataires avec une adresse en copie.");
            case "absent" -> sender.envoyerAvecPiece(destinataire, "Test fichier absent",
                    "Ce message ne doit pas partir.", "inexistant.txt");
            case "adresse" -> sender.envoyerTexte("abc", "Test adresse invalide", "Ce message ne doit pas partir.");
            default -> {
                sender.envoyerTexte(destinataire, "Test texte",
                        "Bonjour, ceci est un email texte envoyé par le service de scolarité.");
                sender.envoyerHtml(destinataire, "Test HTML",
                        "<h1>Service de scolarité</h1>"
                                + "<p>Votre inscription est <b>validée</b>.</p>"
                                + "<ul><li>Filière : GI</li><li>Année : 2026-2027</li></ul>");
                sender.envoyerAvecPiece(destinataire, "Test pièce jointe",
                        "Veuillez trouver votre reçu en pièce jointe.", "recu.txt");
            }
        }
    }
}
