package tn.enit.touroperateur.paiement.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import tn.enit.touroperateur.paiement.entity.Compte;

@ApplicationScoped
public class CompteRepository implements PanacheRepository<Compte> {

    public Compte findByNumero(String numero) {
        return find("numero", numero).firstResult();
    }
}
