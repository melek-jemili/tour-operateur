package tn.enit.touroperateur.booking.DTO;

import tn.enit.touroperateur.booking.entity.Booking;
import tn.enit.touroperateur.booking.entity.BookingStatus;

import java.math.BigDecimal;
import java.time.Instant;


public record BookingResponse(
        Long id,
        String reference,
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
                "BOOK-" + b.getId(),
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