package ma.ensakh.soap.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * Bonus - Authentification HTTP Basic.
 *
 * Le filtre s'exécute AVANT le servlet SOAP : une requête sans identifiants
 * valides est rejetée en 401 sans que le corps SOAP soit lu et donc sans
 * aucune opération sur la base de données.
 *
 * Identifiants : variables d'environnement SOAP_USER / SOAP_PASSWORD, sinon
 * paramètres de contexte auth.user / auth.password de web.xml.
 */
@WebFilter("/soap")
public class BasicAuthFilter extends HttpFilter {

    private static final String REALM = "TP-SOAP";

    private byte[] utilisateurAttendu;
    private byte[] motDePasseAttendu;
    private boolean actif;

    @Override
    public void init(FilterConfig config) {
        actif = !"false".equalsIgnoreCase(
                parametre(config, "AUTH_ENABLED", "auth.enabled"));
        utilisateurAttendu = octets(parametre(config, "SOAP_USER", "auth.user"));
        motDePasseAttendu = octets(
                parametre(config, "SOAP_PASSWORD", "auth.password"));
    }

    @Override
    protected void doFilter(HttpServletRequest request,
                            HttpServletResponse response,
                            FilterChain chain)
            throws IOException, ServletException {

        if (!actif || identifiantsValides(request.getHeader("Authorization"))) {
            chain.doFilter(request, response);
            return;
        }

        refuser(response);
    }

    private boolean identifiantsValides(String authorization) {

        // 1) Présence de l'en-tête et du schéma "Basic".
        if (authorization == null
                || !authorization.regionMatches(true, 0, "Basic ", 0, 6)) {
            return false;
        }

        // 2) Décodage Base64 de "utilisateur:motDePasse".
        String decode;
        try {
            decode = new String(
                    Base64.getDecoder().decode(authorization.substring(6).trim()),
                    StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return false;
        }

        int separateur = decode.indexOf(':');
        if (separateur < 0) {
            return false;
        }

        // 3) Comparaison en temps constant (évite les attaques temporelles).
        boolean utilisateurOk = MessageDigest.isEqual(utilisateurAttendu,
                octets(decode.substring(0, separateur)));
        boolean motDePasseOk = MessageDigest.isEqual(motDePasseAttendu,
                octets(decode.substring(separateur + 1)));

        return utilisateurAttendu.length > 0 && utilisateurOk && motDePasseOk;
    }

    /** 4) / 5) Accès refusé : HTTP 401 + SOAP Fault Sender. */
    private void refuser(HttpServletResponse response) throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setHeader("WWW-Authenticate",
                "Basic realm=\"" + REALM + "\", charset=\"UTF-8\"");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/soap+xml; charset=UTF-8");

        response.getWriter().write("""
                <?xml version="1.0" encoding="UTF-8"?>
                <env:Envelope xmlns:env="http://www.w3.org/2003/05/soap-envelope"
                              xmlns:et="http://ensakh.ma/soap">
                  <env:Body>
                    <env:Fault>
                      <env:Code>
                        <env:Value>env:Sender</env:Value>
                        <env:Subcode>
                          <env:Value>et:AuthentificationRequise</env:Value>
                        </env:Subcode>
                      </env:Code>
                      <env:Reason>
                        <env:Text xml:lang="fr">Authentification requise ou identifiants incorrects.</env:Text>
                      </env:Reason>
                    </env:Fault>
                  </env:Body>
                </env:Envelope>
                """);
    }

    private String parametre(FilterConfig config, String variable,
                             String contexte) {
        String valeur = System.getenv(variable);
        if (valeur == null || valeur.isBlank()) {
            valeur = config.getServletContext().getInitParameter(contexte);
        }
        return valeur == null ? "" : valeur;
    }

    private byte[] octets(String valeur) {
        return valeur.getBytes(StandardCharsets.UTF_8);
    }
}
