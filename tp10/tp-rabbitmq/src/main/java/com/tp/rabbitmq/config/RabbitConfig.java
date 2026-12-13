package com.tp.rabbitmq.config;

import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "tp.notifications";

    // fanout : chaque queue liée reçoit une copie de chaque notification
    @Bean
    FanoutExchange notificationsExchange() {
        return ExchangeBuilder.fanoutExchange(EXCHANGE).durable(true).build();
    }
}
