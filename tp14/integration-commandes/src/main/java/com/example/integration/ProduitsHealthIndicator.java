package com.example.integration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ProduitsHealthIndicator implements HealthIndicator {

    private final RestClient client = RestClient.create();
    private final String url;

    public ProduitsHealthIndicator(@Value("${produits.url}") String url) {
        this.url = url;
    }

    @Override
    public Health health() {
        try {
            client.get().uri(url).retrieve().toBodilessEntity();
            return Health.up().withDetail("serviceProduits", url).build();
        } catch (RestClientException e) {
            return Health.down().withDetail("serviceProduits", url).withDetail("erreur", e.getMessage()).build();
        }
    }
}
