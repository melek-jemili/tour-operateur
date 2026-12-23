package tn.enit.touroperateur.paiement.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.math.BigDecimal;

@Entity
public class Operation extends PanacheEntityBase {
    @Id
    public String cle;
    public String compte;
    public BigDecimal montant;
    public boolean annulee;
}
