package tn.enit.touroperateur.hotel.DTO;

import tn.enit.touroperateur.hotel.entity.Hotel;
import tn.enit.touroperateur.hotel.entity.TypeChambre;

public record HotelResponse(
        String reference,
        TypeChambre chambre,
        int capacity,
        int nombreChambres) {

    public static HotelResponse from(Hotel hotel) {
        return new HotelResponse(
                hotel.getReference(),
                hotel.getTypeChambre(),
                hotel.getCapacity(),
                hotel.getNombreChambres());
    }
}