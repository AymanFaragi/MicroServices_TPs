package ma.ensakh.soap.soap;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.ensakh.soap.model.Employe;
import ma.ensakh.soap.service.EmployeService;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import java.io.IOException;
import java.io.StringWriter;
import java.sql.SQLException;

/**
 * Point de terminaison SOAP 1.2 : http://localhost:8080/TP-SOAP/soap
 *
 * Rôle limité au protocole : lire l'enveloppe XML, identifier l'opération,
 * extraire les paramètres, appeler EmployeService puis produire la réponse
 * SOAP ou le SOAP Fault.
 */
@WebServlet("/soap")
public class SoapServlet extends HttpServlet {

    static final String SOAP_NS = "http://www.w3.org/2003/05/soap-envelope";

    static final String APP_NS = "http://ensakh.ma/soap";

    private static final String XMLNS_NS = "http://www.w3.org/2000/xmlns/";

    private final EmployeService service = new EmployeService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

        response.setContentType("text/plain; charset=UTF-8");
        response.getWriter().println(
                "Service SOAP 1.2 de gestion des employés disponible. "
                        + "Envoyez une requête POST.\n"
                        + "Opérations : ajouterEmploye, getEmploye, "
                        + "modifierEmploye, supprimerEmploye.");
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/soap+xml; charset=UTF-8");

        try {
            Element operation = lireOperation(request);
            traiter(operation, response);

        } catch (SoapFault fault) {
            envoyerFault(response, fault);

        } catch (SAXException | ParserConfigurationException e) {
            envoyerFault(response, SoapFault.sender("XmlInvalide",
                    "Le document XML est invalide."));

        } catch (SQLException e) {
            // Le détail (URL, utilisateur, message du SGBD) reste dans les
            // journaux Tomcat et n'est jamais renvoyé au client.
            getServletContext().log("Erreur d'accès à la base de données.", e);
            envoyerFault(response,
                    SoapFault.receiver("Une erreur interne est survenue."));

        } catch (Exception e) {
            getServletContext().log("Erreur interne du service SOAP.", e);
            envoyerFault(response,
                    SoapFault.receiver("Une erreur interne est survenue."));
        }
    }

    /**
     * Analyse et vérifie l'enveloppe SOAP 1.2, puis renvoie l'élément
     * d'opération (premier enfant du Body).
     */
    private Element lireOperation(HttpServletRequest request)
            throws SoapFault, SAXException, ParserConfigurationException,
            IOException {

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

        factory.setNamespaceAware(true);
        // Protection contre les attaques XXE.
        factory.setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature(
                "http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature(
                "http://xml.org/sax/features/external-parameter-entities",
                false);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

        Document document = factory.newDocumentBuilder()
                .parse(request.getInputStream());

        Element envelope = document.getDocumentElement();

        if (!"Envelope".equals(envelope.getLocalName())) {
            throw SoapFault.sender("EnveloppeInvalide",
                    "L'élément racine doit être une Envelope SOAP.");
        }

        if (!SOAP_NS.equals(envelope.getNamespaceURI())) {
            // SOAP 1.2 : une enveloppe d'un autre espace de noms (SOAP 1.1
            // par exemple) déclenche un Fault VersionMismatch, associé à
            // HTTP 500 par le binding HTTP de SOAP 1.2 (Part 2, §7.5.1.2).
            throw new SoapFault(500, SoapFault.VERSION_MISMATCH, null,
                    "Espace de noms de l'enveloppe invalide : "
                            + "SOAP 1.2 attendu (" + SOAP_NS + ").");
        }

        Element body = premierEnfant(envelope, SOAP_NS, "Body");

        if (body == null) {
            throw SoapFault.sender("EnveloppeInvalide",
                    "Le message SOAP ne contient pas de Body.");
        }

        Element operation = premierElement(body);

        if (operation == null) {
            throw SoapFault.sender("OperationAbsente",
                    "Le corps du message SOAP ne contient aucune opération.");
        }

        if (!APP_NS.equals(operation.getNamespaceURI())) {
            throw SoapFault.sender("OperationInconnue",
                    "Espace de noms de l'opération invalide : "
                            + APP_NS + " attendu.");
        }

        return operation;
    }

    private void traiter(Element operation, HttpServletResponse response)
            throws Exception {

        switch (operation.getLocalName()) {

            case "ajouterEmploye" -> {
                Employe employe = service.ajouterEmploye(
                        texte(operation, "nom"),
                        texte(operation, "prenom"),
                        texte(operation, "email"),
                        texte(operation, "departement"));

                envoyerEmploye(response, "ajouterEmployeResponse",
                        "Employé ajouté avec succès.", employe);
            }

            case "getEmploye" -> {
                Employe employe = service.getEmploye(texte(operation, "id"));

                envoyerEmploye(response, "getEmployeResponse", null, employe);
            }

            case "modifierEmploye" -> {
                Employe employe = service.modifierEmploye(
                        texte(operation, "id"),
                        texte(operation, "nom"),
                        texte(operation, "prenom"),
                        texte(operation, "email"),
                        texte(operation, "departement"));

                envoyerEmploye(response, "modifierEmployeResponse",
                        "Employé modifié avec succès.", employe);
            }

            case "supprimerEmploye" -> {
                int id = service.supprimerEmploye(texte(operation, "id"));

                Document document = nouvelleEnveloppe();
                Element resultat = reponse(document, "supprimerEmployeResponse");
                ajouterElement(document, resultat, "message",
                        "Employé supprimé avec succès.");
                ajouterElement(document, resultat, "id", String.valueOf(id));

                ecrireDocument(response, document);
            }

            default -> throw SoapFault.sender("OperationInconnue",
                    "Opération SOAP inconnue : "
                            + operation.getLocalName() + ".");
        }
    }

    /** Texte d'un paramètre de l'opération, ou null s'il est absent. */
    private String texte(Element operation, String nom) {
        Element element = premierEnfant(operation, APP_NS, nom);
        return element == null ? null : element.getTextContent();
    }

    private Element premierEnfant(Element parent, String namespace,
                                  String nom) {
        for (Node node = parent.getFirstChild();
             node != null;
             node = node.getNextSibling()) {

            if (node instanceof Element element
                    && namespace.equals(element.getNamespaceURI())
                    && nom.equals(element.getLocalName())) {
                return element;
            }
        }
        return null;
    }

    private Element premierElement(Element parent) {
        for (Node node = parent.getFirstChild();
             node != null;
             node = node.getNextSibling()) {

            if (node instanceof Element element) {
                return element;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // Construction des réponses
    // ------------------------------------------------------------------

    private Document nouvelleEnveloppe() throws ParserConfigurationException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);

        Document document = factory.newDocumentBuilder().newDocument();

        Element envelope = document.createElementNS(SOAP_NS, "env:Envelope");
        envelope.setAttributeNS(XMLNS_NS, "xmlns:et", APP_NS);
        document.appendChild(envelope);

        envelope.appendChild(document.createElementNS(SOAP_NS, "env:Body"));
        return document;
    }

    private Element body(Document document) {
        return (Element) document.getDocumentElement().getFirstChild();
    }

    private Element reponse(Document document, String nom) {
        Element element = document.createElementNS(APP_NS, "et:" + nom);
        body(document).appendChild(element);
        return element;
    }

    private void envoyerEmploye(HttpServletResponse response, String nomReponse,
                                String message, Employe employe)
            throws Exception {

        Document document = nouvelleEnveloppe();
        Element resultat = reponse(document, nomReponse);

        if (message != null) {
            ajouterElement(document, resultat, "message", message);
        }

        Element element = document.createElementNS(APP_NS, "et:employe");
        resultat.appendChild(element);

        ajouterElement(document, element, "id", String.valueOf(employe.getId()));
        ajouterElement(document, element, "nom", employe.getNom());
        ajouterElement(document, element, "prenom", employe.getPrenom());
        ajouterElement(document, element, "email", employe.getEmail());
        ajouterElement(document, element, "departement",
                employe.getDepartement());

        ecrireDocument(response, document);
    }

    private void ajouterElement(Document document, Element parent,
                                String nom, String valeur) {
        Element element = document.createElementNS(APP_NS, "et:" + nom);
        element.setTextContent(valeur);
        parent.appendChild(element);
    }

    /**
     * SOAP 1.2 Fault :
     * env:Code/env:Value (+ env:Subcode applicatif) et env:Reason/env:Text.
     */
    private void envoyerFault(HttpServletResponse response, SoapFault fault)
            throws IOException {

        response.setStatus(fault.getStatut());

        try {
            Document document = nouvelleEnveloppe();

            Element faultElement = document.createElementNS(SOAP_NS, "env:Fault");
            body(document).appendChild(faultElement);

            Element code = document.createElementNS(SOAP_NS, "env:Code");
            faultElement.appendChild(code);

            Element valeur = document.createElementNS(SOAP_NS, "env:Value");
            valeur.setTextContent("env:" + fault.getCode());
            code.appendChild(valeur);

            if (fault.getSousCode() != null) {
                Element subcode = document.createElementNS(SOAP_NS, "env:Subcode");
                Element subValeur = document.createElementNS(SOAP_NS, "env:Value");
                subValeur.setTextContent("et:" + fault.getSousCode());
                subcode.appendChild(subValeur);
                code.appendChild(subcode);
            }

            Element reason = document.createElementNS(SOAP_NS, "env:Reason");
            faultElement.appendChild(reason);

            Element text = document.createElementNS(SOAP_NS, "env:Text");
            text.setAttributeNS(XMLConstants.XML_NS_URI, "xml:lang", "fr");
            text.setTextContent(fault.getMessage());
            reason.appendChild(text);

            ecrireDocument(response, document);

        } catch (Exception e) {
            getServletContext().log("Impossible de construire le SOAP Fault.", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void ecrireDocument(HttpServletResponse response, Document document)
            throws Exception {

        TransformerFactory factory = TransformerFactory.newInstance();
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");

        Transformer transformer = factory.newTransformer();
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");

        StringWriter writer = new StringWriter();
        transformer.transform(new DOMSource(document), new StreamResult(writer));

        response.getWriter().write(writer.toString());
    }
}
