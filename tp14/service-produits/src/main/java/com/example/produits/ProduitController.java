package com.example.produits;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/produits")
public class ProduitController {

    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @GetMapping
    public List<Produit> lister() {
        return new ArrayList<>(produits.values());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produit> detail(@PathVariable Long id) {
        Produit produit = produits.get(id);
        return produit == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(produit);
    }

    @PostMapping
    public ResponseEntity<Produit> creer(@RequestBody Produit produit) {
        produit.setId(sequence.incrementAndGet());
        produits.put(produit.getId(), produit);
        return ResponseEntity.status(HttpStatus.CREATED).body(produit);
    }
}
