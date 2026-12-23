package tn.enit.touroperateur.booking.client;

import io.quarkus.arc.DefaultBean;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

import java.util.UUID;

/** Simulation : un flightId commençant par "FAIL" est refusé (vol complet). */
@DefaultBean
@ApplicationScoped
public class StubFlightClient implements FlightClient {

    private static final Logger LOG = Logger.getLogger(StubFlightClient.class);

    @Override
    public String reserve(String flightId, String idempotencyKey) {
        if (flightId.startsWith("FAIL")) {
            throw new RemoteCallException.Business("Vol complet (simulation)");
        }
        String id = "stub-flight-" + UUID.randomUUID();
        LOG.infof("[STUB] vol réservé : %s", id);
        return id;
    }

    @Override
    public void cancel(String reservationId) {
        LOG.infof("[STUB] vol ANNULÉ : %s", reservationId);
    }
}