package tp.produits;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.core.Context;

import java.util.List;
import java.util.Map;

@Path("/")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProduitResource {

    @Inject
    ProduitService service;

    @POST
    @Path("produits")
    public Response creer(Produit produit, @Context UriInfo uriInfo) {
        Produit cree = service.creer(produit);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(String.valueOf(cree.getId())).build())
                .entity(cree)
                .build();
    }

    @GET
    @Path("produits")
    public List<Produit> lister() {
        return service.lister();
    }

    @GET
    @Path("produits/{id}")
    public Response trouver(@PathParam("id") Long id) {
        return service.trouver(id)
                .map(p -> Response.ok(p).build())
                .orElseGet(() -> introuvable(id));
    }

    @PUT
    @Path("produits/{id}")
    public Response modifier(@PathParam("id") Long id, Produit produit) {
        return service.modifier(id, produit)
                .map(p -> Response.ok(p).build())
                .orElseGet(() -> introuvable(id));
    }

    @DELETE
    @Path("produits/{id}")
    public Response supprimer(@PathParam("id") Long id) {
        return service.supprimer(id) ? Response.noContent().build() : introuvable(id);
    }

    static Response introuvable(Long id) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("erreur", "Produit introuvable : " + id))
                .build();
    }
}
