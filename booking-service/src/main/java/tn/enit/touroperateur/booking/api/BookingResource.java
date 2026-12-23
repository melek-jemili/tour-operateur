package tn.enit.touroperateur.booking.api;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import tn.enit.touroperateur.booking.DTO.BookingRequest;
import tn.enit.touroperateur.booking.DTO.BookingResponse;
import tn.enit.touroperateur.booking.entity.Booking;
import tn.enit.touroperateur.booking.service.BookingSaga;
import tn.enit.touroperateur.booking.service.BookingStore;

import java.net.URI;

@Path("/bookings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookingResource {

    @Inject
    BookingSaga saga;
    @Inject
    BookingStore store;

    // Une requête invalide est rejetée avec un 400 par la validation (@Valid).
    @POST
    public Response create(@Valid @NotNull BookingRequest req) {
        Booking b = saga.start(req.hotelId(), req.flightId(), req.amount());
        BookingResponse body = BookingResponse.from(b);
        return switch (b.getStatus()) {
            case CONFIRMED -> Response.created(URI.create("/bookings/" + b.getId())).entity(body).build();
            case CANCELLED -> Response.status(Response.Status.CONFLICT).entity(body).build();
            default -> Response.accepted(body).build(); // compensation incomplète : à suivre via GET
        };
    }

    @GET
    @Path("/{id}")
    public BookingResponse get(@PathParam("id") Long id) {
        Booking b = store.get(id);
        if (b == null) {
            throw new NotFoundException();
        }
        return BookingResponse.from(b);
    }
}