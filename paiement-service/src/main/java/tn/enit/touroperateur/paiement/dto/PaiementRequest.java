package tn.enit.touroperateur.paiement.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PaiementRequest(
        @NotBlank String compte,
        @NotNull @Positive @Digits(integer = 12, fraction = 2) BigDecimal montant) {
}
