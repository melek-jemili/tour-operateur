package tn.enit.touroperateur.booking.service;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;
import tn.enit.touroperateur.booking.client.FlightClient;
import tn.enit.touroperateur.booking.client.HotelClient;
import tn.enit.touroperateur.booking.client.PaymentClient;
import tn.enit.touroperateur.booking.client.RemoteCallException;
import tn.enit.touroperateur.booking.entity.Booking;

import java.math.BigDecimal;

import static tn.enit.touroperateur.booking.entity.BookingStatus.*;

/** Saga orchestrée : hôtel -> vol -> paiement, avec compensation en ordre inverse. */
@ApplicationScoped
public class BookingSaga {

    private static final Logger LOG = Logger.getLogger(BookingSaga.class);

    @Inject
    BookingStore store;
    @Inject
    HotelClient hotel;
    @Inject
    FlightClient flight;
    @Inject
    PaymentClient payment;

    public Booking start(String hotelId, String flightId, BigDecimal amount) {
        Booking b = store.create(hotelId, flightId, amount);
        return execute(b.getId());
    }

    Booking execute(Long id) {
        Booking b = store.get(id);
        try {
            String hotelRes = hotel.reserve(b.getHotelId(), key(id, "hotel"));
            store.update(id, HOTEL_RESERVED, x -> x.setHotelReservationId(hotelRes));

            String flightRes = flight.reserve(b.getFlightId(), key(id, "flight"));
            store.update(id, FLIGHT_RESERVED, x -> x.setFlightReservationId(flightRes));

            String payId = payment.pay(b.getAmount(), key(id, "payment"));
            store.update(id, PAID, x -> x.setPaymentId(payId));

            return store.update(id, CONFIRMED, x -> { });
        } catch (RemoteCallException e) {
            LOG.warnf("Booking %d : échec (%s), compensation", id, e.getMessage());
            return compensate(id, e.getMessage());
        }
        // Toute autre exception (ex. base de données) remonte : le booking reste dans son état
        // intermédiaire et sera compensé par recover() au prochain démarrage.
    }

    /** Annule, dans l'ordre inverse, ce qui a réussi. Rejouable : les annulations sont idempotentes. */
    Booking compensate(Long id, String reason) {
        Booking b = store.update(id, COMPENSATING, x -> {
            if (x.getFailureReason() == null) {
                x.setFailureReason(reason);
            }
        });

        boolean allDone = true;
        if (b.getPaymentId() != null) {
            allDone &= attempt("refund paiement " + b.getPaymentId(), () -> payment.refund(b.getPaymentId()));
        }
        if (b.getFlightReservationId() != null) {
            allDone &= attempt("annulation vol " + b.getFlightReservationId(),
                    () -> flight.cancel(b.getFlightReservationId()));
        }
        if (b.getHotelReservationId() != null) {
            allDone &= attempt("annulation hôtel " + b.getHotelReservationId(),
                    () -> hotel.cancel(b.getHotelReservationId()));
        }

        if (allDone) {
            return store.update(id, CANCELLED, x -> { });
        }
        return b; // reste COMPENSATING : sera repris par recover()
    }

    /** Au démarrage : toute saga inachevée est compensée. (Hypothèse : une seule instance du service.) */
    void recover(@Observes StartupEvent ev) {
        for (Booking b : store.findUnfinished()) {
            LOG.warnf("Booking %d interrompu en état %s : compensation", b.getId(), b.getStatus());
            compensate(b.getId(), "Interrompu (état " + b.getStatus() + ")");
        }
    }

    private boolean attempt(String what, Runnable action) {
        try {
            action.run();
            return true;
        } catch (RuntimeException e) {
            LOG.errorf(e, "Compensation échouée : %s", what);
            return false;
        }
    }

    private static String key(Long id, String step) {
        return "booking-" + id + "-" + step;
    }
}