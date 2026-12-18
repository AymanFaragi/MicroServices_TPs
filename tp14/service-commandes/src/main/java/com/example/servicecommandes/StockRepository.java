package com.example.servicecommandes;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class StockRepository {

    private final JdbcTemplate jdbc;

    public StockRepository(@Qualifier("stockJdbc") JdbcTemplate stockJdbc) {
        this.jdbc = stockJdbc;
        jdbc.execute("CREATE TABLE IF NOT EXISTS stock (produit_id BIGINT PRIMARY KEY, quantite INT)");
        jdbc.update("MERGE INTO stock KEY (produit_id) VALUES (1, 100)");
    }

    public void decrementer(Commande c) {
        jdbc.update("UPDATE stock SET quantite = quantite - ? WHERE produit_id = ?", c.getQuantite(), c.getProduitId());
    }

    public int quantite(Long produitId) {
        return jdbc.queryForObject("SELECT quantite FROM stock WHERE produit_id = ?", Integer.class, produitId);
    }
}
