package com.example.servicecommandes;

import org.springframework.integration.annotation.MessagingGateway;

@MessagingGateway(defaultRequestChannel = "commandeInput")
public interface CommandeGateway {

    Confirmation traiter(Commande commande);
}
