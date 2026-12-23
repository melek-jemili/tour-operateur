package tn.enit.touroperateur.booking.DTO;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;


public record BookingRequest(
        @NotBlank String hotelId,
        @NotBlank String flightId,
        @NotNull @Positive BigDecimal amount,
        @NotNull @FutureOrPresent LocalDate dateDebut,
        @NotNull LocalDate dateFin,
        @NotNull @Min(1) Integer nombreChambres,
        @NotNull @Min(1) Integer nombrePersonnes,
        @NotBlank String typeChambre,
        @NotNull @Min(1) Integer nombreSieges,
        @NotBlank String compte) {
}
