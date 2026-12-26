package tn.enit.touroperateur.paiement.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
import tn.enit.touroperateur.paiement.entity.Compte;

@ApplicationScoped
public class CompteRepository implements PanacheRepository<Compte> {

    public Compte findByNumero(String numero) {
        return find("numero", numero).firstResult();
    }

    /** Lit le compte en le verrouillant jusqu'a la fin de la transaction (SELECT ... FOR UPDATE). */
    public Compte findByNumeroVerrouille(String numero) {
        return find("numero", numero).withLock(LockModeType.PESSIMISTIC_WRITE).firstResult();
    }
}
