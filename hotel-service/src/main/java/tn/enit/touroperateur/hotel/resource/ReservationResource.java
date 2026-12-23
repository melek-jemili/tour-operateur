package tn.enit.touroperateur.hotel.resource;

import java.net.URI;
import java.util.List;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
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

import tn.enit.touroperateur.hotel.DTO.ReservationRequest;
import tn.enit.touroperateur.hotel.DTO.ReservationResponse;
import tn.enit.touroperateur.hotel.service.ReservationService;

@Path("/reservation")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReservationResource {

    @Inject
    ReservationService service;

    @POST
    @Path ("/create")
    public Response create(@Valid ReservationRequest request, @HeaderParam("Idempotency-Key") String cle, @Context UriInfo uriInfo) {
        ReservationResponse created = service.create(request, cle);
        URI location = uriInfo.getAbsolutePathBuilder().path(created.reference()).build();
        return Response.created(location).entity(created).build();
    }

    @GET
    @Path("list/{reference}")
    public ReservationResponse find(@PathParam("reference") String reference) {
        return service.find(reference);
    }

    @GET
    @Path("/listall")
    public List<ReservationResponse> listAll(
            @QueryParam("page") @DefaultValue("0") @Min(0) int page,
            @QueryParam("size") @DefaultValue("5") @Min(1) @Max(100) int size) {
        return service.listAll(page, size);
    }

    @PUT 
    @Path("update/{reference}")
    public ReservationResponse update(@PathParam("reference") String reference,
                                      @Valid ReservationRequest request) {
        return service.update(reference, request);

    }   
    
    @DELETE
    @Path("/by-key/{cle}")
    public void cancelByKey(@PathParam("cle") String cle) {
        service.cancelByKey(cle);
    }

    @DELETE
    @Path("/delete/{reference}")
    public Response delete(@PathParam("reference") String reference) {
        service.delete(reference);
        return Response.noContent().build();
    }
}