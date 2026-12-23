package tn.enit.touroperateur.booking.service;

import tn.enit.touroperateur.booking.DTO.BookingRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import tn.enit.touroperateur.booking.entity.Booking;
import tn.enit.touroperateur.booking.entity.BookingStatus;

import java.time.Instant;
import java.util.List;
import java.util.function.Consumer;


@ApplicationScoped
public class BookingStore {

    @Inject
    EntityManager em;

    @Transactional
    public Booking create(BookingRequest r) {
        Booking b = new Booking();
        b.setHotelId(r.hotelId());
        b.setFlightId(r.flightId());
        b.setAmount(r.amount());
        b.setDateDebut(r.dateDebut());
        b.setDateFin(r.dateFin());
        b.setNombreChambres(r.nombreChambres());
        b.setNombrePersonnes(r.nombrePersonnes());
        b.setTypeChambre(r.typeChambre());
        b.setNombreSieges(r.nombreSieges());
        b.setCompte(r.compte());
        em.persist(b);
        return b;
    }

    @Transactional
    public Booking get(Long id) {
        return em.find(Booking.class, id);
    }

    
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