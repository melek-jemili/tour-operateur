package tn.enit.touroperateur.paiement.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "paiement")
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "paiement_id_generator")
    @SequenceGenerator(
        name = "paiement_id_generator",
        sequenceName = "paiement_seq",
        allocationSize = 1
    )
    private Long id;

    @Column(unique = true, nullable = false, updatable = false)
    private String reference;

    @NotBlank(message = "Le numéro de carte est obligatoire")
    @Pattern(
        regexp = "\\d{13,19}",
        message = "Le numéro de carte doit contenir entre 13 et 19 chiffres"
    )
    private String numeroCarte;

    @NotNull(message = "Le montant est obligatoire")
    @DecimalMin(
        value = "0.0",
        inclusive = false,
        message = "Le montant doit être strictement positif"
    )
    private BigDecimal montant;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getNumeroCarte() {
        return numeroCarte;
    }

    public void setNumeroCarte(String numeroCarte) {
        this.numeroCarte = numeroCarte;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }
}