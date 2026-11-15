package ma.ensakh.location;

import jakarta.jws.WebService;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebService(endpointInterface = "ma.ensakh.location.GestionLocation",
            serviceName = "GestionLocationService",
            portName = "GestionLocationPort",
            targetNamespace = "http://ensakh.ma/location")
public class GestionLocationImpl implements GestionLocation {

    // LinkedHashMap garde l'ordre d'insertion ; les méthodes sont synchronized
    private final Map<String, Voiture> voitures = new LinkedHashMap<>();

    public GestionLocationImpl() {
        voitures.put("12345-A-6", new Voiture("12345-A-6", "Dacia", "Logan", true));
        voitures.put("23456-B-7", new Voiture("23456-B-7", "Renault", "Clio", true));
        voitures.put("34567-C-8", new Voiture("34567-C-8", "Peugeot", "208", false));
    }

    @Override
    public synchronized Voiture rechercherVoiture(String immatriculation)
            throws VoitureIntrouvableException {
        return trouver(immatriculation);
    }

    @Override
    public synchronized List<Voiture> listerVoitures(boolean disponiblesSeulement) {
        List<Voiture> resultat = new ArrayList<>();
        for (Voiture v : voitures.values()) {
            if (!disponiblesSeulement || v.isDisponible()) {
                resultat.add(v);
            }
        }
        return resultat;
    }

    @Override
    public synchronized boolean louerVoiture(String immatriculation)
            throws VoitureIntrouvableException, VoitureIndisponibleException {
        Voiture voiture = trouver(immatriculation);
        if (!voiture.isDisponible()) {
            throw new VoitureIndisponibleException(
                    "Voiture deja louee : " + immatriculation);
        }
        voiture.setDisponible(false);
        return true;
    }

    @Override
    public synchronized boolean rendreVoiture(String immatriculation)
            throws VoitureIntrouvableException, VoitureNonLoueeException {
        Voiture voiture = trouver(immatriculation);
        if (voiture.isDisponible()) {
            throw new VoitureNonLoueeException(
                    "Voiture non louee : " + immatriculation);
        }
        voiture.setDisponible(true);
        return true;
    }

    @Override
    public synchronized String ajouterVoiture(Voiture voiture) throws VoitureInvalideException {
        if (voiture == null || estVide(voiture.getImmatriculation())) {
            throw new VoitureInvalideException("Immatriculation obligatoire");
        }
        if (estVide(voiture.getMarque())) {
            throw new VoitureInvalideException("Marque obligatoire");
        }
        String immatriculation = voiture.getImmatriculation().trim();
        if (voitures.containsKey(immatriculation)) {
            throw new VoitureInvalideException(
                    "Immatriculation deja presente : " + immatriculation);
        }
        // Une voiture qui entre dans la flotte est disponible
        voitures.put(immatriculation, new Voiture(immatriculation,
                voiture.getMarque().trim(), voiture.getModele(), true));
        return immatriculation;
    }

    @Override
    public synchronized Voiture modifierVoiture(Voiture voiture)
            throws VoitureIntrouvableException, VoitureInvalideException {
        if (voiture == null) {
            throw new VoitureInvalideException("Voiture obligatoire");
        }
        Voiture existante = trouver(voiture.getImmatriculation());
        if (estVide(voiture.getMarque())) {
            throw new VoitureInvalideException("Marque obligatoire");
        }
        existante.setMarque(voiture.getMarque().trim());
        existante.setModele(voiture.getModele());
        return existante;
    }

    @Override
    public synchronized boolean supprimerVoiture(String immatriculation)
            throws VoitureIntrouvableException, VoitureIndisponibleException {
        Voiture voiture = trouver(immatriculation);
        if (!voiture.isDisponible()) {
            throw new VoitureIndisponibleException(
                    "Voiture actuellement louee, suppression impossible : " + immatriculation);
        }
        voitures.remove(voiture.getImmatriculation());
        return true;
    }

    private Voiture trouver(String immatriculation) throws VoitureIntrouvableException {
        Voiture voiture = immatriculation == null ? null : voitures.get(immatriculation.trim());
        if (voiture == null) {
            throw new VoitureIntrouvableException(
                    "Voiture introuvable : " + immatriculation);
        }
        return voiture;
    }

    private static boolean estVide(String valeur) {
        return valeur == null || valeur.isBlank();
    }
}
