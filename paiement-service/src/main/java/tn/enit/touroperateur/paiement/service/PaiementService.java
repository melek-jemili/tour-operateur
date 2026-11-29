package tn.enit.touroperateur.paiement.service;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import tn.enit.touroperateur.paiement.entity.Paiement;
import tn.enit.touroperateur.paiement.repository.PaiementRepository;

@ApplicationScoped
public class PaiementService {

    @Inject
    PaiementRepository repository;

    public List<Paiement> lister() {
        return repository.listAllSortedByReference();
    }

    public Paiement trouver(String reference) {
        Paiement paiement = repository.findByReference(reference);

        if (paiement == null) {
            throw new NotFoundException("Paiement introuvable : " + reference);
        }

        return paiement;
    }

    @Transactional
    public Paiement creer(Paiement paiement) {
        paiement.setId(null);
        paiement.setReference(null);

        repository.persist(paiement);

        paiement.setReference("PAY-" + paiement.getId());

        return paiement;
    }

    @Transactional
    public Paiement modifier(String reference, Paiement donnees) {
        Paiement paiementExistant = trouver(reference);

        paiementExistant.setNumeroCarte(donnees.getNumeroCarte());
        paiementExistant.setMontant(donnees.getMontant());

        return paiementExistant;
    }

    @Transactional
    public void supprimer(String reference) {
        Paiement paiement = trouver(reference);
        repository.delete(paiement);
    }
}