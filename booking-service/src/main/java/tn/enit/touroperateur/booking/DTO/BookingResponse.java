package tn.enit.touroperateur.booking.DTO;

import tn.enit.touroperateur.booking.entity.Booking;
import tn.enit.touroperateur.booking.entity.BookingStatus;

import java.math.BigDecimal;
import java.time.Instant;

/** Réponse de l'API : volontairement distincte de l'entité (pas de version, pas de détail de schéma). */
public record BookingResponse(
        Long id,
        BookingStatus status,
        String hotelId,
        String flightId,
        BigDecimal amount,
        String hotelReservationId,
        String flightReservationId,
        String paymentId,
        String failureReason,
        Instant createdAt,
        Instant updatedAt) {

    public static BookingResponse from(Booking b) {
        return new BookingResponse(
                b.getId(),
                b.getStatus(),
                b.getHotelId(),
                b.getFlightId(),
                b.getAmount(),
                b.getHotelReservationId(),
                b.getFlightReservationId(),
                b.getPaymentId(),
                b.getFailureReason(),
                b.getCreatedAt(),
                b.getUpdatedAt());
    }
}