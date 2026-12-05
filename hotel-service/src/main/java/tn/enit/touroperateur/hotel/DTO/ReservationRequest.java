package tn.enit.touroperateur.hotel.DTO;

import java.time.LocalDate;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tn.enit.touroperateur.hotel.entity.Hotel;
import tn.enit.touroperateur.hotel.entity.Reservation;
import tn.enit.touroperateur.hotel.entity.TypeChambre;

public record ReservationRequest(

        @NotBlank(message = "Hotel reference required")
        String hotelReference,

        @NotNull(message = "Start date required")
        @FutureOrPresent(message = "Start date cannot be in the past")
        LocalDate dateDebut,

        @NotNull(message = "End date required")
        LocalDate dateFin,

        @NotNull(message = "Number of rooms required")
        @Min(value = 1, message = "Number of rooms must be a positive integer")
        Integer nombreChambres,

        @NotNull(message = "Number of guests required")
        @Min(value = 1, message = "Number of guests must be a positive integer")
        Integer nombrePersonnes,

        @NotNull(message = "Room type required")
        TypeChambre typeChambre) {

    public Reservation toEntity(Hotel hotel) {
        Reservation r = new Reservation();
        r.setHotel(hotel);
        r.setDateDebut(dateDebut);
        r.setDateFin(dateFin);
        r.setNombreChambres(nombreChambres);
        r.setTypeChambre(typeChambre);
        return r;
    }
}