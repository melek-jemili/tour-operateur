package tn.enit.touroperateur.booking.client;

public interface HotelClient {
    /** Retourne l'identifiant de réservation. idempotencyKey évite les doublons en cas de retry. */
    String reserve(String hotelId, String idempotencyKey);

    /** Doit être idempotent : annuler une réservation absente ou déjà annulée ne lève pas d'erreur. */
    void cancel(String reservationId);
}