package ma.ensakh.rdv.client;

import jakarta.xml.ws.BindingProvider;
import ma.ensakh.rdv.generated.BookingResult;
import ma.ensakh.rdv.generated.Doctor;
import ma.ensakh.rdv.generated.RendezVousPortType;
import ma.ensakh.rdv.generated.RendezVousService;
import ma.ensakh.rdv.generated.ServiceFault;
import ma.ensakh.rdv.generated.Slot;

import java.util.List;


public class ClientMain {

    public static void main(String[] args) {
        String address = args.length > 0 ? args[0] : "http://localhost:8081/rendezvous";

        // 1) Initialisation du client à partir des classes générées
        RendezVousService service = new RendezVousService();
        RendezVousPortType port = service.getRendezVousPort();

        // 2) Adresse du service distant (remplace le soap:address du WSDL si besoin)
        ((BindingProvider) port).getRequestContext()
                .put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, address);
        System.out.println("Service appele : " + address);

        // 3-4) getDoctor : médecin existant puis identifiant inexistant
        title("getDoctor(1) - medecin existant");
        try {
            print(port.getDoctor(1));
        } catch (ServiceFault e) {
            printFault(e);
        }

        title("getDoctor(99) - identifiant inexistant");
        try {
            print(port.getDoctor(99));
        } catch (ServiceFault e) {
            printFault(e);
        }

        // 5) Recherche de créneaux et disponibilités
        try {
            title("searchAppointments(specialty=Cardiologie, city=Khouribga)");
            print(port.searchAppointments("Cardiologie", "Khouribga", null));

            title("searchAppointments(specialty=Neurologie) - aucun resultat");
            print(port.searchAppointments("Neurologie", null, null));

            title("getAvailability(1) - avant reservation");
            List<Slot> before = port.getAvailability(1, null);
            print(before);

            // 6) Réservation du premier créneau libre, puis nouvelle tentative
            int slotId = before.get(0).getSlotId();

            title("bookAppointment(" + slotId + ", Adil Qaba)");
            print(port.bookAppointment(slotId, "Adil Qaba", "0600000000"));

            title("bookAppointment(" + slotId + ", Ayman Faragi) - creneau deja reserve");
            print(port.bookAppointment(slotId, "Ayman Faragi", null));

            title("getAvailability(1) - apres reservation");
            print(port.getAvailability(1, null));

            title("bookAppointment(999, Adil Qaba) - creneau inexistant");
            print(port.bookAppointment(999, "Adil Qaba", null));
        } catch (ServiceFault e) {
            printFault(e);
        }
    }

    private static void title(String text) {
        System.out.println();
        System.out.println("=== " + text + " ===");
    }

    private static void print(Doctor d) {
        System.out.printf("Medecin %d : Dr %s %s, %s, %s, tel. %s%n",
                d.getDoctorId(), d.getFirstName(), d.getLastName(),
                d.getSpecialty(), d.getCity(), d.getPhone());
    }

    private static void print(List<Slot> slots) {
        if (slots.isEmpty()) {
            System.out.println("Reponse valide : aucun creneau.");
            return;
        }
        System.out.println(slots.size() + " creneau(x) :");
        for (Slot s : slots) {
            System.out.printf("  [%d] %s %s-%s  %s (%s, %s)%n",
                    s.getSlotId(), s.getDate(), s.getStartTime(), s.getEndTime(),
                    s.getDoctorName(), s.getSpecialty(), s.getCity());
        }
    }

    private static void print(BookingResult r) {
        System.out.println("Statut  : " + r.getStatus());
        System.out.println("Message : " + r.getMessage());
        if (r.getAppointmentId() != null) {
            System.out.println("Numero  : " + r.getAppointmentId());
        }
    }

    private static void printFault(ServiceFault e) {
        System.out.println("SOAP Fault recu : " + e.getFaultInfo().getCode()
                + " - " + e.getFaultInfo().getMessage());
    }
}
