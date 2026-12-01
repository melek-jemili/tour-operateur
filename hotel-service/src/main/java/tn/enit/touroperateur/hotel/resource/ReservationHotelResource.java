package tn.enit.touroperateur.hotel.resource;

import java.net.URI;
import java.util.List;
import jakarta.ws.rs.DefaultValue;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.enit.touroperateur.hotel.entity.ReservationHotel;
import tn.enit.touroperateur.hotel.service.ReservationHotelService;

@Path("/hotel")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReservationHotelResource {

    @Inject
    ReservationHotelService service;

    @GET
    @Path("list/{reference}")
    public ReservationHotel afficher(@PathParam("reference") String reference) {
        return service.find(reference);
    }

    @GET 
    @Path("/list")
    public List<ReservationHotel> listAllHotels(
        @QueryParam("page") @DefaultValue("0") @Min(0) int page,
        @QueryParam("size") @DefaultValue("5") @Min(1) @Max(100) int size) {
    return service.listAll(page, size);
} 

    @POST
    @Path("create")
    public Response creer(@Valid ReservationHotel reservation, @Context UriInfo uriInfo) {
        ReservationHotel creee = service.create(reservation);
        URI location = uriInfo.getAbsolutePathBuilder().path(creee.getReference()).build();
        return Response.created(location).entity(creee).build();
    }

    @PUT
    @Path("update/{reference}")
    public ReservationHotel modifier(@PathParam("reference") String reference,
                                     @Valid ReservationHotel reservation) {
        return service.update(reference, reservation);
    }

    @DELETE
    @Path("delete/{reference}")
    public Response supprimer(@PathParam("reference") String reference) {
        service.delete(reference);
        return Response.noContent().build();
    }
}