package tn.enit.touroperateur.booking.client;

import io.quarkus.arc.DefaultBean;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

import java.math.BigDecimal;
import java.util.UUID;

/** Simulation : un montant supérieur à 5000 est refusé (plafond dépassé). */
@DefaultBean
@ApplicationScoped
public class StubPaymentClient implements PaymentClient {

    private static final Logger LOG = Logger.getLogger(StubPaymentClient.class);
    private static final BigDecimal LIMIT = new BigDecimal("5000");

    @Override
    public String pay(BigDecimal amount, String idempotencyKey) {
        if (amount.compareTo(LIMIT) > 0) {
            throw new RemoteCallException.Business("Paiement refusé : plafond dépassé (simulation)");
        }
        String id = "stub-pay-" + UUID.randomUUID();
        LOG.infof("[STUB] paiement effectué : %s", id);
        return id;
    }

    @Override
    public void refund(String paymentId) {
        LOG.infof("[STUB] paiement REMBOURSÉ : %s", paymentId);
    }
}