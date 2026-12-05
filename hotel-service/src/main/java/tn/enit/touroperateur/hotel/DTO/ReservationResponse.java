package tn.enit.touroperateur.hotel.DTO;

import java.time.LocalDate;

import tn.enit.touroperateur.hotel.entity.Reservation;
import tn.enit.touroperateur.hotel.entity.TypeChambre;

public record ReservationResponse(
        String reference,
        String hotelReference,
        TypeChambre chambre,
        LocalDate dateDebut,
        LocalDate dateFin,
        int nombreChambres,
        TypeChambre typeChambre) {

    public static ReservationResponse from(Reservation r) {
        return new ReservationResponse(
                r.getReference(),
                r.getHotel().getReference(),
                r.getHotel().getTypeChambre(),
                r.getDateDebut(),
                r.getDateFin(),
                r.getNombreChambres(),
                r.getTypeChambre());
    }
}