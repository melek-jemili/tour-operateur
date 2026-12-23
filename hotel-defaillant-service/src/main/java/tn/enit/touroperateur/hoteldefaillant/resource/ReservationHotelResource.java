package tn.enit.touroperateur.hoteldefaillant.resource;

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
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import tn.enit.touroperateur.hoteldefaillant.entity.ReservationHotel;
import tn.enit.touroperateur.hoteldefaillant.service.ReservationHotelService;

@Path("/hotel")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReservationHotelResource {

    @Inject
    ReservationHotelService service;

    @GET
    public List<ReservationHotel> lister() {
        return service.lister();
    }

    @GET
    @Path("/{reference}")
    public ReservationHotel afficher(@PathParam("reference") String reference) {
        return service.find(reference);
    }

    @POST
    public Response creer(@Valid ReservationHotel reservation) {
        ReservationHotel creee = service.create(reservation);
        return Response.ok(creee).build();
    }

    @PUT
    @Path("/{reference}")
    public ReservationHotel modifier(@PathParam("reference") String reference,
                                     @Valid ReservationHotel reservation) {
        return service.update(reference, reservation);
    }

    @DELETE
    @Path("/{reference}")
    public Response supprimer(@PathParam("reference") String reference) {
        service.delete(reference);
        return Response.noContent().build();
    }
}
