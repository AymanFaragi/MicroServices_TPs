package ma.ensakh.produits.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Clients autorisés à demander un jeton (propriétés oauth.clients.*).
 * Les secrets sont hachés en BCrypt dès le chargement.
 */
@ConfigurationProperties(prefix = "oauth")
public class ClientsOAuth {

    public record Client(String id, String secretHache, Set<String> scopes) {
    }

    private static final PasswordEncoder ENCODER = new BCryptPasswordEncoder();

    private final Map<String, Client> clients = new HashMap<>();

    public ClientsOAuth(Map<String, ClientProperties> clients) {
        clients.forEach((id, p) -> this.clients.put(id,
                new Client(id, ENCODER.encode(p.secret()), new LinkedHashSet<>(p.scopes()))));
    }

    public record ClientProperties(String secret, List<String> scopes) {
    }

    /** Client si l'identifiant existe et que le secret correspond, sinon vide. */
    public Optional<Client> authentifier(String id, String secret) {
        Client client = id == null ? null : clients.get(id);
        if (client == null || secret == null || !ENCODER.matches(secret, client.secretHache())) {
            return Optional.empty();
        }
        return Optional.of(client);
    }
}
