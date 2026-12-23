package tn.enit.touroperateur.hoteldefaillant.repository;

import java.util.List;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import tn.enit.touroperateur.hoteldefaillant.entity.ReservationHotel;

@ApplicationScoped
public class ReservationHotelRepository implements PanacheRepository<ReservationHotel> {

    public ReservationHotel findByReference(String reference) {
        return find("reference", reference).firstResult();
    }

    public List<ReservationHotel> listerTriees() {
        return listAll(Sort.by("reference"));
    }
}
