package tn.enit.touroperateur.booking.client;

import java.math.BigDecimal;

public interface PaymentClient {
    /** Retourne l'identifiant du paiement. */
    String pay(BigDecimal amount, String idempotencyKey);

    void refund(String paymentId);
}