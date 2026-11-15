package ma.ensakh.location;

import jakarta.xml.ws.Endpoint;

public class ServeurMain {

    public static void main(String[] args) {
        String adresse = "http://localhost:8082/location";

        Endpoint.publish(adresse, new GestionLocationImpl());

        System.out.println("Service SOAP demarre : " + adresse);
        System.out.println("WSDL : " + adresse + "?wsdl");
    }
}
