package tn.enit.touroperateur.booking.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.JsonNode;
import io.quarkus.rest.client.reactive.ClientExceptionMapper;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import java.time.LocalDate;

@RegisterRestClient(configKey = "hotel-api")
@Path("/")
public interface HotelApi {
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Ref(String reference) {}
    record Req(String hotelReference, LocalDate dateDebut, LocalDate dateFin,
               Integer nombreChambres, Integer nombrePersonnes, String typeChambre) {}

    @POST @Path("reservation/create")
    Ref create(@HeaderParam("Idempotency-Key") String key, Req req);

    @DELETE @Path("reservation/by-key/{key}")
    void cancel(@PathParam("key") String key);

    @GET @Path("hotel/list")
    Uni<JsonNode> hotels();

    @ClientExceptionMapper
    static RuntimeException map(Response r) {
        return Errors.map("hotel-api", r);
    }
}
