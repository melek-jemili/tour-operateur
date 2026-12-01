package tn.enit.touroperateur.hotel.service;

import java.util.List;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import tn.enit.touroperateur.hotel.entity.ReservationHotel;
import tn.enit.touroperateur.hotel.repository.ReservationHotelRepository;

@ApplicationScoped
public class ReservationHotelService {

    @Inject
    ReservationHotelRepository repository;

    public List<ReservationHotel> lister() {
        return repository.listAll();
    }

    public ReservationHotel find(String reference) {
        ReservationHotel reservation = repository.findByReference(reference);
        if (reservation == null) {
            throw new NotFoundException("Réservation d'hôtel introuvable : " + reference);
        }
        return reservation;
    }

    @Transactional 
    public List<ReservationHotel> listAll(int page, int size) {
    return repository.findAll().page(Page.of(page, size)).list();
    }

    @Transactional
    public ReservationHotel create(ReservationHotel reservation) {
        reservation.setId(null);
        repository.persist(reservation); 
        reservation.setReference("HOTEL-" + reservation.getId());
        return reservation;
    }

    @Transactional
    public ReservationHotel update(String reference, ReservationHotel donnees) {
        ReservationHotel existante = find(reference);
        existante.setCapacity(donnees.getCapacity());
        existante.setNombreChambres(donnees.getNombreChambres());
        return existante;
    }

    @Transactional
    public void delete(String reference) {
        repository.delete(find(reference));
    }
}