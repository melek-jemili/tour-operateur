package tn.enit.touroperateur.booking.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import tn.enit.touroperateur.booking.client.FlightApi;
import tn.enit.touroperateur.booking.client.HotelApi;
import java.time.Duration;

@Path("/offers")
public class OfferResource {
    @RestClient
    HotelApi hotels;
    @RestClient
    FlightApi flights;

    public record Offers(JsonNode hotels, JsonNode flights) {}

    
    @GET
    public Uni<Offers> offers() {
        return Uni.combine().all().unis(safe(hotels.hotels()), safe(flights.flights())).asTuple()
                .map(t -> new Offers(t.getItem1(), t.getItem2()));
    }

    private static Uni<JsonNode> safe(Uni<JsonNode> call) {
        return call.ifNoItem().after(Duration.ofSeconds(3)).fail()
                .onFailure().recoverWithItem(JsonNodeFactory.instance.arrayNode());
    }
}
