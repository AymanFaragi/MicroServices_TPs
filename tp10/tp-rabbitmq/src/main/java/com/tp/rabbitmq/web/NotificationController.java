package com.tp.rabbitmq.web;

import com.tp.rabbitmq.config.RabbitConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NotificationController {

    private final RabbitTemplate rabbitTemplate;

    public NotificationController(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    // GET http://localhost:8081/notifier?msg=Bonjour
    @GetMapping("/notifier")
    public String notifier(@RequestParam String msg) {
        // Publication sur l'exchange uniquement : aucune queue, aucun service
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, "", msg);
        return "Notification publiée : " + msg;
    }
}
