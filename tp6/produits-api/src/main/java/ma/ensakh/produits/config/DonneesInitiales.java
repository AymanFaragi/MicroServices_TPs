package ma.ensakh.produits.config;

import ma.ensakh.produits.model.Produit;
import ma.ensakh.produits.repository.ProduitRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/** Ajoute 3 produits au démarrage (la base H2 est vide à chaque lancement). */
@Configuration
public class DonneesInitiales {

    @Bean
    CommandLineRunner chargerProduits(ProduitRepository repository) {
        return args -> repository.saveAll(List.of(
                new Produit(null, "Ordinateur portable", 7500.0, 10, "INT-PC-001"),
                new Produit(null, "Souris", 120.5, 50, "INT-SO-002"),
                new Produit(null, "Ecran 24 pouces", 1800.0, 20, "INT-EC-003")));
    }
}
