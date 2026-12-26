package tn.enit.touroperateur.paiement.service;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.NotFoundException;
import tn.enit.touroperateur.paiement.dto.PaiementRequest;
import tn.enit.touroperateur.paiement.entity.Compte;
import tn.enit.touroperateur.paiement.entity.Operation;
import tn.enit.touroperateur.paiement.entity.TypeOperation;
import tn.enit.touroperateur.paiement.repository.CompteRepository;
import tn.enit.touroperateur.paiement.repository.OperationRepository;

@ApplicationScoped
public class PaiementService {

    private static final Logger LOG = Logger.getLogger(PaiementService.class);

    @Inject
    CompteRepository comptes;

    @Inject
    OperationRepository operations;

    public Operation trouver(String cle) {
        Operation op = operations.findById(cle);
        if (op == null || !op.estPaiement()) {
            throw new NotFoundException("Paiement introuvable : " + cle);
        }
        return op;
    }

    /** Debite le compte une seule fois par cle, meme si la requete est rejouee. */
    @Transactional
    public void payer(String cle, PaiementRequest req) {
        // Le verrou est pris avant de chercher la cle : deux requetes identiques passent l'une apres l'autre.
        Compte compte = verrouiller(req.compte());

        Operation existante = operations.findById(cle);
        if (existante != null) {
            verifierRejeu(existante, req);
            LOG.infof("Paiement %s deja effectue, aucun nouveau debit", cle);
            return;
        }

        if (compte.getSolde().compareTo(req.montant()) < 0) {
            LOG.warnf("Paiement %s refuse : solde insuffisant", cle);
            throw new ClientErrorException("Solde insuffisant", 409);
        }
        compte.setSolde(compte.getSolde().subtract(req.montant()));
        operations.persistAndFlush(Operation.nouvelle(cle, TypeOperation.PAIEMENT, req.compte(), req.montant()));
        LOG.infof("Paiement %s effectue", cle);
    }

    /** Rembourse au plus une fois. Rejouer l'annulation est sans effet. */
    @Transactional
    public void annuler(String cle) {
        // Le verrou est pris avant de lire "annulee" : deux annulations simultanees ne remboursent qu'une fois.
        Operation op = operations.findById(cle, LockModeType.PESSIMISTIC_WRITE);

        if (op == null) {
            // Annulation arrivee avant le paiement : on la memorise pour refuser le paiement en retard.
            op = Operation.nouvelle(cle, TypeOperation.PAIEMENT, null, null);
            op.annuler();
            operations.persistAndFlush(op);
            LOG.infof("Annulation de %s memorisee avant tout paiement", cle);
            return;
        }
        if (!op.estPaiement()) {
            throw new NotFoundException("Paiement introuvable : " + cle);
        }
        if (op.annulee) {
            return;
        }
        Compte compte = verrouiller(op.compte);
        compte.setSolde(compte.getSolde().add(op.montant));
        op.annuler();
        LOG.infof("Paiement %s annule et rembourse", cle);
    }

    private void verifierRejeu(Operation op, PaiementRequest req) {
        if (op.annulee) {
            throw new ClientErrorException("Paiement annule", 409);
        }
        if (!op.estPaiement() || !op.compte.equals(req.compte()) || op.montant.compareTo(req.montant()) != 0) {
            throw new ClientErrorException("Cette Idempotency-Key a deja ete utilisee pour une autre demande", 422);
        }
    }

    private Compte verrouiller(String numero) {
        Compte compte = comptes.findByNumeroVerrouille(numero);
        if (compte == null) {
            throw new NotFoundException("Compte introuvable : " + numero);
        }
        return compte;
    }
}
