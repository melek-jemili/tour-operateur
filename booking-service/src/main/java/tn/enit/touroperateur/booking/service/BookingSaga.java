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

import io.quarkus.scheduler.Scheduled;
import jakarta.ws.rs.ProcessingException;
import org.eclipse.microprofile.faulttolerance.exceptions.FaultToleranceException;
import tn.enit.touroperateur.booking.DTO.BookingRequest;

import static tn.enit.touroperateur.booking.entity.BookingStatus.*;


@ApplicationScoped
public class BookingSaga {

    private static final Logger LOG = Logger.getLogger(BookingSaga.class);

    @Inject
    BookingEvents events;
    @Inject
    BookingStore store;
    @Inject
    HotelClient hotel;
    @Inject
    FlightClient flight;
    @Inject
    PaymentClient payment;

    public Booking start(BookingRequest req) {
        Booking b = store.create(req);
        b = execute(b.getId());
        events.publish(b);
        return b;
    }

    Booking execute(Long id) {
        Booking b = store.get(id);
        try {
            String hotelRes = hotel.reserve(b, key(id, "hotel"));
            store.update(id, HOTEL_RESERVED, x -> x.setHotelReservationId(hotelRes));

            String flightRes = flight.reserve(b, key(id, "flight"));
            store.update(id, FLIGHT_RESERVED, x -> x.setFlightReservationId(flightRes));

            String payId = payment.pay(b, key(id, "payment"));
            store.update(id, PAID, x -> x.setPaymentId(payId));

            return store.update(id, CONFIRMED, x -> { });
        } catch (RemoteCallException | FaultToleranceException | ProcessingException e) {
            LOG.warnf("Booking %d : échec (%s), compensation", id, e.getMessage());
            return compensate(id, e.getMessage());
        }
        
    }

    
    Booking compensate(Long id, String reason) {
        Booking b = store.update(id, COMPENSATING, x -> {
            if (x.getFailureReason() == null) {
                x.setFailureReason(reason);
            }
        });

        Long bid = b.getId();
        boolean allDone = true;
        if (b.getFlightReservationId() != null) {
            allDone &= attempt("paiement " + bid, () -> payment.cancel(key(bid, "payment")));
        }
        if (b.getHotelReservationId() != null) {
            allDone &= attempt("vol " + bid, () -> flight.cancel(key(bid, "flight")));
        }
        allDone &= attempt("hôtel " + bid, () -> hotel.cancel(key(bid, "hotel")));

        if (allDone) {
            return store.update(id, CANCELLED, x -> { });
        }
        return b; 
    }

    
    @Scheduled(every = "30s", delayed = "30s", concurrentExecution = Scheduled.ConcurrentExecution.SKIP)
    void retryCompensations() {
        for (Booking b : store.findUnfinished()) {
            if (b.getStatus() == COMPENSATING) {
                events.publish(compensate(b.getId(), b.getFailureReason()));
            }
        }
    }

    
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