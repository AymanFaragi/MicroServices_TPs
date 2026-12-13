package com.tp.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    NewTopic mesures() {
        return TopicBuilder.name("tp.mesures").partitions(4).replicas(2).build();
    }

    // Avec acks=all, une écriture n'est acceptée que si les 2 répliques sont synchronisées
    @Bean
    NewTopic mesuresStrict() {
        return TopicBuilder.name("tp.mesures.strict").partitions(4).replicas(2)
                .config("min.insync.replicas", "2")
                .build();
    }
}
