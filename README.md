# tour-operateur

Réservation de voyage en microservices REST (Java 21, Quarkus 3.29.4, PostgreSQL 16, Kafka). Chaque service a sa propre base.

## Microservices

| Service | Port | Base | Tables (attributs métier) | Référence |
|---|---|---|---|---|
| booking-service | 8080 | booking_db | bookings (statut, montant, identifiants des réservations, motif d'échec) | BOOK-n |
| hotel-service | 8081 | hotel_db | hotel_db (chambre, capacity, nombreChambres), reservation_db (dates, nombreChambres, typeChambre) | HOTEL-n, RES-n |
| vol-service | 8082 | vol_db | reservation_vol (numeroVol, nombreSieges, dateVol) | VOL-n |
| paiement-service | 8083 | paiement_db | compte (numero, solde), operation (cle, compte, montant, annulee) | clé d'idempotence |
| hotel-defaillant-service | 8084 | hotel_defaillant_db | reservation_hotel (nomHotel, nombreChambres, typeChambre) | HOTEL-n |

Chaque service est organisé en couches : ressource REST, service métier, accès aux données. `hotel-defaillant-service` est une version volontairement non robuste du service hôtel ; `booking` ne l'appelle pas.

Les références sont générées par le serveur à partir de la séquence. `BOOK-n` est calculée dans la réponse : l'URL utilise l'id numérique (`/bookings/11`).

## Booking : orchestration

| Endpoint | Rôle |
|---|---|
| `POST /bookings` | lance la saga |
| `GET /bookings/{id}` | état d'une réservation |
| `GET /offers` | hôtels et réservations de vol, appelés en parallèle |

`booking` appelle les services avec des interfaces REST Client. L'état final est publié sur le topic Kafka `booking-events`.

## Saga et compensation

    PENDING -> HOTEL_RESERVED -> FLIGHT_RESERVED -> PAID -> CONFIRMED
    en cas d'échec : COMPENSATING -> CANCELLED

- L'état est enregistré en base après chaque étape.
- En cas d'échec, les étapes sont annulées en ordre inverse : paiement, vol, hôtel.
- Chaque appel porte une clé d'idempotence (`booking-11-hotel`) : pas de double réservation, et annulation possible même si la réponse s'est perdue.
- Une compensation incomplète est retentée toutes les 30 s ; les sagas interrompues sont compensées au redémarrage.

## Résilience (réservation et paiement)

| Mécanisme | Réglage |
|---|---|
| Timeout | 3 s |
| Retry avec backoff exponentiel | 2 nouvelles tentatives ; aucune sur le paiement |
| Circuit breaker | ouvert 10 s à partir de 50 % d'échecs sur 4 appels |
| Bulkhead | 10 appels simultanés |
| Fallback | « service indisponible », puis compensation |

Les refus métier (4xx) ne déclenchent ni retry, ni fallback, ni ouverture du circuit. Suivi : `/q/health` et `/q/metrics` sur `booking`.

## Lancement

    docker compose up -d
    mvn -pl <service> quarkus:dev     # un terminal par service

Si le volume PostgreSQL existait avant l'ajout de `booking`, créer la base `booking_db` à la main. Test de bout en bout : `.\test-booking.ps1`.
