package tn.enit.touroperateur.paiement.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.NotFoundException;
import tn.enit.touroperateur.paiement.entity.Compte;
import tn.enit.touroperateur.paiement.entity.Operation;
import tn.enit.touroperateur.paiement.entity.TypeOperation;
import tn.enit.touroperateur.paiement.repository.CompteRepository;
import tn.enit.touroperateur.paiement.repository.OperationRepository;

@ApplicationScoped
public class CompteService {

    @Inject
    CompteRepository repository;

    @Inject
    OperationRepository operations;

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
            throw new ClientErrorException("Ce numero de compte existe deja", 409);
        }
        compte.setId(null);
        repository.persistAndFlush(compte);
        return compte;
    }

    @Transactional
    public Compte crediter(String numero, BigDecimal montant) {
        verifierMontant(montant);
        Compte compte = verrouiller(numero);
        compte.setSolde(compte.getSolde().add(montant));
        enregistrer(TypeOperation.CREDIT, numero, montant);
        return compte;
    }

    @Transactional
    public Compte debiter(String numero, BigDecimal montant) {
        verifierMontant(montant);
        Compte compte = verrouiller(numero);

        if (compte.getSolde().compareTo(montant) < 0) {
            throw new ClientErrorException("Solde insuffisant", 409);
        }

        compte.setSolde(compte.getSolde().subtract(montant));
        enregistrer(TypeOperation.DEBIT, numero, montant);
        return compte;
    }

    @Transactional
    public void supprimer(String numero) {
        Compte compte = verrouiller(numero);
        // Sans le compte, un paiement encore actif ne pourrait plus etre rembourse.
        if (operations.aDesPaiementsActifs(numero)) {
            throw new ClientErrorException("Ce compte a des paiements actifs", 409);
        }
        repository.delete(compte);
    }

    public List<Operation> historique(String numero) {
        trouver(numero);
        return operations.historique(numero);
    }

    private Compte verrouiller(String numero) {
        Compte compte = repository.findByNumeroVerrouille(numero);
        if (compte == null) {
            throw new NotFoundException("Compte introuvable : " + numero);
        }
        return compte;
    }

    private void enregistrer(TypeOperation type, String numero, BigDecimal montant) {
        operations.persist(Operation.nouvelle(type.name().toLowerCase() + "-" + UUID.randomUUID(), type, numero, montant));
    }

    private void verifierMontant(BigDecimal montant) {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Le montant doit etre strictement positif");
        }
        if (montant.stripTrailingZeros().scale() > 2) {
            throw new BadRequestException("Le montant doit avoir au plus 2 decimales");
        }
    }
}
