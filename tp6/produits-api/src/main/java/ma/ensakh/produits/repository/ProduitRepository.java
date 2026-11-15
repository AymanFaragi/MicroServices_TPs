package ma.ensakh.produits.repository;

import ma.ensakh.produits.model.Produit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProduitRepository extends JpaRepository<Produit, Long> {
}
