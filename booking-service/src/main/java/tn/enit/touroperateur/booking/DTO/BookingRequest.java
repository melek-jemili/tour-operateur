package tn.enit.touroperateur.booking.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** Corps de POST /bookings. */
public record BookingRequest(
        @NotBlank(message = "Hotel id required") String hotelId,
        @NotBlank(message = "Flight id required") String flightId,
        @NotNull(message = "Amount required")
        @Positive(message = "Amount must be positive") BigDecimal amount) {
}