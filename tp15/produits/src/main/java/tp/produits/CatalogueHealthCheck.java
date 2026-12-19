package tp.produits;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

@Readiness
@ApplicationScoped
public class CatalogueHealthCheck implements HealthCheck {

    @Inject
    @ConfigProperty(name = "catalogue.pret")
    boolean pret;

    @Override
    public HealthCheckResponse call() {
        return HealthCheckResponse.named("catalogue").status(pret).build();
    }
}
