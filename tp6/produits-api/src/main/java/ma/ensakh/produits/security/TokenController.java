package ma.ensakh.produits.security;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;


@RestController
@Tag(name = "OAuth 2.0", description = "Obtention d'un jeton d'accès")
public class TokenController {

    private final ClientsOAuth clients;
    private final JwtEncoder encoder;
    private final String issuer;
    private final long ttl;

    public TokenController(ClientsOAuth clients, JwtEncoder encoder,
                           @Value("${security.jwt.issuer}") String issuer,
                           @Value("${security.jwt.ttl-seconds}") long ttl) {
        this.clients = clients;
        this.encoder = encoder;
        this.issuer = issuer;
        this.ttl = ttl;
    }

    @Operation(summary = "Obtenir un jeton (grant_type=client_credentials)")
    @ApiResponse(responseCode = "200", description = "Jeton émis")
    @ApiResponse(responseCode = "400", description = "grant_type absent ou non supporté, scope invalide")
    @ApiResponse(responseCode = "401", description = "Client inconnu ou secret incorrect")
    @PostMapping(value = "/oauth/token",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> token(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestParam(value = "grant_type", required = false) String grantType,
            @RequestParam(value = "scope", required = false) String scope,
            @RequestParam(value = "client_id", required = false) String clientId,
            @RequestParam(value = "client_secret", required = false) String clientSecret) {

        // 1) Authentification du client : Basic en priorité, sinon paramètres du corps
        String[] basic = decoderBasic(authorization);
        Optional<ClientsOAuth.Client> client = basic != null
                ? clients.authentifier(basic[0], basic[1])
                : clients.authentifier(clientId, clientSecret);
        if (client.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .header(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"produits-api\"")
                    .body(erreur("invalid_client", "Client inconnu ou secret incorrect"));
        }

        // 2) Seul le flux client_credentials est supporté
        if (grantType == null || grantType.isBlank()) {
            return ResponseEntity.badRequest().body(erreur("invalid_request", "grant_type est obligatoire"));
        }
        if (!"client_credentials".equals(grantType)) {
            return ResponseEntity.badRequest().body(erreur("unsupported_grant_type",
                    "Type non supporte : " + grantType + " (attendu : client_credentials)"));
        }

        // 3) Scopes : ceux demandés (doivent être autorisés) ou, à défaut, tous ceux du client
        Set<String> autorises = client.get().scopes();
        Set<String> accordes = scope == null || scope.isBlank()
                ? autorises
                : new LinkedHashSet<>(Arrays.asList(scope.trim().split("\\s+")));
        if (!autorises.containsAll(accordes)) {
            return ResponseEntity.badRequest().body(erreur("invalid_scope",
                    "Scope non autorise pour ce client : " + scope));
        }

        // 4) Jeton JWT signé RS256
        Instant maintenant = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(client.get().id())
                .issuedAt(maintenant)
                .expiresAt(maintenant.plusSeconds(ttl))
                .claim("scope", String.join(" ", accordes))
                .build();
        String jeton = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(SignatureAlgorithm.RS256).build(), claims)).getTokenValue();

        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("access_token", jeton);
        reponse.put("token_type", "Bearer");
        reponse.put("expires_in", ttl);
        reponse.put("scope", String.join(" ", accordes));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(reponse);
    }

    private static String[] decoderBasic(String authorization) {
        if (authorization == null || !authorization.regionMatches(true, 0, "Basic ", 0, 6)) {
            return null;
        }
        try {
            String decode = new String(Base64.getDecoder().decode(authorization.substring(6).trim()),
                    StandardCharsets.UTF_8);
            int i = decode.indexOf(':');
            return i < 0 ? new String[] {decode, ""} : new String[] {decode.substring(0, i), decode.substring(i + 1)};
        } catch (IllegalArgumentException e) {
            return new String[] {"", ""};
        }
    }

    /** Format d'erreur standard OAuth 2.0 (RFC 6749 §5.2). */
    private static Map<String, Object> erreur(String code, String description) {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("error", code);
        corps.put("error_description", description);
        return corps;
    }
}
