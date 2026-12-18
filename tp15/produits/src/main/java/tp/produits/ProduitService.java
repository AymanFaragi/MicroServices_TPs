package tp.produits;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.metrics.annotation.Counted;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@ApplicationScoped
public class ProduitService {

    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Inject
    @ConfigProperty(name = "catalogue.nom.min", defaultValue = "3")
    int nomMin;

    @Counted(name = "tentativesCreation")
    public Produit creer(Produit produit) {
        valider(produit);
        Produit cree = new Produit(sequence.incrementAndGet(), produit.getNom().trim(), produit.getPrix());
        produits.put(cree.getId(), cree);
        return cree;
    }

    public List<Produit> lister() {
        return new ArrayList<>(produits.values());
    }

    public Optional<Produit> trouver(Long id) {
        return Optional.ofNullable(produits.get(id));
    }

    public Optional<Produit> modifier(Long id, Produit produit) {
        valider(produit);
        return Optional.ofNullable(produits.computeIfPresent(id,
                (cle, ancien) -> new Produit(cle, produit.getNom().trim(), produit.getPrix())));
    }

    public boolean supprimer(Long id) {
        return produits.remove(id) != null;
    }

    private void valider(Produit produit) {
        if (produit == null || produit.getNom() == null || produit.getNom().isBlank()) {
            refuser("Le nom est obligatoire");
        }
        if (produit.getNom().trim().length() < nomMin) {
            refuser("Le nom doit contenir au moins " + nomMin + " caracteres");
        }
        if (produit.getPrix() == null || produit.getPrix().compareTo(BigDecimal.ZERO) < 0) {
            refuser("Le prix est obligatoire et ne peut pas etre negatif");
        }
    }

    private static void refuser(String message) {
        throw new BadRequestException(Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("erreur", message))
                .build());
    }
}
