package tn.enit.touroperateur.hotel.DTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import tn.enit.touroperateur.hotel.entity.ReservationHotel;
import tn.enit.touroperateur.hotel.entity.TypeChambre;

public record ReservationHotelRequest(

        @NotNull(message = "Room type required")
        TypeChambre chambre,

        @NotNull(message = "Capacity required")
        @Min(value = 1, message = "capacity must be a positive integer")
        Integer capacity,

        @NotNull(message = "Number of rooms required")
        @Min(value = 1, message = "Number of rooms must be a positive integer")
        Integer nombreChambres) {

    public ReservationHotel toEntity() {
        ReservationHotel hotel = new ReservationHotel();
        hotel.setTypeChambre(chambre);
        hotel.setCapacity(capacity);
        hotel.setNombreChambres(nombreChambres);
        return hotel;
    }
}