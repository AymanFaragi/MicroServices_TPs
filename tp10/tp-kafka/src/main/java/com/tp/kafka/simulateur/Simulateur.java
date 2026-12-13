package com.tp.kafka.simulateur;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class Simulateur {

    private static final Logger log = LoggerFactory.getLogger(Simulateur.class);
    private static final String[] CAPTEURS = {"CAPT-1", "CAPT-2", "CAPT-3"};

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${tp.topic}")
    private String topic;

    public Simulateur(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedRate = 1000)
    public void envoyer() {
        ThreadLocalRandom hasard = ThreadLocalRandom.current();
        String capteur = CAPTEURS[hasard.nextInt(CAPTEURS.length)];
        String valeur = String.format(Locale.ROOT, "%.1f", hasard.nextDouble(18, 36));

        // clé = capteur : toutes les mesures d'un capteur vont dans la même partition
        kafkaTemplate.send(topic, capteur, valeur).whenComplete((resultat, erreur) -> {
            if (erreur == null) {
                log.info("envoyé {} {}°C -> partition={} offset={}", capteur, valeur,
                        resultat.getRecordMetadata().partition(), resultat.getRecordMetadata().offset());
            } else {
                Throwable cause = erreur.getCause() != null ? erreur.getCause() : erreur;
                log.error("ÉCHEC {} {}°C : {}", capteur, valeur, cause.getMessage());
            }
        });
    }
}
