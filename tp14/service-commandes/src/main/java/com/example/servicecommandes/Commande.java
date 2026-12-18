package com.example.servicecommandes;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class Commande implements Serializable {

    private Long id;
    private String client;
    private Long produitId;
    private int quantite;
    private BigDecimal montant;
    private String statut;
    private OffsetDateTime dateCreation = OffsetDateTime.now();

    public Commande() {
    }

    public Commande(Long id, String client, Long produitId, int quantite, BigDecimal montant, String statut) {
        this.id = id;
        this.client = client;
        this.produitId = produitId;
        this.quantite = quantite;
        this.montant = montant;
        this.statut = statut;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getClient() { return client; }
    public void setClient(String client) { this.client = client; }

    public Long getProduitId() { return produitId; }
    public void setProduitId(Long produitId) { this.produitId = produitId; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public OffsetDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(OffsetDateTime dateCreation) { this.dateCreation = dateCreation; }

    @Override
    public String toString() {
        return "Commande[id=" + id + ", client=" + client + ", produitId=" + produitId
                + ", quantite=" + quantite + ", montant=" + montant + ", statut=" + statut + "]";
    }
}
