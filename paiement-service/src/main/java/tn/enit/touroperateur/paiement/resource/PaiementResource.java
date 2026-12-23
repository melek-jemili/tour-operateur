package tn.enit.touroperateur.paiement.resource;

import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import jakarta.ws.rs.*;
import tn.enit.touroperateur.paiement.entity.Compte;
import tn.enit.touroperateur.paiement.entity.Operation;
import tn.enit.touroperateur.paiement.repository.CompteRepository;
import java.math.BigDecimal;

@Path("/paiements")
public class PaiementResource {
    @Inject
    CompteRepository comptes;

    public record Req(@NotBlank String compte, @NotNull @Positive BigDecimal montant) {}

    @POST
    @Transactional
    public void payer(@HeaderParam("Idempotency-Key") @NotBlank String cle, @Valid @NotNull Req req) {
        Compte c = verrouiller(req.compte());
        Operation op = Operation.findById(cle);
        if (op != null) {
            if (op.annulee) throw new ClientErrorException("Paiement annulé", 409);
            return; // déjà débité
        }
        if (c.getSolde().compareTo(req.montant()) < 0) throw new ClientErrorException("Solde insuffisant", 409);
        c.setSolde(c.getSolde().subtract(req.montant()));
        op = new Operation();
        op.cle = cle;
        op.compte = req.compte();
        op.montant = req.montant();
        op.persist();
    }

    @DELETE
    @Path("/{cle}")
    @Transactional
    public void annuler(@PathParam("cle") String cle) {
        Operation op = Operation.findById(cle);
        if (op == null) { 
            op = new Operation();
            op.cle = cle;
            op.annulee = true;
            op.persist();
        } else if (!op.annulee) {
            Compte c = verrouiller(op.compte);
            c.setSolde(c.getSolde().add(op.montant));
            op.annulee = true;
        }
    }

    private Compte verrouiller(String numero) {
        Compte c = comptes.find("numero", numero).withLock(LockModeType.PESSIMISTIC_WRITE).firstResult();
        if (c == null) throw new NotFoundException("Compte introuvable");
        return c;
    }
}
