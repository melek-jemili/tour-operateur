package tn.enit.touroperateur.notification;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.smallrye.reactive.messaging.annotations.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Incoming;

@ApplicationScoped
public class BookingEventConsumer {
    @Inject ObjectMapper mapper;
    @Inject NotificationService service;

    @Incoming("notifications")
    @Blocking
    public void consume(String json) throws JsonProcessingException {
        service.record(mapper.readValue(json, BookingEvent.class));
    }
}
