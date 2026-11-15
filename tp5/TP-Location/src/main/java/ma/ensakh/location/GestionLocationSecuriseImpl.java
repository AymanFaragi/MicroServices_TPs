package ma.ensakh.location;

import jakarta.jws.HandlerChain;
import jakarta.jws.WebService;

// Même service, mais chaque requête passe d'abord par AuthHandler
@WebService(endpointInterface = "ma.ensakh.location.GestionLocation",
            serviceName = "GestionLocationService",
            portName = "GestionLocationPort",
            targetNamespace = "http://ensakh.ma/location")
@HandlerChain(file = "handlers.xml")
public class GestionLocationSecuriseImpl extends GestionLocationImpl {
}
