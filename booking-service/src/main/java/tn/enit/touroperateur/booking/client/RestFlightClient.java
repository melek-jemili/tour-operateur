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
public class RestFlightClient implements FlightClient {

    @RestClient
    FlightApi api;

    @Override
    @Timeout(3000)
    @Fallback(fallbackMethod = "reserveIndisponible", skipOn = RemoteCallException.Business.class)
    @Retry(maxRetries = 2, delay = 200, retryOn = {RemoteCallException.Technical.class,
            ProcessingException.class, TimeoutException.class})
    @ExponentialBackoff
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 10000,
            skipOn = RemoteCallException.Business.class)
    @CircuitBreakerName("flight")
    @Bulkhead(10)
    public String reserve(Booking b, String key) {
        return api.create(key, new FlightApi.Req(b.getFlightId(), b.getNombreSieges(), b.getDateDebut())).reference();
    }

    
    String reserveIndisponible(Booking b, String key) {
        throw new RemoteCallException.Technical("Service vol indisponible");
    }

    @Override
    @Timeout(3000)
    @Retry(maxRetries = 2, delay = 300)
    public void cancel(String key) {
        api.cancel(key);
    }
}
