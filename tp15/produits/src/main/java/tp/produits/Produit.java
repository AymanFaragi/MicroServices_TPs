package tp.produits;

import java.math.BigDecimal;

public class Produit {

    private Long id;
    private String nom;
    private BigDecimal prix;

    public Produit() {
    }

    public Produit(Long id, String nom, BigDecimal prix) {
        this.id = id;
        this.nom = nom;
        this.prix = prix;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public BigDecimal getPrix() { return prix; }
    public void setPrix(BigDecimal prix) { this.prix = prix; }
}
