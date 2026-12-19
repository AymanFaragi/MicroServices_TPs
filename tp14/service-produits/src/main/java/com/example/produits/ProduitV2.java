package com.example.produits;

import java.math.BigDecimal;

public record ProduitV2(Long id, String nom, BigDecimal prix, int stock, String categorie) {

    public Produit versV1() {
        return new Produit(id, nom, prix, stock);
    }
}
