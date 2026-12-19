package com.example.integration;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final CommandeGateway gateway;

    public CommandeController(CommandeGateway gateway) {
        this.gateway = gateway;
    }

    @PostMapping
    public Confirmation traiter(@RequestBody Commande commande) {
        return gateway.traiter(commande);
    }

    @ExceptionHandler(CommandeRejeteeException.class)
    public ResponseEntity<Confirmation> rejetee(CommandeRejeteeException e) {
        return ResponseEntity.badRequest().body(new Confirmation(e.getMessage()));
    }

    @ExceptionHandler(HttpClientErrorException.NotFound.class)
    public ResponseEntity<Confirmation> produitInexistant() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new Confirmation("Produit inexistant"));
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<Confirmation> produitsIndisponible() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new Confirmation("Service produits indisponible"));
    }
}
