package tn.enit.touroperateur.vol.service;

import java.util.List;

import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import tn.enit.touroperateur.vol.entity.ReservationVol;
import tn.enit.touroperateur.vol.repository.ReservationVolRepository;

@ApplicationScoped
public class ReservationVolService {

    @Inject
    ReservationVolRepository repository;

    public List<ReservationVol> lister() {
        return repository.listAll(Sort.by("id"));
    }

    public ReservationVol find(String reference) {
        ReservationVol reservation = repository.findByReference(reference);
        if (reservation == null) {
            throw new NotFoundException("Reservation de vol introuvable : " + reference);
        }
        return reservation;
    }

    @Transactional
    public ReservationVol create(ReservationVol reservation, String cle) {
        if (cle != null) {
            ReservationVol deja = repository.find("cle", cle).firstResult();
            if (deja != null) {
                return deja;
            }
        }
        reservation.setCle(cle);
        reservation.setId(null);
        reservation.setReference(null);
        repository.persist(reservation);
        reservation.setReference("VOL-" + reservation.getId());
        return reservation;
    }

    @Transactional
    public ReservationVol update(String reference, ReservationVol donnees) {
        ReservationVol existante = find(reference);
        existante.setNumeroVol(donnees.getNumeroVol());
        existante.setNombreSieges(donnees.getNombreSieges());
        existante.setDateVol(donnees.getDateVol());
        
        return existante;
    }

    @Transactional
    public void cancelByKey(String cle) {
        repository.delete("cle", cle);
    }

    @Transactional
    public void delete(String reference) {
        repository.delete(find(reference));
    }
}
