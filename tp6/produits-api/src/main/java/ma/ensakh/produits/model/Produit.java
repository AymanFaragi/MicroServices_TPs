package ma.ensakh.produits.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

@Entity
@Schema(description = "Un produit du catalogue")
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identifiant généré par le serveur", example = "1",
            accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "le nom est obligatoire")
    @Column(nullable = false)
    @Schema(example = "Clavier")
    private String nom;

    @NotNull(message = "le prix est obligatoire")
    @Positive(message = "le prix doit être strictement positif")
    @Column(nullable = false)
    @Schema(example = "29.9")
    private Double prix;

    @NotNull(message = "le stock est obligatoire")
    @PositiveOrZero(message = "le stock doit être supérieur ou égal à 0")
    @Column(nullable = false)
    @Schema(example = "15")
    private Integer stock;

    /** Donnée interne : stockée en base mais jamais exposée dans le JSON. */
    @JsonIgnore
    private String codeInterne;

    public Produit() {
    }

    public Produit(Long id, String nom, Double prix, Integer stock, String codeInterne) {
        this.id = id;
        this.nom = nom;
        this.prix = prix;
        this.stock = stock;
        this.codeInterne = codeInterne;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public Double getPrix() { return prix; }
    public void setPrix(Double prix) { this.prix = prix; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public String getCodeInterne() { return codeInterne; }
    public void setCodeInterne(String codeInterne) { this.codeInterne = codeInterne; }
}
