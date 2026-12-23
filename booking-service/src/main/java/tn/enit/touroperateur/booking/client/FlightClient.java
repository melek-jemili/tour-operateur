package tn.enit.touroperateur.booking.client;

public interface FlightClient {
    String reserve(String flightId, String idempotencyKey);

    void cancel(String reservationId);
}