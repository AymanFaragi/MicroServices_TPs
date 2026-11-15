package ma.ensakh.produits.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ma.ensakh.produits.exception.ErreurApi;
import ma.ensakh.produits.model.Produit;
import ma.ensakh.produits.service.ProduitService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/produits", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Produits", description = "CRUD des produits (jeton JWT obligatoire)")
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "401", description = "Jeton absent, expiré ou invalide",
        content = @Content(schema = @Schema(implementation = ErreurApi.class)))
public class ProduitController {

    private final ProduitService service;

    public ProduitController(ProduitService service) {
        this.service = service;
    }

    @Operation(summary = "Lister les produits (scope produits.read)")
    @ApiResponse(responseCode = "200", description = "Liste des produits")
    @GetMapping
    public List<Produit> lister() {
        return service.lister();
    }

    @Operation(summary = "Consulter un produit (scope produits.read)")
    @ApiResponse(responseCode = "200", description = "Produit trouvé")
    @ApiResponse(responseCode = "404", description = "Produit introuvable",
            content = @Content(schema = @Schema(implementation = ErreurApi.class)))
    @GetMapping("/{id}")
    public Produit consulter(@PathVariable Long id) {
        return service.trouver(id);
    }

    @Operation(summary = "Ajouter un produit (scope produits.write)")
    @ApiResponse(responseCode = "201", description = "Produit créé (en-tête Location)")
    @ApiResponse(responseCode = "400", description = "Données invalides ou JSON mal formé",
            content = @Content(schema = @Schema(implementation = ErreurApi.class)))
    @ApiResponse(responseCode = "403", description = "Scope produits.write manquant",
            content = @Content(schema = @Schema(implementation = ErreurApi.class)))
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Produit> creer(@Valid @RequestBody Produit produit) {
        Produit cree = service.creer(produit);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(cree.getId()).toUri();
        return ResponseEntity.created(location).body(cree);
    }

    @Operation(summary = "Modifier un produit (scope produits.write)")
    @ApiResponse(responseCode = "200", description = "Produit modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides ou JSON mal formé",
            content = @Content(schema = @Schema(implementation = ErreurApi.class)))
    @ApiResponse(responseCode = "404", description = "Produit introuvable",
            content = @Content(schema = @Schema(implementation = ErreurApi.class)))
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Produit modifier(@PathVariable Long id, @Valid @RequestBody Produit produit) {
        return service.modifier(id, produit);
    }

    @Operation(summary = "Supprimer un produit (scope produits.write)")
    @ApiResponse(responseCode = "204", description = "Produit supprimé")
    @ApiResponse(responseCode = "404", description = "Produit introuvable",
            content = @Content(schema = @Schema(implementation = ErreurApi.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
