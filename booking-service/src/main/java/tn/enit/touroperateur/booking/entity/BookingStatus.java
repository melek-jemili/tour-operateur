package tn.enit.touroperateur.booking.entity;

import java.util.Map;
import java.util.Set;

public enum BookingStatus {
    PENDING, HOTEL_RESERVED, FLIGHT_RESERVED, PAID, CONFIRMED, COMPENSATING, CANCELLED;

    // Table des transitions autorisées : toute autre transition est refusée.
    private static final Map<BookingStatus, Set<BookingStatus>> ALLOWED = Map.of(
            PENDING, Set.of(HOTEL_RESERVED, COMPENSATING),
            HOTEL_RESERVED, Set.of(FLIGHT_RESERVED, COMPENSATING),
            FLIGHT_RESERVED, Set.of(PAID, COMPENSATING),
            PAID, Set.of(CONFIRMED, COMPENSATING),
            COMPENSATING, Set.of(CANCELLED),
            CONFIRMED, Set.of(),
            CANCELLED, Set.of());

    public boolean canGoTo(BookingStatus next) {
        return ALLOWED.get(this).contains(next);
    }

    public boolean isTerminal() {
        return this == CONFIRMED || this == CANCELLED;
    }
}