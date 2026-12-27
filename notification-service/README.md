# Service de notification

Service autonome Quarkus (Java 21), port 8085. Aucun service existant ni le POM racine ne sont modifies : utiliser les commandes avec `-f` ci-dessous.

## Fonctionnement

`booking-service` orchestre hotel, vol et paiement et publie sur `booking-events` un JSON comme `{"bookingId":71,"status":"CONFIRMED"}`. Ce service ecoute ce topic et enregistre un message pour CONFIRMED et CANCELLED. Les autres statuts sont ignores. Il couvre les reservations passant par booking ; les appels directs aux services hotel, vol et paiement ne publient pas ces evenements.

Il fournit un historique consultable par API et un message dans les logs. Il ne fait pas d'envoi email ou SMS : les evenements ne contiennent pas de destinataire.

## Demarrer (depuis la racine du projet)

```powershell
docker compose up -d
mvn -f notification-service/pom.xml quarkus:dev
```

Lancer les services existants comme d'habitude et creer une reservation via booking. Ouvrir http://localhost:8085/q/swagger-ui ou :

```powershell
Invoke-RestMethod http://localhost:8085/notifications
Invoke-RestMethod 'http://localhost:8085/notifications?bookingId=71'
Invoke-RestMethod 'http://localhost:8085/notifications?page=0&size=20'
Invoke-RestMethod http://localhost:8085/notifications/1
Invoke-RestMethod http://localhost:8085/q/health
```

Une liste vide signifie qu'aucun resultat final n'a encore ete consomme pour ce filtre. Un identifiant absent retourne 404. La pagination commence a zero (taille de 1 a 100).

## Stockage et Kafka

H2 en mode fichier conserve les notifications apres redemarrage, sans nouvelle base PostgreSQL a creer. Le chemin `./data/notifications` est relatif au dossier depuis lequel Java demarre ; garder le meme dossier de lancement. Les fichiers de donnees ne doivent pas etre commites. Pour une seule instance locale du service.

Le groupe Kafka est `notification-service`. Au premier lancement, il lit les evenements encore conserves par Kafka ; ensuite il reprend sa progression. Une reservation et un statut ne creent qu'une notification, meme si Kafka relivre le message. La transaction termine avant l'acquittement Kafka. Un evenement invalide ou une panne de stockage met le consommateur en echec, visible via health et les logs : corriger la cause avant de redemarrer. Les evenements deja supprimes par la retention Kafka et ceux que booking n'a pas reussi a publier ne peuvent pas etre recuperes par ce service.

Le serveur Kafka est configurable avec `KAFKA_BOOTSTRAP_SERVERS` (defaut localhost:9092).

## Code

- `BookingEvent` : format du message existant.
- `BookingEventConsumer` : reception Kafka et lecture JSON.
- `NotificationService` : texte, verification des doublons, sauvegarde.
- `Notification` : table de stockage.
- `NotificationResource` : consultation REST.

## Tests

```powershell
mvn -f notification-service/pom.xml test
```

Les tests utilisent H2 en memoire sans Kafka. Ils verifient le traitement du JSON existant, les doublons, les deux statuts finaux, les statuts intermediaires et les erreurs REST. Ils ne remplacent pas une verification avec un vrai broker Kafka.

## Branche et push a faire toi-meme

Depuis la racine du projet :

```powershell
git switch -c feature/notification-service
git add notification-service
git commit -m "Ajout du service de notification Kafka"
git push -u origin feature/notification-service
```
