package tn.enit.touroperateur.hoteldefaillant.service;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import tn.enit.touroperateur.hoteldefaillant.entity.ReservationHotel;
import tn.enit.touroperateur.hoteldefaillant.repository.ReservationHotelRepository;

@ApplicationScoped
public class ReservationHotelService {

    @Inject
    ReservationHotelRepository repository;

    public List<ReservationHotel> lister() {
        return repository.listerTriees();
    }

    public ReservationHotel find(String reference) {
        return repository.findByReference(reference);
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
        existante.setNomHotel(donnees.getNomHotel());
        existante.setNombreChambres(donnees.getNombreChambres());
        existante.setTypeChambre(donnees.getTypeChambre());
        return existante;
    }

    @Transactional
    public void delete(String reference) {
        repository.delete(find(reference));
    }
}
