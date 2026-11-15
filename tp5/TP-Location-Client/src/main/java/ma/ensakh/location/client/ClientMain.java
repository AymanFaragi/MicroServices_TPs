package ma.ensakh.location.client;

import ma.ensakh.location.client.generated.GestionLocation;
import ma.ensakh.location.client.generated.GestionLocationService;
import ma.ensakh.location.client.generated.Voiture;
import ma.ensakh.location.client.generated.VoitureIndisponibleException_Exception;
import ma.ensakh.location.client.generated.VoitureIntrouvableException_Exception;

public class ClientMain {

    public static void main(String[] args) {
        GestionLocation port = new GestionLocationService().getGestionLocationPort();

        System.out.println("=== Flotte de voitures ===");
        afficher(port);

        try {
            port.louerVoiture("12345-A-6");
            System.out.println("\nLocation de 12345-A-6 : OK");

            port.louerVoiture("12345-A-6");
        } catch (VoitureIndisponibleException_Exception | VoitureIntrouvableException_Exception e) {
            System.out.println("Seconde location de 12345-A-6 refusee : " + e.getMessage());
        }

        System.out.println("\n=== Flotte apres location ===");
        afficher(port);
    }

    private static void afficher(GestionLocation port) {
        for (Voiture v : port.listerVoitures(false)) {
            System.out.printf("  %-10s %-8s %-6s %s%n", v.getImmatriculation(),
                    v.getMarque(), v.getModele(), v.isDisponible() ? "disponible" : "louee");
        }
    }
}
