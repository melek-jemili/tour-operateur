package tn.enit.touroperateur.hotel.repository;


import java.time.LocalDate;
import java.util.List;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import tn.enit.touroperateur.hotel.entity.Hotel;
import tn.enit.touroperateur.hotel.entity.Reservation;

@ApplicationScoped
public class ReservationRepository implements PanacheRepository<Reservation> {

    public Reservation findByReference(String reference) {
        return find("reference", reference).firstResult();
    }

    public PanacheQuery<Reservation> findAllSorted() {
        return findAll(Sort.by("id"));
    }

    // Réservations de cette catégorie dont la période chevauche [debut, fin)
    public List<Reservation> findOverlapping(Hotel hotel, LocalDate debut, LocalDate fin) {
        return list("hotel = ?1 and dateDebut < ?3 and dateFin > ?2", hotel, debut, fin);
    }
} 
