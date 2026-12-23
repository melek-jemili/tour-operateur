package tn.enit.touroperateur.booking.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.JsonNode;
import io.quarkus.rest.client.reactive.ClientExceptionMapper;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import java.math.BigDecimal;
import java.time.LocalDate;

@RegisterRestClient(configKey = "flight-api")
@Path("/")
public interface FlightApi {
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Ref(String reference) {}
    record Req(String numeroVol, Integer nombreSieges, LocalDate dateVol) {}

    @POST @Path("vol")
    Ref create(@HeaderParam("Idempotency-Key") String key, Req req);

    @DELETE @Path("vol/by-key/{key}")
    void cancel(@PathParam("key") String key);

    @GET @Path("vol")
    Uni<JsonNode> flights();

    @ClientExceptionMapper
    static RuntimeException map(Response r) {
        return Errors.map("flight-api", r);
    }
}
