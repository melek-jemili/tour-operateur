package tn.enit.touroperateur.hotel.DTO;

import tn.enit.touroperateur.hotel.entity.ReservationHotel;
import tn.enit.touroperateur.hotel.entity.TypeChambre;

public record ReservationHotelResponse(
        String reference,
        TypeChambre chambre,
        int capacity,
        int nombreChambres) {

    public static ReservationHotelResponse from(ReservationHotel hotel) {
        return new ReservationHotelResponse(
                hotel.getReference(),
                hotel.getTypeChambre(),
                hotel.getCapacity(),
                hotel.getNombreChambres());
    }
}