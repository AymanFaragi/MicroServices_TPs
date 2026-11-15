package ma.ensakh.rdv.service;

import ma.ensakh.rdv.generated.Doctor;
import ma.ensakh.rdv.generated.Slot;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RendezVousRepository {

    private final Map<Integer, Doctor> doctors = new LinkedHashMap<>();
    private final Map<Integer, Slot> slots = new LinkedHashMap<>();
    private final Map<String, String> appointments = new LinkedHashMap<>();
    private int nextAppointment = 1;

    public RendezVousRepository() {
        addDoctor(1, "Amina", "Benali", "Cardiologie", "Khouribga", "0523-49-10-01");
        addDoctor(2, "Youssef", "El Idrissi", "Dermatologie", "Casablanca", "0522-30-20-02");
        addDoctor(3, "Salma", "Alaoui", "Generaliste", "Khouribga", "0523-49-30-03");
        addDoctor(4, "Karim", "Tazi", "Pediatrie", "Rabat", "0537-70-40-04");

        addSlot(101, 1, "2026-12-01", "09:00", "09:30", true);
        addSlot(102, 1, "2026-12-01", "09:30", "10:00", true);
        addSlot(103, 1, "2026-12-01", "10:00", "10:30", false);
        addSlot(104, 1, "2026-12-02", "14:00", "14:30", true);
        addSlot(201, 2, "2026-12-01", "11:00", "11:30", true);
        addSlot(202, 2, "2026-12-02", "15:00", "15:30", true);
        addSlot(301, 3, "2026-12-01", "08:30", "09:00", true);
        addSlot(302, 3, "2026-12-01", "09:00", "09:30", false);
        addSlot(303, 3, "2026-12-02", "10:00", "10:30", true);
        addSlot(401, 4, "2026-12-02", "16:00", "16:30", true);
    }

    public synchronized Doctor findDoctor(int doctorId) {
        return doctors.get(doctorId);
    }

    public synchronized Slot findSlot(int slotId) {
        return slots.get(slotId);
    }

    public synchronized List<Slot> allSlots() {
        return new ArrayList<>(slots.values());
    }

    public synchronized Collection<Doctor> allDoctors() {
        return new ArrayList<>(doctors.values());
    }


    public synchronized String book(Slot slot, String patientName) {
        if (!slot.isAvailable()) {
            return null;
        }
        slot.setAvailable(false);
        String appointmentId = String.format("RDV-%04d", nextAppointment++);
        appointments.put(appointmentId, patientName);
        return appointmentId;
    }

    private void addDoctor(int id, String firstName, String lastName,
                           String specialty, String city, String phone) {
        Doctor doctor = new Doctor();
        doctor.setDoctorId(id);
        doctor.setFirstName(firstName);
        doctor.setLastName(lastName);
        doctor.setSpecialty(specialty);
        doctor.setCity(city);
        doctor.setPhone(phone);
        doctors.put(id, doctor);
    }

    private void addSlot(int id, int doctorId, String date, String start,
                         String end, boolean available) {
        Doctor doctor = doctors.get(doctorId);
        Slot slot = new Slot();
        slot.setSlotId(id);
        slot.setDoctorId(doctorId);
        slot.setDoctorName("Dr " + doctor.getFirstName() + " " + doctor.getLastName());
        slot.setSpecialty(doctor.getSpecialty());
        slot.setCity(doctor.getCity());
        slot.setDate(date);
        slot.setStartTime(start);
        slot.setEndTime(end);
        slot.setAvailable(available);
        slots.put(id, slot);
    }
}
