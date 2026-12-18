package com.example.client;

import com.example.commandes.wsdl.GetCommandeRequest;
import com.example.commandes.wsdl.GetCommandeResponse;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.ws.client.core.WebServiceTemplate;

@Component
public class AppelCommande implements CommandLineRunner {

    private final WebServiceTemplate template;

    public AppelCommande(WebServiceTemplate template) {
        this.template = template;
    }

    @Override
    public void run(String... args) {
        GetCommandeRequest req = new GetCommandeRequest();
        req.setId(42L);
        GetCommandeResponse reponse = (GetCommandeResponse) template.marshalSendAndReceive(req);
        System.out.println("Commande 42");
        System.out.println("Client  : " + reponse.getClient());
        System.out.println("Montant : " + reponse.getMontant());
    }
}
