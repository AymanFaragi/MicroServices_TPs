package tp.produits;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Retry;

@ApplicationScoped
public class StockService {

    @Inject
    StockSimulator simulateur;

    @Retry(maxRetries = 2, delay = 100,
            retryOn = StockIndisponibleException.class)
    @CircuitBreaker(requestVolumeThreshold = 4,
            failureRatio = 0.5,
            delay = 10000,
            successThreshold = 1,
            failOn = StockIndisponibleException.class)
    public int consulter() {
        return simulateur.interroger();
    }
}
