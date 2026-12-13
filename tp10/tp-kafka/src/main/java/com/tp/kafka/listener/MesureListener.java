package com.tp.kafka.listener;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class MesureListener {

    private static final Logger log = LoggerFactory.getLogger(MesureListener.class);

    @KafkaListener(topics = "${tp.topic}", groupId = "affichage")
    public void afficher(ConsumerRecord<String, String> record) {
        log.info("[AFFICHAGE] capteur={} partition={} offset={} valeur={}",
                record.key(), record.partition(), record.offset(), record.value());
    }

    @KafkaListener(topics = "${tp.topic}", groupId = "alertes")
    public void alerter(ConsumerRecord<String, String> record) {
        double temperature = Double.parseDouble(record.value());
        if (temperature > 30) {
            log.warn("[ALERTE] capteur={} : {}°C", record.key(), record.value());
        }
    }
}
