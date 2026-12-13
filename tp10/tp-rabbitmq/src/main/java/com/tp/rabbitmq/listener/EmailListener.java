package com.tp.rabbitmq.listener;

import com.tp.rabbitmq.config.RabbitConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class EmailListener {

    private static final Logger log = LoggerFactory.getLogger(EmailListener.class);

    @Value("${tp.email.pause-ms:0}")
    private long pauseMs;

    // Le service déclare lui-même sa queue durable et sa liaison à l'exchange
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "tp.email", durable = "true"),
            exchange = @Exchange(value = RabbitConfig.EXCHANGE, type = ExchangeTypes.FANOUT)))
    public void recevoir(String message) throws InterruptedException {
        if (pauseMs == 0) {
            log.info("[EMAIL] {}", message);
            return;
        }
        log.info("[EMAIL] début : {}", message);
        Thread.sleep(pauseMs);
        log.info("[EMAIL] fin : {}", message);
    }
}
