package com.tp.rabbitmq.listener;

import com.tp.rabbitmq.config.RabbitConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

// Troisième service : seule classe ajoutée, rien d'autre n'a été modifié
@Component
public class JournalListener {

    private static final Logger log = LoggerFactory.getLogger(JournalListener.class);

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "tp.journal", durable = "true"),
            exchange = @Exchange(value = RabbitConfig.EXCHANGE, type = ExchangeTypes.FANOUT)))
    public void recevoir(String message) {
        log.info("[JOURNAL] {}", message);
    }
}
