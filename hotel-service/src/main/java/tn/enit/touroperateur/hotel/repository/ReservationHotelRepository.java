package tn.enit.touroperateur.hotel.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import tn.enit.touroperateur.hotel.entity.ReservationHotel;
import java.util.List;
import io.quarkus.panache.common.Sort;

@ApplicationScoped
public class ReservationHotelRepository implements PanacheRepository<ReservationHotel> {

    public ReservationHotel findByReference(String reference) {
        return find("reference", reference).firstResult();
    }

    public List<ReservationHotel> listAll() {
        return listAll(Sort.by("reference"));
    }
}