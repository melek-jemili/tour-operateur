package tn.enit.touroperateur.hotel.repository;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
import tn.enit.touroperateur.hotel.entity.Hotel;

import io.quarkus.panache.common.Sort;

@ApplicationScoped
public class HotelRepository implements PanacheRepository<Hotel> {

    public Hotel findByReference(String reference) {
        return find("reference", reference).firstResult();
    }

    public PanacheQuery<Hotel> findAllSorted() {
        return findAll(Sort.by("hotel_id"));
    }

    public Hotel findByReferenceForUpdate(String reference) {
    return find("reference", reference)
            .withLock(LockModeType.PESSIMISTIC_WRITE)
            .firstResult();
}

}