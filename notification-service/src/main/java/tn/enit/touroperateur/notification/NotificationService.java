package tn.enit.touroperateur.notification;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.Instant;
import org.jboss.logging.Logger;

@ApplicationScoped
public class NotificationService {
    private static final Logger LOG = Logger.getLogger(NotificationService.class);

    @Transactional
    public void record(BookingEvent event) {
        if (event == null || event.bookingId() == null || event.bookingId() <= 0
                || event.status() == null || event.status().isBlank()) {
            throw new IllegalArgumentException("Evenement de reservation invalide");
        }
        String message = switch (event.status()) {
            case "CONFIRMED" -> "Votre voyage BOOK-" + event.bookingId() + " est confirme.";
            case "CANCELLED" -> "Votre reservation BOOK-" + event.bookingId() + " est annulee.";
            default -> null;
        };
        // Seuls les resultats definitifs donnent une notification au client.
        if (message == null) return;
        // Kafka peut livrer plusieurs fois le meme evenement.
        if (Notification.count("bookingId = ?1 and status = ?2", event.bookingId(), event.status()) > 0) return;
        Notification notification = new Notification();
        notification.bookingId = event.bookingId();
        notification.status = event.status();
        notification.message = message;
        notification.createdAt = Instant.now();
        notification.persist();
        LOG.infof("Notification enregistree pour BOOK-%d : %s", event.bookingId(), event.status());
    }
}
