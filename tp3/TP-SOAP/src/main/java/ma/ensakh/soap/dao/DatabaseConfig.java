package ma.ensakh.soap.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Configuration de la connexion PostgreSQL.
 *
 * Les valeurs peuvent être surchargées par des variables d'environnement
 * (DB_URL, DB_USER, DB_PASSWORD, DB_DRIVER) afin de ne pas laisser le mot
 * de passe dans le code en dehors de ce contexte pédagogique.
 */
public final class DatabaseConfig {

    private static final String URL = env("DB_URL",
            "jdbc:postgresql://localhost:5432/entreprise_soap");

    private static final String USER = env("DB_USER", "soap_app");

    // Exemple pédagogique uniquement : en production, utiliser une variable
    // d'environnement ou un gestionnaire de secrets.
    private static final String PASSWORD = env("DB_PASSWORD",
            "MotDePasseAChanger");

    static {
        // Chargement explicite du pilote : sous Tomcat, le chargement
        // automatique (ServiceLoader) ne voit pas toujours WEB-INF/lib.
        try {
            Class.forName(env("DB_DRIVER", "org.postgresql.Driver"));
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DatabaseConfig() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String env(String nom, String defaut) {
        String valeur = System.getenv(nom);
        return valeur == null || valeur.isBlank() ? defaut : valeur;
    }
}
