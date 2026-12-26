package tn.enit.touroperateur.paiement.entity;

import java.math.BigDecimal;
import java.time.Instant;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

/**
 * Trace d'un mouvement sur un compte.
 *
 * Les colonnes type, dateCreation et dateAnnulation sont nullables : les lignes
 * creees avant leur ajout n'ont pas de valeur (un type absent vaut PAIEMENT).
 */
@Entity
public class Operation extends PanacheEntityBase {
    @Id
    public String cle;

    @Enumerated(EnumType.STRING)
    public TypeOperation type;

    /** Null si l'annulation est arrivee avant le paiement. */
    public String compte;
    public BigDecimal montant;
    public boolean annulee;
    public Instant dateCreation;
    public Instant dateAnnulation;

    public static Operation nouvelle(String cle, TypeOperation type, String compte, BigDecimal montant) {
        Operation op = new Operation();
        op.cle = cle;
        op.type = type;
        op.compte = compte;
        op.montant = montant;
        op.dateCreation = Instant.now();
        return op;
    }

    public boolean estPaiement() {
        return type == null || type == TypeOperation.PAIEMENT;
    }

    public void annuler() {
        annulee = true;
        dateAnnulation = Instant.now();
    }
}
