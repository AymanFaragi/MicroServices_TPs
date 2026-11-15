package ma.ensakh.location;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

import java.util.List;

@WebService(name = "GestionLocation", targetNamespace = "http://ensakh.ma/location")
public interface GestionLocation {

    @WebMethod
    @WebResult(name = "voiture")
    Voiture rechercherVoiture(@WebParam(name = "immatriculation") String immatriculation)
            throws VoitureIntrouvableException;

    @WebMethod
    @WebResult(name = "voiture")
    List<Voiture> listerVoitures(@WebParam(name = "disponiblesSeulement") boolean disponiblesSeulement);

    @WebMethod
    @WebResult(name = "louee")
    boolean louerVoiture(@WebParam(name = "immatriculation") String immatriculation)
            throws VoitureIntrouvableException, VoitureIndisponibleException;

    @WebMethod
    @WebResult(name = "rendue")
    boolean rendreVoiture(@WebParam(name = "immatriculation") String immatriculation)
            throws VoitureIntrouvableException, VoitureNonLoueeException;

    @WebMethod
    @WebResult(name = "immatriculation")
    String ajouterVoiture(@WebParam(name = "voiture") Voiture voiture)
            throws VoitureInvalideException;

    @WebMethod
    @WebResult(name = "voitureModifiee")
    Voiture modifierVoiture(@WebParam(name = "voiture") Voiture voiture)
            throws VoitureIntrouvableException, VoitureInvalideException;

    @WebMethod
    @WebResult(name = "supprimee")
    boolean supprimerVoiture(@WebParam(name = "immatriculation") String immatriculation)
            throws VoitureIntrouvableException, VoitureIndisponibleException;
}
