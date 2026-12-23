# tour-operateur
 
Projet complet : branche `booking` (dossier `booking-service/`).
 
## Groupe
 
| Service | Responsable |
|---|---|
| hotel-service | Melek Jemili |
| vol-service | Malek Ghanmi |
| paiement-service | Maher Ben Aicha |
| hotel-defaillant-service | Beylassen Jendoubi |
 
## Stack technique
 
| Domaine | Technologie |
|---|---|
| Langage, framework | Java 21, Quarkus 3.29.4 |
| API REST | Quarkus REST, Jackson, REST Client |
| Persistance | Hibernate ORM with Panache, PostgreSQL 16 |
| Validation | Hibernate Validator |
| Résilience | SmallRye Fault Tolerance, Scheduler |
| Messagerie | Kafka |
| Observabilité | SmallRye Health, Micrometer (Prometheus) |
| Documentation de l'API | SmallRye OpenAPI, Swagger UI |
| Build, tests | Maven multi-modules, JUnit 5, REST Assured |
| Conteneurisation | Docker Compose (PostgreSQL, Kafka) |
 
## Architecture
 
```
                 Client (Swagger UI)
                                   |
                                   v
                       booking-service :8080  ----->  Kafka (booking-events)
                       orchestrateur (saga)   ----->  booking_db
                                   |
                                 REST
              +--------------------+--------------------+
              v                    v                    v
      hotel-service :8081   vol-service :8082   paiement-service :8083
          hotel_db              vol_db              paiement_db
 
      hotel-defaillant-service :8084  (hotel_defaillant_db, non appelé par booking)
```
 
- Un service = un module Maven, un port et une base ; aucun service ne lit la base d'un autre.
- Une seule instance PostgreSQL héberge les cinq bases.
- Couches : ressource REST, service métier, accès aux données.
 
## Microservices et tables
 
| Service | Table | Colonnes | Référence |
|---|---|---|---|
| booking | bookings | booking_id, status, hotelId, flightId, dateDebut, dateFin, nombreChambres, nombrePersonnes, typeChambre, nombreSieges, compte, amount, hotelReservationId, flightReservationId, paymentId, failureReason, createdAt, updatedAt, version | BOOK-n |
| hotel | hotel_db | hotel_id, reference, chambre, capacity, nombreChambres | HOTEL-n |
| hotel | reservation_db | id, reference, cle, hotel_id, dateDebut, dateFin, nombreChambres, typeChambre | RES-n |
| vol | reservation_vol | id, reference, cle, numeroVol, nombreSieges, date_vol | VOL-n |
| paiement | compte | id, numero, solde | numero |
| paiement | operation | cle, compte, montant, annulee | cle |
| hotel-defaillant | reservation_hotel | id, reference, nomHotel, nombreChambres, typeChambre | HOTEL-n |
 

 
