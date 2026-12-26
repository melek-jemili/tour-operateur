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
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "compte")
public class Compte {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "compte_id_generator")
    @SequenceGenerator(name = "compte_id_generator", sequenceName = "compte_seq", allocationSize = 1)
    private Long id;

    @NotBlank(message = "Le numero du compte est obligatoire")
    @Column(unique = true, nullable = false, updatable = false)
    private String numero;

    @NotNull(message = "Le solde est obligatoire")
    @DecimalMin(value = "0.0", message = "Le solde ne peut pas etre negatif")
    @Digits(integer = 12, fraction = 2, message = "Le solde doit avoir au plus 2 decimales")
    @Column(nullable = false)
    private BigDecimal solde;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public BigDecimal getSolde() {
        return solde;
    }

    public void setSolde(BigDecimal solde) {
        this.solde = solde;
    }
}
