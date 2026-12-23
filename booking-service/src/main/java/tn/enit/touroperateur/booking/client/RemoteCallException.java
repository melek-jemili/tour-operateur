package tn.enit.touroperateur.booking.client;

/**
 * Échec d'un appel à un service en aval.
 * Business  : refus métier (plus de place, carte refusée) -> inutile de réessayer.
 * Technical : panne (timeout, 5xx, circuit ouvert)         -> politique à définir avec Dev 3.
 */
public abstract class RemoteCallException extends RuntimeException {

    protected RemoteCallException(String message) {
        super(message);
    }

    protected RemoteCallException(String message, Throwable cause) {
        super(message, cause);
    }

    public static class Business extends RemoteCallException {
        public Business(String message) {
            super(message);
        }
    }

    public static class Technical extends RemoteCallException {
        public Technical(String message) {
            super(message);
        }

        public Technical(String message, Throwable cause) {
            super(message, cause);
        }
    }
}