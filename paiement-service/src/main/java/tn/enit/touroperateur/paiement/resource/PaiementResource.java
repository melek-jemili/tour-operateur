package tn.enit.touroperateur.paiement.resource;

import java.net.URI;
import java.util.List;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.enit.touroperateur.paiement.entity.Paiement;
import tn.enit.touroperateur.paiement.service.PaiementService;

@Path("/paiement")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PaiementResource {

    @Inject
    PaiementService service;

    @GET
    public List<Paiement> lister() {
        return service.lister();
    }

    @GET
    @Path("/{reference}")
    public Paiement afficher(@PathParam("reference") String reference) {
        return service.trouver(reference);
    }

    @POST
    public Response creer(@Valid Paiement paiement, @Context UriInfo uriInfo) {
        Paiement paiementCree = service.creer(paiement);

        URI location = uriInfo.getAbsolutePathBuilder()
                .path(paiementCree.getReference())
                .build();

        return Response.created(location)
                .entity(paiementCree)
                .build();
    }

    @PUT
    @Path("/{reference}")
    public Paiement modifier(
            @PathParam("reference") String reference,
            @Valid Paiement paiement) {

        return service.modifier(reference, paiement);
    }

    @DELETE
    @Path("/{reference}")
    public Response supprimer(@PathParam("reference") String reference) {
        service.supprimer(reference);
        return Response.noContent().build();
    }
}