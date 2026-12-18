package tp.produits;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.faulttolerance.exceptions.CircuitBreakerOpenException;

import java.util.Map;
import java.util.logging.Logger;

@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class StockResource {

    private static final Logger LOG = Logger.getLogger(StockResource.class.getName());

    @Inject
    StockSimulator simulateur;

    @Inject
    StockService stockService;

    @Inject
    ProduitService produitService;

    @POST
    @Path("simulation/pannes/{n}")
    public Response definirPannes(@PathParam("n") int n) {
        if (n < 0) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("erreur", "Le nombre de pannes doit etre positif ou nul"))
                    .build();
        }
        simulateur.definirPannes(n);
        return Response.noContent().build();
    }

    @GET
    @Path("produits/{id}/stock")
    public Response stock(@PathParam("id") Long id) {
        if (produitService.trouver(id).isEmpty()) {
            return ProduitResource.introuvable(id);
        }
        try {
            return Response.ok(Map.of("produitId", id, "quantite", stockService.consulter())).build();
        } catch (CircuitBreakerOpenException e) {
            LOG.info("[stock] circuit ouvert, simulateur non appele");
            return indisponible("Circuit ouvert");
        } catch (StockIndisponibleException e) {
            LOG.info("[stock] echec apres les tentatives");
            return indisponible("Stock indisponible apres 3 tentatives");
        }
    }

    private static Response indisponible(String message) {
        return Response.status(Response.Status.SERVICE_UNAVAILABLE).entity(Map.of("erreur", message)).build();
    }
}
