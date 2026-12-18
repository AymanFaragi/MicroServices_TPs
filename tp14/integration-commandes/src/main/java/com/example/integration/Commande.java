package com.example.integration;

import java.math.BigDecimal;

public class Commande {

    private String client;
    private Long produitId;
    private int quantite;
    private BigDecimal montant;

    public Commande() {
    }

    public Commande(String client, Long produitId, int quantite) {
        this.client = client;
        this.produitId = produitId;
        this.quantite = quantite;
    }

    public String getClient() { return client; }
    public void setClient(String client) { this.client = client; }

    public Long getProduitId() { return produitId; }
    public void setProduitId(Long produitId) { this.produitId = produitId; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    @Override
    public String toString() {
        return "Commande[client=" + client + ", produitId=" + produitId + ", quantite=" + quantite
                + (montant == null ? "" : ", montant=" + montant) + "]";
    }
}
