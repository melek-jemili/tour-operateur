package tn.enit.touroperateur.booking.client;

import io.quarkus.arc.DefaultBean;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

import java.util.UUID;

/** Simulation : un hotelId commençant par "FAIL" est refusé (hôtel complet). */
@DefaultBean
@ApplicationScoped
public class StubHotelClient implements HotelClient {

    private static final Logger LOG = Logger.getLogger(StubHotelClient.class);

    @Override
    public String reserve(String hotelId, String idempotencyKey) {
        if (hotelId.startsWith("FAIL")) {
            throw new RemoteCallException.Business("Hôtel complet (simulation)");
        }
        String id = "stub-hotel-" + UUID.randomUUID();
        LOG.infof("[STUB] hôtel réservé : %s", id);
        return id;
    }

    @Override
    public void cancel(String reservationId) {
        LOG.infof("[STUB] hôtel ANNULÉ : %s", reservationId);
    }
}