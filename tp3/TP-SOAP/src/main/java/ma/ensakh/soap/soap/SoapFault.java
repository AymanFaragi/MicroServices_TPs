package ma.ensakh.soap.soap;

/**
 * Erreur métier ou technique destinée à être renvoyée au client sous forme
 * de SOAP 1.2 Fault.
 *
 * - code     : code SOAP 1.2 standard (Sender, Receiver, VersionMismatch...)
 * - sousCode : code applicatif plus précis (EmployeIntrouvable...), optionnel
 * - statut   : statut HTTP associé (binding HTTP de SOAP 1.2)
 */
public class SoapFault extends Exception {

    public static final String SENDER = "Sender";
    public static final String RECEIVER = "Receiver";
    public static final String VERSION_MISMATCH = "VersionMismatch";

    private final int statut;
    private final String code;
    private final String sousCode;

    public SoapFault(int statut, String code, String sousCode, String message) {
        super(message);
        this.statut = statut;
        this.code = code;
        this.sousCode = sousCode;
    }

    /** Erreur imputable au client : HTTP 400 + env:Sender. */
    public static SoapFault sender(String sousCode, String message) {
        return new SoapFault(400, SENDER, sousCode, message);
    }

    /** Erreur interne au serveur : HTTP 500 + env:Receiver. */
    public static SoapFault receiver(String message) {
        return new SoapFault(500, RECEIVER, "ErreurInterne", message);
    }

    public int getStatut() {
        return statut;
    }

    public String getCode() {
        return code;
    }

    public String getSousCode() {
        return sousCode;
    }
}
