package ma.ensakh.produits.model;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;

import static org.assertj.core.api.Assertions.assertThat;

/** Sérialisation / désérialisation JSON de Produit (Jackson seul, sans serveur). */
@JsonTest
class ProduitJsonTest {

    @Autowired
    private JacksonTester<Produit> json;

    @Test
    void serialisation() throws Exception {
        Produit produit = new Produit(1L, "Clavier", 29.9, 15, "INT-CL-042");

        JsonContent<Produit> resultat = json.write(produit);

        assertThat(resultat).extractingJsonPathNumberValue("$.id").isEqualTo(1);
        assertThat(resultat).extractingJsonPathStringValue("$.nom").isEqualTo("Clavier");
        assertThat(resultat).extractingJsonPathNumberValue("$.prix").isEqualTo(29.9);
        assertThat(resultat).extractingJsonPathNumberValue("$.stock").isEqualTo(15);
    }

    @Test
    void champCacheNonSerialise() throws Exception {
        Produit produit = new Produit(1L, "Clavier", 29.9, 15, "INT-CL-042");

        JsonContent<Produit> resultat = json.write(produit);

        assertThat(resultat).doesNotHaveJsonPath("$.codeInterne");
        assertThat(resultat.getJson()).doesNotContain("INT-CL-042");
    }

    @Test
    void deserialisation() throws Exception {
        String contenu = """
                {"nom":"Clavier","prix":29.9,"stock":15,"codeInterne":"PIRATE"}
                """;

        Produit produit = json.parseObject(contenu);

        assertThat(produit.getNom()).isEqualTo("Clavier");
        assertThat(produit.getPrix()).isEqualTo(29.9);
        assertThat(produit.getStock()).isEqualTo(15);
        assertThat(produit.getId()).isNull();
        // @JsonIgnore fonctionne aussi en entrée : le client ne peut pas fixer codeInterne
        assertThat(produit.getCodeInterne()).isNull();
    }
}
