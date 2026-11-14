package ma.ensakh.soap.dao;

import ma.ensakh.soap.model.Employe;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Couche DAO : seule classe qui exécute du SQL sur la table employe.
 * Toutes les requêtes sont paramétrées (PreparedStatement) pour éviter
 * les injections SQL.
 */
public class EmployeDAO {

    public Employe ajouterEmploye(Employe employe) throws SQLException {

        String sql = """
                INSERT INTO employe (nom, prenom, email, departement)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, new String[] {"id"})) {

            statement.setString(1, employe.getNom());
            statement.setString(2, employe.getPrenom());
            statement.setString(3, employe.getEmail());
            statement.setString(4, employe.getDepartement());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    employe.setId(keys.getInt(1));
                }
            }
            return employe;
        }
    }

    public Employe getEmploye(int id) throws SQLException {

        String sql = """
                SELECT id, nom, prenom, email, departement
                FROM employe
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new Employe(
                            result.getInt("id"),
                            result.getString("nom"),
                            result.getString("prenom"),
                            result.getString("email"),
                            result.getString("departement")
                    );
                }
                return null;
            }
        }
    }

    /**
     * @return true si une ligne a été modifiée, false si l'employé n'existe pas.
     */
    public boolean modifierEmploye(Employe employe) throws SQLException {

        String sql = """
                UPDATE employe
                SET nom = ?, prenom = ?, email = ?, departement = ?
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, employe.getNom());
            statement.setString(2, employe.getPrenom());
            statement.setString(3, employe.getEmail());
            statement.setString(4, employe.getDepartement());
            statement.setInt(5, employe.getId());

            return statement.executeUpdate() == 1;
        }
    }

    /**
     * @return true si l'employé a été supprimé, false s'il n'existe pas.
     */
    public boolean supprimerEmploye(int id) throws SQLException {

        String sql = "DELETE FROM employe WHERE id = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }
}
