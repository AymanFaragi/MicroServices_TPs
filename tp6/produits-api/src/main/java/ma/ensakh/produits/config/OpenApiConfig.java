package ma.ensakh.produits.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "API Produits",
        version = "v1",
        description = "API REST de gestion des produits (id, nom, prix, stock), "
                + "sécurisée par OAuth 2.0. Obtenir un jeton avec POST /oauth/token, "
                + "puis cliquer sur Authorize."))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Coller l'access_token (sans le mot Bearer).")
public class OpenApiConfig {
}
