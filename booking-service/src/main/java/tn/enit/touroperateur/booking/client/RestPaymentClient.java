package tn.enit.touroperateur.booking.client;

import io.smallrye.faulttolerance.api.CircuitBreakerName;
import io.smallrye.faulttolerance.api.ExponentialBackoff;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.ProcessingException;
import org.eclipse.microprofile.faulttolerance.*;
import org.eclipse.microprofile.faulttolerance.exceptions.TimeoutException;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import tn.enit.touroperateur.booking.entity.Booking;

@ApplicationScoped
public class RestPaymentClient implements PaymentClient {

    @RestClient
    PaymentApi api;

    @Override
    @Timeout(3000)
    @Fallback(fallbackMethod = "payIndisponible", skipOn = RemoteCallException.Business.class)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 10000,
            skipOn = RemoteCallException.Business.class)
    @CircuitBreakerName("payment")
    @Bulkhead(10)
    public String pay(Booking b, String key) {
        api.pay(key, new PaymentApi.Req(b.getCompte(), b.getAmount()));
        return key;
    }

    
    String payIndisponible(Booking b, String key) {
        throw new RemoteCallException.Technical("Service paiement indisponible");
    }

    @Override
    @Timeout(3000)
    @Retry(maxRetries = 2, delay = 300)
    public void cancel(String key) {
        api.cancel(key);
    }
}
