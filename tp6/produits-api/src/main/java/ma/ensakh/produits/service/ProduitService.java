package ma.ensakh.produits.service;

import ma.ensakh.produits.exception.ProduitIntrouvableException;
import ma.ensakh.produits.model.Produit;
import ma.ensakh.produits.repository.ProduitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProduitService {

    private final ProduitRepository repository;

    public ProduitService(ProduitRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Produit> lister() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Produit trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new ProduitIntrouvableException(id));
    }

    public Produit creer(Produit produit) {
        produit.setId(null);   // l'identifiant est toujours généré par la base
        return repository.save(produit);
    }

    public Produit modifier(Long id, Produit donnees) {
        Produit produit = trouver(id);
        produit.setNom(donnees.getNom());
        produit.setPrix(donnees.getPrix());
        produit.setStock(donnees.getStock());
        return produit;        // enregistré à la fin de la transaction
    }

    public void supprimer(Long id) {
        repository.delete(trouver(id));
    }
}
