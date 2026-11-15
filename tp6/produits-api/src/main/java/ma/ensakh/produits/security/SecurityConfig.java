package ma.ensakh.produits.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensakh.produits.exception.ErreurApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String LECTURE = "SCOPE_produits.read";
    private static final String ECRITURE = "SCOPE_produits.write";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                            AuthenticationEntryPoint nonAuthentifie,
                                            AccessDeniedHandler droitInsuffisant) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Libres : émission des jetons et documentation
                        .requestMatchers("/oauth/token", "/error").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        // Pré-requêtes CORS
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // Lecture / écriture selon le scope du jeton
                        .requestMatchers(HttpMethod.GET, "/api/v1/**").hasAuthority(LECTURE)
                        .requestMatchers(HttpMethod.POST, "/api/v1/**").hasAuthority(ECRITURE)
                        .requestMatchers(HttpMethod.PUT, "/api/v1/**").hasAuthority(ECRITURE)
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/**").hasAuthority(ECRITURE)
                        .anyRequest().authenticated())
                // Jeton Bearer JWT obligatoire (signature + expiration + émetteur vérifiés)
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(nonAuthentifie)
                        .accessDeniedHandler(droitInsuffisant))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(nonAuthentifie)
                        .accessDeniedHandler(droitInsuffisant));
        return http.build();
    }

    /** 401 : en-tête WWW-Authenticate: Bearer standard + corps JSON de l'API. */
    @Bean
    AuthenticationEntryPoint nonAuthentifie(ObjectMapper mapper) {
        BearerTokenAuthenticationEntryPoint standard = new BearerTokenAuthenticationEntryPoint();
        return (request, response, e) -> {
            standard.commence(request, response, e);
            String message = request.getHeader("Authorization") == null
                    ? "Jeton d'accès manquant"
                    : "Jeton d'accès invalide ou expiré";
            ecrire(mapper, response, HttpStatus.UNAUTHORIZED, message);
        };
    }

    /** 403 : jeton valide mais scope insuffisant. */
    @Bean
    AccessDeniedHandler droitInsuffisant(ObjectMapper mapper) {
        return (request, response, e) -> ecrire(mapper, response, HttpStatus.FORBIDDEN,
                "Droit insuffisant : le scope produits.write est requis");
    }

    /** CORS : uniquement l'origine du front-end, pour GET, POST, PUT, DELETE et OPTIONS. */
    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${cors.allowed-origin}") String origine) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(origine));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setExposedHeaders(List.of("Location"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    private static void ecrire(ObjectMapper mapper, HttpServletResponse response,
                               HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        mapper.writeValue(response.getOutputStream(), ErreurApi.of(status, message));
    }
}
