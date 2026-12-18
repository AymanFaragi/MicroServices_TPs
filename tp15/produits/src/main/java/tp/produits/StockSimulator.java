package tp.produits;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

@ApplicationScoped
public class StockSimulator {

    private static final Logger LOG = Logger.getLogger(StockSimulator.class.getName());

    private final AtomicInteger pannes = new AtomicInteger();
    private final AtomicInteger appels = new AtomicInteger();

    public void definirPannes(int n) {
        pannes.set(n);
    }

    public int interroger() {
        int numero = appels.incrementAndGet();
        int precedente = pannes.getAndDecrement();
        if (precedente > 0) {
            LOG.info("[simulateur] appel " + numero + " : panne (pannes restantes " + (precedente - 1) + ")");
            throw new StockIndisponibleException("Stock indisponible");
        }
        LOG.info("[simulateur] appel " + numero + " : quantite 10");
        return 10;
    }
}
