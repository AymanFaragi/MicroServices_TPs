package com.example.produits;

import java.math.BigDecimal;

public class Produit {

    private Long id;
    private String nom;
    private BigDecimal prix;
    private int stock;

    public Produit() {
    }

    public Produit(Long id, String nom, BigDecimal prix, int stock) {
        this.id = id;
        this.nom = nom;
        this.prix = prix;
        this.stock = stock;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public BigDecimal getPrix() { return prix; }
    public void setPrix(BigDecimal prix) { this.prix = prix; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
}
