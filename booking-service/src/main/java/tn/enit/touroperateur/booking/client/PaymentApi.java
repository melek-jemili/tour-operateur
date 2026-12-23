package tn.enit.touroperateur.booking.client;


import io.quarkus.rest.client.reactive.ClientExceptionMapper;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import java.math.BigDecimal;


@RegisterRestClient(configKey = "payment-api")
@Path("/")
public interface PaymentApi {
    record Req(String compte, BigDecimal montant) {}

    @POST @Path("paiements")
    void pay(@HeaderParam("Idempotency-Key") String key, Req req);

    @DELETE @Path("paiements/{key}")
    void cancel(@PathParam("key") String key);

    @ClientExceptionMapper
    static RuntimeException map(Response r) {
        return Errors.map("payment-api", r);
    }
}
