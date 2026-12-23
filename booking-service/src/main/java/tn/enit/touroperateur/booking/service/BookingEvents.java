package tn.enit.touroperateur.booking.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.jboss.logging.Logger;
import tn.enit.touroperateur.booking.entity.Booking;

@ApplicationScoped
public class BookingEvents {
    @Inject
    @Channel("booking-events")
    Emitter<String> emitter;

   
    void publish(Booking b) {
        try {
            emitter.send("{\"bookingId\":" + b.getId() + ",\"status\":\"" + b.getStatus() + "\"}");
        } catch (RuntimeException e) {
            Logger.getLogger(BookingEvents.class).warn("Événement non publié", e);
        }
    }
}
