package ma.ensakh.location.securite;

import jakarta.xml.soap.SOAPConstants;
import jakarta.xml.soap.SOAPException;
import jakarta.xml.soap.SOAPFactory;
import jakarta.xml.soap.SOAPFault;
import jakarta.xml.soap.SOAPHeader;
import jakarta.xml.ws.handler.MessageContext;
import jakarta.xml.ws.handler.soap.SOAPHandler;
import jakarta.xml.ws.handler.soap.SOAPMessageContext;
import jakarta.xml.ws.soap.SOAPFaultException;
import org.w3c.dom.NodeList;

import javax.xml.namespace.QName;
import java.util.Set;

public class AuthHandler implements SOAPHandler<SOAPMessageContext> {

    public static final String WSSE_NS =
        "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd";

    // Exemple pédagogique : en production, mots de passe hachés en base
    private static final String USER = "admin";
    private static final String PASSWORD = "ensa2026";

    @Override
    public boolean handleMessage(SOAPMessageContext context) {
        boolean sortant = (Boolean) context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY);
        if (sortant) {
            return true;
        }

        try {
            SOAPHeader header = context.getMessage().getSOAPHeader();
            if (header == null) {
                refuser("En-tete de securite absent");
            }
            String user = lire(header, "Username");
            String password = lire(header, "Password");
            if (!USER.equals(user) || !PASSWORD.equals(password)) {
                refuser("Authentification echouee");
            }
            return true;
        } catch (SOAPException e) {
            refuser("Message SOAP illisible");
            return false;
        }
    }

    private String lire(SOAPHeader header, String nom) {
        NodeList liste = header.getElementsByTagNameNS(WSSE_NS, nom);
        return liste.getLength() == 0 ? null : liste.item(0).getTextContent();
    }

    private void refuser(String raison) {
        try {
            SOAPFault fault = SOAPFactory.newInstance().createFault(
                    raison, new QName(SOAPConstants.URI_NS_SOAP_ENVELOPE, "Client"));
            throw new SOAPFaultException(fault);
        } catch (SOAPException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean handleFault(SOAPMessageContext context) {
        return true;
    }

    @Override
    public void close(MessageContext context) {
    }

    // Déclare que ce handler traite l'en-tête Security (mustUnderstand="1")
    @Override
    public Set<QName> getHeaders() {
        return Set.of(new QName(WSSE_NS, "Security"));
    }
}
