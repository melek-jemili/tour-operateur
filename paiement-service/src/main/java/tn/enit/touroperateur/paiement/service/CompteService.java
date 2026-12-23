package tn.enit.touroperateur.paiement.service;

import java.math.BigDecimal;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import tn.enit.touroperateur.paiement.entity.Compte;
import tn.enit.touroperateur.paiement.repository.CompteRepository;

@ApplicationScoped
public class CompteService {

    @Inject
    CompteRepository repository;

    public List<Compte> lister() {
        return repository.listAll();
    }

    public Compte trouver(String numero) {
        Compte compte = repository.findByNumero(numero);
        if (compte == null) {
            throw new NotFoundException("Compte introuvable : " + numero);
        }
        return compte;
    }

    @Transactional
    public Compte creer(Compte compte) {
        if (repository.findByNumero(compte.getNumero()) != null) {
            throw new BadRequestException("Ce numero de compte existe deja");
        }
        compte.setId(null);
        repository.persist(compte);
        return compte;
    }

    @Transactional
    public Compte crediter(String numero, BigDecimal montant) {
        verifierMontant(montant);
        Compte compte = trouver(numero);
        compte.setSolde(compte.getSolde().add(montant));
        return compte;
    }

    @Transactional
    public Compte debiter(String numero, BigDecimal montant) {
        verifierMontant(montant);
        Compte compte = trouver(numero);

        if (compte.getSolde().compareTo(montant) < 0) {
            throw new BadRequestException("Solde insuffisant");
        }

        compte.setSolde(compte.getSolde().subtract(montant));
        return compte;
    }

    @Transactional
    public void supprimer(String numero) {
        repository.delete(trouver(numero));
    }

    private void verifierMontant(BigDecimal montant) {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Le montant doit etre strictement positif");
        }
    }
}
