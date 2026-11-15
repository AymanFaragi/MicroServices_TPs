package ma.ensakh.location;

import jakarta.xml.bind.annotation.XmlType;

@XmlType(propOrder = {"immatriculation", "marque", "modele", "disponible"})
public class Voiture {

    private String immatriculation;
    private String marque;
    private String modele;
    private boolean disponible;

    // Obligatoire pour JAXB
    public Voiture() {
    }

    public Voiture(String immatriculation, String marque, String modele, boolean disponible) {
        this.immatriculation = immatriculation;
        this.marque = marque;
        this.modele = modele;
        this.disponible = disponible;
    }

    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }

    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }

    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
}
