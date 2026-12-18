package ma.ensakh.messagerie;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class MailConfig {

    private final Properties proprietes = new Properties();

    public MailConfig() {
        this("config.properties");
    }

    public MailConfig(String fichier) {
        try (InputStreamReader lecteur = new InputStreamReader(new FileInputStream(fichier), StandardCharsets.UTF_8)) {
            proprietes.load(lecteur);
        } catch (IOException e) {
            throw new IllegalStateException("Fichier " + fichier + " introuvable");
        }
    }

    public String get(String cle) {
        String valeur = System.getProperty(cle, proprietes.getProperty(cle));
        if (valeur == null) {
            throw new IllegalStateException(cle + " est absente de config.properties");
        }
        if (valeur.isBlank()) {
            throw new IllegalStateException(cle + " est vide dans config.properties");
        }
        return valeur.trim();
    }

    public static void main(String[] args) {
        MailConfig config = new MailConfig();
        System.out.println("smtp.host = " + config.get("smtp.host"));
        System.out.println("imap.port = " + config.get("imap.port"));
    }
}
