package ma.ensakh.rdv.server;

import jakarta.xml.ws.Endpoint;
import ma.ensakh.rdv.service.RendezVousServiceImpl;


public class ServerMain {

    public static final String DEFAULT_ADDRESS = "http://localhost:8081/rendezvous";

    public static void main(String[] args) throws InterruptedException {
        String address = args.length > 0 ? args[0] : DEFAULT_ADDRESS;

        Endpoint.publish(address, new RendezVousServiceImpl());

        System.out.println("Service SOAP demarre : " + address);
        System.out.println("WSDL : " + address + "?wsdl");
        System.out.println("Arret : Ctrl+C");

        // Garde le processus serveur actif pendant les tests.
        Thread.currentThread().join();
    }
}
