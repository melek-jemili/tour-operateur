package tn.enit.touroperateur.booking.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import tn.enit.touroperateur.booking.entity.Booking;
import tn.enit.touroperateur.booking.entity.BookingStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.function.Consumer;

/**
 * Seul point d'accès à la base. Chaque méthode = une transaction courte.
 * Bean séparé de la saga : un appel interne (this.méthode()) ne passerait pas par l'intercepteur @Transactional.
 */
@ApplicationScoped
public class BookingStore {

    @Inject
    EntityManager em;

    @Transactional
    public Booking create(String hotelId, String flightId, BigDecimal amount) {
        Booking b = new Booking();
        b.setHotelId(hotelId);
        b.setFlightId(flightId);
        b.setAmount(amount);
        em.persist(b);
        return b;
    }

    @Transactional
    public Booking get(Long id) {
        return em.find(Booking.class, id);
    }

    /** Applique la modification et la transition d'état de façon atomique, en vérifiant la table des transitions. */
    @Transactional
    public Booking update(Long id, BookingStatus next, Consumer<Booking> change) {
        Booking b = em.find(Booking.class, id);
        if (b == null) {
            throw new NotFoundException("Booking " + id + " introuvable");
        }
        if (b.getStatus() != next && !b.getStatus().canGoTo(next)) {
            throw new IllegalStateException("Transition interdite : " + b.getStatus() + " -> " + next);
        }
        change.accept(b);
        b.setStatus(next);
        b.setUpdatedAt(Instant.now());
        return b;
    }

    @Transactional
    public List<Booking> findUnfinished() {
        return em.createQuery("select b from Booking b where b.status not in :done", Booking.class)
                .setParameter("done", List.of(BookingStatus.CONFIRMED, BookingStatus.CANCELLED))
                .getResultList();
    }
}