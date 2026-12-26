package tn.enit.touroperateur.paiement.repository;

import java.util.List;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import tn.enit.touroperateur.paiement.entity.Operation;
import tn.enit.touroperateur.paiement.entity.TypeOperation;

@ApplicationScoped
public class OperationRepository implements PanacheRepositoryBase<Operation, String> {

    public List<Operation> historique(String compte) {
        return list("compte", Sort.descending("dateCreation"), compte);
    }

    public boolean aDesPaiementsActifs(String compte) {
        return count("compte = ?1 and annulee = false and (type is null or type = ?2)",
                compte, TypeOperation.PAIEMENT) > 0;
    }
}
