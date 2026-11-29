package tn.enit.touroperateur.paiement.repository;

import java.util.List;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import tn.enit.touroperateur.paiement.entity.Paiement;

@ApplicationScoped
public class PaiementRepository implements PanacheRepository<Paiement> {

    public Paiement findByReference(String reference) {
        return find("reference", reference).firstResult();
    }

    public List<Paiement> listAllSortedByReference() {
        return listAll(Sort.by("reference"));
    }
}