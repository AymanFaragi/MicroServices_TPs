package ma.ensakh.rdv.service;

import jakarta.jws.WebService;
import ma.ensakh.rdv.generated.BookingResult;
import ma.ensakh.rdv.generated.BookingStatus;
import ma.ensakh.rdv.generated.Doctor;
import ma.ensakh.rdv.generated.FaultDetail;
import ma.ensakh.rdv.generated.RendezVousPortType;
import ma.ensakh.rdv.generated.ServiceFault;
import ma.ensakh.rdv.generated.Slot;

import java.util.List;
import java.util.regex.Pattern;


@WebService(
        serviceName = "RendezVousService",
        portName = "RendezVousPort",
        endpointInterface = "ma.ensakh.rdv.generated.RendezVousPortType",
        targetNamespace = "http://ensakh.ma/rendezvous",
        wsdlLocation = "classpath:wsdl/rendezvous.wsdl"
)
public class RendezVousServiceImpl implements RendezVousPortType {

    private static final Pattern DATE = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");

    private final RendezVousRepository repository = new RendezVousRepository();

    @Override
    public Doctor getDoctor(int doctorId) throws ServiceFault {
        return requireDoctor(doctorId);
    }

    @Override
    public List<Slot> searchAppointments(String specialty, String city, String date)
            throws ServiceFault {
        validateDate(date);

        return repository.allSlots().stream()
                .filter(Slot::isAvailable)
                .filter(slot -> matches(specialty, slot.getSpecialty()))
                .filter(slot -> matches(city, slot.getCity()))
                .filter(slot -> matches(date, slot.getDate()))
                .toList();
    }

    @Override
    public List<Slot> getAvailability(int doctorId, String date) throws ServiceFault {
        requireDoctor(doctorId);
        validateDate(date);

        return repository.allSlots().stream()
                .filter(slot -> slot.getDoctorId() == doctorId)
                .filter(Slot::isAvailable)
                .filter(slot -> matches(date, slot.getDate()))
                .toList();
    }

    @Override
    public BookingResult bookAppointment(int slotId, String patientName, String patientPhone)
            throws ServiceFault {
        if (patientName == null || patientName.isBlank()) {
            throw fault("INVALID_REQUEST", "Le nom du patient est obligatoire.");
        }

        Slot slot = repository.findSlot(slotId);
        if (slot == null) {
            throw fault("SLOT_NOT_FOUND", "Aucun creneau ne correspond a l'identifiant " + slotId + ".");
        }

        String appointmentId = repository.book(slot, patientName.trim());

        BookingResult result = new BookingResult();
        result.setSlot(slot);
        if (appointmentId == null) {
            result.setStatus(BookingStatus.SLOT_ALREADY_BOOKED);
            result.setMessage("Le creneau " + slotId + " est deja reserve.");
        } else {
            result.setStatus(BookingStatus.CONFIRMED);
            result.setAppointmentId(appointmentId);
            result.setMessage("Rendez-vous confirme pour " + patientName.trim()
                    + " le " + slot.getDate() + " a " + slot.getStartTime() + ".");
        }
        return result;
    }

    private Doctor requireDoctor(int doctorId) throws ServiceFault {
        if (doctorId <= 0) {
            throw fault("INVALID_REQUEST", "L'identifiant du medecin doit etre un entier positif.");
        }
        Doctor doctor = repository.findDoctor(doctorId);
        if (doctor == null) {
            throw fault("DOCTOR_NOT_FOUND", "Aucun medecin ne correspond a l'identifiant " + doctorId + ".");
        }
        return doctor;
    }

    private void validateDate(String date) throws ServiceFault {
        if (date != null && !date.isBlank() && !DATE.matcher(date.trim()).matches()) {
            throw fault("INVALID_REQUEST", "La date doit respecter le format AAAA-MM-JJ.");
        }
    }


    private static boolean matches(String criterion, String value) {
        return criterion == null || criterion.isBlank()
                || criterion.trim().equalsIgnoreCase(value);
    }

    private static ServiceFault fault(String code, String message) {
        FaultDetail detail = new FaultDetail();
        detail.setCode(code);
        detail.setMessage(message);
        return new ServiceFault(message, detail);
    }
}
