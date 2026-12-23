package tn.enit.touroperateur.vol.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import tn.enit.touroperateur.vol.entity.ReservationVol;

@ApplicationScoped
public class ReservationVolRepository implements PanacheRepository<ReservationVol> {

    
    public ReservationVol findByReference(String reference) {
        return find("reference", reference).firstResult();
    }
}
