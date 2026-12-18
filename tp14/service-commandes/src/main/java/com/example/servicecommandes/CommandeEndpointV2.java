package com.example.servicecommandes;

import com.example.commandes.v2.GetCommandeRequest;
import com.example.commandes.v2.GetCommandeResponse;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import javax.xml.datatype.DatatypeFactory;
import java.util.GregorianCalendar;

@Endpoint
public class CommandeEndpointV2 {

    private static final String NS = "http://example.com/commandes/v2";

    private final CommandeService service;

    public CommandeEndpointV2(CommandeService service) {
        this.service = service;
    }

    @PayloadRoot(namespace = NS, localPart = "getCommandeRequest")
    @ResponsePayload
    public GetCommandeResponse getCommande(@RequestPayload GetCommandeRequest requete) throws Exception {
        Commande commande = service.trouver(requete.getId());
        GetCommandeResponse reponse = new GetCommandeResponse();
        reponse.setClient(commande.getClient());
        reponse.setMontant(commande.getMontant());
        reponse.setStatut(commande.getStatut());
        reponse.setDateCreation(DatatypeFactory.newInstance()
                .newXMLGregorianCalendar(GregorianCalendar.from(commande.getDateCreation().toZonedDateTime())));
        return reponse;
    }
}
