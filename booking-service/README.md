# booking-service (port 8080)

Saga orchestrée : hôtel, vol, paiement ; compensation en ordre inverse, par clé d'idempotence.

- `POST /bookings`, `GET /bookings/{id}`, `GET /offers`
- `/q/health`, `/q/metrics` (circuits), `/q/swagger-ui`
- Résilience : timeout 3 s, retry avec backoff (sauf paiement), circuit breaker, bulkhead
- Événements Kafka : topic `booking-events`

## Lancer
    docker compose up -d
    mvn -pl hotel-service quarkus:dev     (un terminal par service : vol, paiement, booking)

## Tester
    .\test-booking.ps1
Panne : arrêter vol-service, réserver (202, COMPENSATING), relancer : CANCELLED en 30 s environ.
