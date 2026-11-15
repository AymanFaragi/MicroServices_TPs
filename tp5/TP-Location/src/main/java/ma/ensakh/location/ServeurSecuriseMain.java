package ma.ensakh.location;

import jakarta.xml.ws.Endpoint;

public class ServeurSecuriseMain {

    public static void main(String[] args) {
        String adresse = "http://localhost:8082/location";

        Endpoint.publish(adresse, new GestionLocationSecuriseImpl());

        System.out.println("Service SOAP SECURISE demarre : " + adresse);
    }
}
