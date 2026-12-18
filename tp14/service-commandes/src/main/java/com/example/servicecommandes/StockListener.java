package com.example.servicecommandes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class StockListener {

    private static final Logger log = LoggerFactory.getLogger(StockListener.class);

    @JmsListener(destination = "stock")
    public void recevoir(Commande commande) {
        log.info("[JMS] message recu sur la file stock : {}", commande);
    }
}
