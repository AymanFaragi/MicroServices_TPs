package ma.ensakh.soap.service;

import ma.ensakh.soap.dao.EmployeDAO;
import ma.ensakh.soap.model.Employe;
import ma.ensakh.soap.soap.SoapFault;

import java.sql.SQLException;
import java.util.regex.Pattern;

/**
 * Règles métier : validation des paramètres AVANT tout accès à la base,
 * puis délégation au DAO. Les SQLException « inattendues » remontent au
 * servlet, qui les transforme en Fault Receiver sans exposer leur contenu.
 */
public class EmployeService {

    // Code SQLSTATE standard de violation d'une contrainte UNIQUE.
    private static final String UNIQUE_VIOLATION = "23505";

    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final EmployeDAO dao = new EmployeDAO();

    public Employe ajouterEmploye(String nom, String prenom,
                                  String email, String departement)
            throws SoapFault, SQLException {

        Employe employe = new Employe(0,
                obligatoire("nom", nom, 100),
                obligatoire("prenom", prenom, 100),
                validerEmail(obligatoire("email", email, 150)),
                obligatoire("departement", departement, 100));

        try {
            return dao.ajouterEmploye(employe);
        } catch (SQLException e) {
            throw emailDuplique(e);
        }
    }

    public Employe getEmploye(String id) throws SoapFault, SQLException {
        return trouver(validerId(id));
    }

    /**
     * Modification partielle : seuls les champs transmis sont modifiés,
     * mais au moins un champ doit être fourni.
     */
    public Employe modifierEmploye(String id, String nom, String prenom,
                                   String email, String departement)
            throws SoapFault, SQLException {

        int identifiant = validerId(id);

        if (nom == null && prenom == null
                && email == null && departement == null) {
            throw SoapFault.sender("DonneesInvalides",
                    "Au moins un champ à modifier doit être fourni.");
        }

        // Validation complète avant la moindre requête SQL.
        String nouveauNom = nom == null ? null : obligatoire("nom", nom, 100);
        String nouveauPrenom = prenom == null ? null
                : obligatoire("prenom", prenom, 100);
        String nouvelEmail = email == null ? null
                : validerEmail(obligatoire("email", email, 150));
        String nouveauDepartement = departement == null ? null
                : obligatoire("departement", departement, 100);

        Employe employe = trouver(identifiant);

        if (nouveauNom != null) {
            employe.setNom(nouveauNom);
        }
        if (nouveauPrenom != null) {
            employe.setPrenom(nouveauPrenom);
        }
        if (nouvelEmail != null) {
            employe.setEmail(nouvelEmail);
        }
        if (nouveauDepartement != null) {
            employe.setDepartement(nouveauDepartement);
        }

        try {
            if (!dao.modifierEmploye(employe)) {
                throw introuvable(identifiant);
            }
        } catch (SQLException e) {
            throw emailDuplique(e);
        }
        return employe;
    }

    public int supprimerEmploye(String id) throws SoapFault, SQLException {
        int identifiant = validerId(id);

        if (!dao.supprimerEmploye(identifiant)) {
            throw introuvable(identifiant);
        }
        return identifiant;
    }

    private Employe trouver(int id) throws SoapFault, SQLException {
        Employe employe = dao.getEmploye(id);

        if (employe == null) {
            throw introuvable(id);
        }
        return employe;
    }

    private int validerId(String valeur) throws SoapFault {
        if (valeur == null || valeur.isBlank()) {
            throw SoapFault.sender("IdentifiantInvalide",
                    "L'identifiant de l'employé est obligatoire.");
        }
        try {
            int id = Integer.parseInt(valeur.trim());
            if (id <= 0) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException e) {
            throw SoapFault.sender("IdentifiantInvalide",
                    "L'identifiant doit être un entier positif.");
        }
    }

    private String obligatoire(String champ, String valeur, int longueurMax)
            throws SoapFault {
        if (valeur == null || valeur.isBlank()) {
            throw SoapFault.sender("DonneesInvalides",
                    "Le champ '" + champ + "' est obligatoire.");
        }
        String nettoyee = valeur.trim();
        if (nettoyee.length() > longueurMax) {
            throw SoapFault.sender("DonneesInvalides",
                    "Le champ '" + champ + "' ne doit pas dépasser "
                            + longueurMax + " caractères.");
        }
        return nettoyee;
    }

    private String validerEmail(String email) throws SoapFault {
        if (!EMAIL.matcher(email).matches()) {
            throw SoapFault.sender("DonneesInvalides",
                    "L'adresse électronique est invalide.");
        }
        return email;
    }

    private SoapFault introuvable(int id) {
        return SoapFault.sender("EmployeIntrouvable",
                "Aucun employé ne correspond à l'identifiant " + id + ".");
    }

    private SoapFault emailDuplique(SQLException e) throws SQLException {
        if (UNIQUE_VIOLATION.equals(e.getSQLState())) {
            return SoapFault.sender("EmailDejaUtilise",
                    "Cette adresse électronique est déjà utilisée.");
        }
        throw e;
    }
}
