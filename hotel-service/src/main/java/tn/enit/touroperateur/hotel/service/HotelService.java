package tn.enit.touroperateur.hotel.service;

import java.util.List;

import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import tn.enit.touroperateur.hotel.DTO.HotelRequest;
import tn.enit.touroperateur.hotel.DTO.HotelResponse;
import tn.enit.touroperateur.hotel.entity.Hotel;
import tn.enit.touroperateur.hotel.repository.HotelRepository;

@ApplicationScoped
public class HotelService {

    @Inject
    HotelRepository repository;

    public List<HotelResponse> listAll(int page, int size) {
        return repository.findAllSorted()
                .page(Page.of(page, size))
                .list()
                .stream()
                .map(HotelResponse::from)
                .toList();
    }

    public HotelResponse find(String reference) {
        return HotelResponse.from(findEntity(reference));
    }

    @Transactional
    public HotelResponse create(HotelRequest request) {
        Hotel hotel = request.toEntity();
        repository.persist(hotel);
        hotel.setReference("HOTEL-" + hotel.getId());
        return HotelResponse.from(hotel);
    }

    @Transactional
    public HotelResponse update(String reference, HotelRequest request) {
        Hotel hotel = findEntity(reference);
        hotel.setTypeChambre(request.chambre());
        hotel.setCapacity(request.capacity());
        hotel.setNombreChambres(request.nombreChambres());
        return HotelResponse.from(hotel);
    }

    @Transactional
    public void delete(String reference) {
        repository.delete(findEntity(reference));
    }

    private Hotel findEntity(String reference) {
        Hotel hotel = repository.findByReference(reference);
        if (hotel == null) {
            throw new NotFoundException("Reservation not found : " + reference);
        }
        return hotel;
    }
}