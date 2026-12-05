package tn.enit.touroperateur.hotel.service;

import java.util.List;

import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import tn.enit.touroperateur.hotel.DTO.ReservationHotelRequest;
import tn.enit.touroperateur.hotel.DTO.ReservationHotelResponse;
import tn.enit.touroperateur.hotel.entity.ReservationHotel;
import tn.enit.touroperateur.hotel.repository.ReservationHotelRepository;

@ApplicationScoped
public class ReservationHotelService {

    @Inject
    ReservationHotelRepository repository;

    public List<ReservationHotelResponse> listAll(int page, int size) {
        return repository.findAllSorted()
                .page(Page.of(page, size))
                .list()
                .stream()
                .map(ReservationHotelResponse::from)
                .toList();
    }

    public ReservationHotelResponse find(String reference) {
        return ReservationHotelResponse.from(findEntity(reference));
    }

    @Transactional
    public ReservationHotelResponse create(ReservationHotelRequest request) {
        ReservationHotel hotel = request.toEntity();
        repository.persist(hotel);
        hotel.setReference("HOTEL-" + hotel.getId());
        return ReservationHotelResponse.from(hotel);
    }

    @Transactional
    public ReservationHotelResponse update(String reference, ReservationHotelRequest request) {
        ReservationHotel hotel = findEntity(reference);
        hotel.setTypeChambre(request.chambre());
        hotel.setCapacity(request.capacity());
        hotel.setNombreChambres(request.nombreChambres());
        return ReservationHotelResponse.from(hotel);
    }

    @Transactional
    public void delete(String reference) {
        repository.delete(findEntity(reference));
    }

    private ReservationHotel findEntity(String reference) {
        ReservationHotel hotel = repository.findByReference(reference);
        if (hotel == null) {
            throw new NotFoundException("Reservation not found : " + reference);
        }
        return hotel;
    }
}