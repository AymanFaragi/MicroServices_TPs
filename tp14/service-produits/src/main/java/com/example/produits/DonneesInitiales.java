package com.example.produits;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DonneesInitiales {

    @Bean
    CommandLineRunner initialiserProduits(ProduitController controller) {
        return args -> {
            controller.ajouter(new ProduitV2(null, "Clavier", new BigDecimal("29.90"), 50, "Peripheriques"));
            controller.ajouter(new ProduitV2(null, "Souris", new BigDecimal("15.50"), 80, "Peripheriques"));
            controller.ajouter(new ProduitV2(null, "Ecran 27 pouces", new BigDecimal("1899.00"), 10, "Affichage"));
            controller.ajouter(new ProduitV2(null, "Casque audio", new BigDecimal("349.00"), 25, "Audio"));
            controller.ajouter(new ProduitV2(null, "Ordinateur portable", new BigDecimal("8999.00"), 5, "Ordinateurs"));
        };
    }
}
