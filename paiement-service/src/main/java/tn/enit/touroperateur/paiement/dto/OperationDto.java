package tn.enit.touroperateur.paiement.dto;

import java.math.BigDecimal;
import java.time.Instant;

import tn.enit.touroperateur.paiement.entity.Operation;
import tn.enit.touroperateur.paiement.entity.TypeOperation;

public record OperationDto(String cle, TypeOperation type, String compte, BigDecimal montant,
        Statut statut, Instant dateCreation, Instant dateAnnulation) {

    public enum Statut {
        EFFECTUE, ANNULE
    }

    public static OperationDto de(Operation op) {
        return new OperationDto(op.cle, op.type == null ? TypeOperation.PAIEMENT : op.type, op.compte, op.montant,
                op.annulee ? Statut.ANNULE : Statut.EFFECTUE, op.dateCreation, op.dateAnnulation);
    }
}
