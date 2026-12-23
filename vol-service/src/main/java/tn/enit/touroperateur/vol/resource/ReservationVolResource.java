package tn.enit.touroperateur.vol.resource;

import java.net.URI;
import java.util.List;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.enit.touroperateur.vol.entity.ReservationVol;
import tn.enit.touroperateur.vol.service.ReservationVolService;

@Path("/vol")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReservationVolResource {

    @Inject
    ReservationVolService service;
    
    @GET
    public List<ReservationVol> lister() {
        return service.lister();
    }

    @GET
    @Path("/{reference}")
    public ReservationVol afficher(@PathParam("reference") String reference) {
        return service.find(reference);
    }

    @POST
    public Response creer(@NotNull @Valid ReservationVol reservation, @HeaderParam("Idempotency-Key") String cle, @Context UriInfo uriInfo) {
        ReservationVol creee = service.create(reservation, cle);
        URI location = uriInfo.getAbsolutePathBuilder().path(creee.getReference()).build();
        return Response.created(location).entity(creee).build();
    }

    @PUT
    @Path("/{reference}")
    public ReservationVol modifier(@PathParam("reference") String reference,
                                   @NotNull @Valid ReservationVol reservation) {
        return service.update(reference, reservation);
    }

    @DELETE
    @Path("/by-key/{cle}")
    public void cancelByKey(@PathParam("cle") String cle) {
        service.cancelByKey(cle);
    }

    @DELETE
    @Path("/{reference}")
    public Response supprimer(@PathParam("reference") String reference) {
        service.delete(reference);
        return Response.noContent().build();
    }
}
