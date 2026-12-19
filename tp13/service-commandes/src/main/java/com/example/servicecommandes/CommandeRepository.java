package com.example.servicecommandes;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CommandeRepository {

    private final JdbcTemplate jdbc;

    public CommandeRepository(JdbcTemplate commandesJdbc) {
        this.jdbc = commandesJdbc;
        jdbc.execute("CREATE TABLE IF NOT EXISTS commande (id IDENTITY PRIMARY KEY, client VARCHAR(100), "
                + "produit_id BIGINT, quantite INT)");
    }

    public void save(Commande c) {
        jdbc.update("INSERT INTO commande (client, produit_id, quantite) VALUES (?, ?, ?)",
                c.getClient(), c.getProduitId(), c.getQuantite());
    }

    public int compter() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM commande", Integer.class);
    }
}
