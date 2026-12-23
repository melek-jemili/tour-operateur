# hotel-defaillant-service
 
Version volontairement non robuste du service de réservation d'hôtel du projet tour-operateur (voir le README à la racine pour l'architecture globale).
 
## 1. Objectif de ce service
 
Ce service reprend la structure, le modèle de données et le contrat d'API de `hotel-service`, mais des défauts de robustesse y sont introduits volontairement. Il sert à observer concrètement les conséquences d'un service mal protégé et à les comparer avec le comportement du service de référence. Il ne doit jamais servir de modèle pour du code réel.
 
Règle de travail : `hotel-service` fournit le comportement attendu. Chaque écart constaté ici est un défaut, et chaque défaut est documenté dans la section 3.
 
## 2. Présentation
 
| | |
|---|---|
| Port | 8084 |
| Base de données | `hotel_defaillant_db` |
| Table | `reservation_hotel` |
| Séquence | `hotel_seq` (démarre à 100) |
| Entité | `ReservationHotel` |
| Attributs métier | `nomHotel`, `nombreChambres`, `typeChambre` |
| Chemin de base | `/hotel` |
| Référence publique | `HOTEL-100`, `HOTEL-101`, ... |
| Package racine | `tn.enit.touroperateur.hoteldefaillant` |
 
La base est distincte de celle du service hôtel : les deux services peuvent tourner en même temps sans partager de données.
 
## 3. Défauts volontaires
 
### 3.1 Catégories de défauts visées
 
| Couche | Défauts pouvant être introduits |
|---|---|
| Accès aux données | Absence de contraintes de validation sur les attributs ; référence non unique |
| Métier | Écritures sans transaction ; modification qui écrase des champs par `null` quand le client les omet ; erreur non gérée quand la réservation est absente ; identifiant imposé par le client accepté |
| Présentation | Validation du corps de requête non déclenchée ; mauvais codes HTTP (200 au lieu de 201 à la création, 200 au lieu de 404 pour une référence inconnue, 500 au lieu de 400) |
 
### 3.2 Défauts effectivement introduits
 
À compléter à chaque défaut ajouté. Un défaut est documenté avec le test qui le met en évidence : ce test réussit sur `hotel-service` et échoue sur ce service.
 
| N° | Couche | Défaut introduit | Comportement observé ici | Comportement attendu (hotel-service) | Test qui le révèle |
|---|---|---|---|---|---|
| 1 | Présentation (`resource`) | La création renvoie `200 OK` sans en-tête `Location` au lieu de `201 Created` | `POST /hotel` répond 200, aucun en-tête `Location` | `POST /hotel` répond 201 avec `Location` | `creationRetourne201EtEnteteLocation` |
| 2 | Accès aux données (`entity`) | Aucune contrainte de validation sur `nomHotel`, `nombreChambres` et `typeChambre` | Un corps incomplet (`nomHotel` absent, 0 chambre) est accepté et persisté | Le corps est rejeté avec 400 | `requeteInvalideRetourne400` |
| 3 | Métier (`service`) | `find` renvoie `null` au lieu de lever une erreur quand la référence est inconnue | `GET /hotel/HOTEL-999999` répond 204 ; `DELETE` d'une référence inconnue provoque une erreur 500 | Une référence inconnue répond 404 | `referenceInconnueRetourne404`, `suppressionReferenceInconnueRetourne404` |
| 4 | Métier (`service`) | La modification écrase par `null` les champs omis par le client | Un `PUT` partiel met `nomHotel` et `typeChambre` à `null` | Les champs omis sont conservés | `modificationPartielleNeDetruitPasLesChamps` |

Les tests encodent le comportement attendu du contrat (celui de `hotel-service`). Les tests cités dans le tableau échouent ici : leur échec est la preuve du défaut correspondant. Les autres tests (référence générée, liste, affichage, type de chambre inconnu, modification complète, suppression) passent sur ce service.
 
## 4. Organisation en couches
 
```
src/main/java/tn/enit/touroperateur/hoteldefaillant/
├── entity/        ReservationHotel
├── repository/    ReservationHotelRepository
├── service/       ReservationHotelService
└── resource/      ReservationHotelResource
src/test/java/tn/enit/touroperateur/hoteldefaillant/
               ReservationHotelResourceTest
```
 
Parcours d'une requête : `resource` puis `service` puis `repository` puis PostgreSQL.
 
Pour chaque couche, la description ci-dessous correspond au rôle d'une couche bien conçue, c'est-à-dire à ce que fait `hotel-service`. Ce service s'en écarte uniquement aux endroits listés en 3.2.
 
### 4.1 Couche d'accès aux données (packages entity et repository)
 
Rôle : c'est la seule couche qui connaît la base de données.
 
Elle représente : la donnée persistante du service, telle qu'elle est stockée, et les moyens de la lire et de l'écrire.
 
Dans une version robuste, `entity` contient :
- la classe qui correspond à la table `reservation_hotel` ;
- la clé primaire technique générée par la séquence, et la référence publique unique ;
- les attributs `nomHotel`, `nombreChambres` et `typeChambre` (une énumération stockée sous forme de texte) ;
- les contraintes de validation sur ces attributs.
Dans une version robuste, `repository` contient :
- la classe qui exécute les lectures et écritures (elle s'appuie sur Panache) ;
- les requêtes propres à l'entité, comme la recherche par référence.
À ne pas y mettre : règles métier, transactions, annotations REST, codes HTTP.
 
Attention : ne redéfinissez pas, avec la même signature, une méthode déjà fournie par Panache (`listAll`, `findById`, `persist`, `delete`...). La méthode s'appellerait elle-même et provoquerait une `StackOverflowError`.
 
### 4.2 Couche métier (package service)
 
Rôle : appliquer les règles du service et coordonner les opérations.
 
Elle représente : la logique du domaine, indépendante du protocole HTTP et du détail du stockage.
 
Dans une version robuste, elle contient :
- les opérations lister, trouver, créer, modifier, supprimer ;
- la génération de la référence à la création ;
- le refus d'un identifiant imposé par le client et la protection de la référence ;
- la gestion des transactions sur les écritures ;
- la levée d'une erreur lorsque la réservation est introuvable.
À ne pas y mettre : requêtes SQL, annotations de chemins et de méthodes HTTP, construction de réponses HTTP.
 
### 4.3 Couche présentation (package resource)
 
Rôle : exposer l'API REST.
 
Elle représente : le contrat visible par les clients du service.
 
Dans une version robuste, elle contient :
- la déclaration du chemin `/hotel` et des endpoints ;
- les types de médias JSON ;
- le déclenchement de la validation des corps de requête ;
- le choix des codes de retour (200, 201, 204, 400, 404) et de l'en-tête `Location`.
À ne pas y mettre : règles métier, accès direct au repository.
 
### 4.4 Tests
 
Les tests d'intégration appellent l'API réelle avec REST Assured. Les mêmes scénarios que dans `hotel-service` sont repris : cycle complet, requête invalide (400), type de chambre inconnu (400), référence inconnue (404). Sur ce service, certains de ces tests doivent échouer, et leur échec est la preuve du défaut correspondant. Ils utilisent la base du conteneur Docker, qui doit donc être démarrée.
 
## 5. API REST (contrat de référence)
 
Le contrat nominal est celui de `hotel-service`. Il sert de référence pour mesurer les écarts.
 
| Opération | Méthode | URL | Succès | Erreurs |
|---|---|---|---|---|
| Lister | GET | /hotel | 200 | |
| Afficher | GET | /hotel/{reference} | 200 | 404 |
| Créer | POST | /hotel | 201 avec Location | 400 |
| Modifier | PUT | /hotel/{reference} | 200 | 400, 404 |
| Supprimer | DELETE | /hotel/{reference} | 204 | 404 |
 
Exemple de corps JSON : `{"nomHotel": "Hotel Carthage", "nombreChambres": 10, "typeChambre": "DOUBLE"}`
 
Valeurs de `typeChambre` : `SIMPLE`, `DOUBLE`, `SUITE`.
 
## 6. Exécution du microservice
 
Prérequis : JDK 21, Maven 3.9 ou plus, Docker Desktop.
 
1. Démarrer PostgreSQL depuis la racine du projet :
```powershell
cd tour-operateur
docker compose up -d
docker ps
```
   Le conteneur `tour-operateur-postgres` doit apparaître.
 
2. Vérifier que la propriété `quarkus.platform.version` du `pom.xml` parent est renseignée (valeur `3.29.4`).
3. Lancer le service en mode développement (rechargement à chaud) :
```powershell
cd hotel-defaillant-service
mvn quarkus:dev
```
 
4. Tester l'API : `http://localhost:8084/q/swagger-ui`
5. Lancer les tests : `mvn test`, ou taper `r` dans la console de `quarkus:dev`.
6. Arrêter : `Ctrl+C` pour le service, `docker compose stop` pour la base.
Pour comparer les deux services, lancer `hotel-service` (port 8081) et celui-ci (port 8084) dans deux terminaux, puis envoyer les mêmes requêtes aux deux.
 
## 7. Base de données
 
Paramètres de connexion :
 
| | |
|---|---|
| Hôte | localhost |
| Port | 5432 |
| Utilisateur | user |
| Mot de passe | azerty |
| Base | hotel_defaillant_db |
| URL JDBC | `jdbc:postgresql://localhost:5432/hotel_defaillant_db` |
 
La table `reservation_hotel` et la séquence `hotel_seq` sont créées automatiquement par Hibernate au premier démarrage du service. Elles existent aussi dans `hotel_db`, mais ce sont des tables distinctes, dans une base distincte.
 
### 7.1 Consulter le contenu avec VS Code
 
1. Installer l'extension Database Client (auteur Weijan Chen) depuis l'onglet Extensions. PostgreSQL est pris en charge directement. Si vous utilisez l'extension compagnon Database Client JDBC, les paramètres ci-dessus sont identiques et l'URL JDBC est celle indiquée dans le tableau.
2. Ouvrir le panneau de l'extension (icône de base de données dans la barre latérale) et créer une nouvelle connexion.
3. Choisir le type PostgreSQL et renseigner : hôte `localhost`, port `5432`, utilisateur `user`, mot de passe `azerty`.
4. Valider avec Connect (ou Save).

 
Les libellés exacts des boutons peuvent varier selon la version de l'extension. Après chaque appel POST, PUT ou DELETE depuis Swagger, rafraîchir la table. Sur ce service, la vérification en base est particulièrement utile : elle permet de constater les effets des défauts (données incohérentes, champs écrasés, écritures partielles).
 
### 7.2 Alternative en ligne de commande
 
```powershell
docker exec -it tour-operateur-postgres psql -U tour -d hotel_defaillant_db -c "SELECT * FROM reservation_hotel;"
```
 
### 7.3 Réinitialiser les données
 
```powershell
docker compose down -v
docker compose up -d
```
 
Cette commande supprime les données de toutes les bases du conteneur.
 
## 8. Dépannage
 
| Symptôme | Cause probable | Action |
|---|---|---|
| La base `hotel_defaillant_db` n'existe pas | Le volume existait avant la création du script d'initialisation | `docker compose down -v` puis `docker compose up -d` |
| Connexion refusée sur le port 5432 | Conteneur arrêté, ou PostgreSQL local en conflit | `docker ps`, arrêter le PostgreSQL local ou changer le mapping de port |
| Port 8084 déjà utilisé | Une autre instance du service tourne | Fermer l'instance en cours |
| Maven ne trouve pas `quarkus-bom` | Version Quarkus absente ou erronée dans le POM parent | Renseigner `3.29.4` dans `quarkus.platform.version` |
| Échec au démarrage après modification de l'entité | Le schéma existant ne correspond plus | Réinitialiser les données (7.3) |
| `StackOverflowError` dans le repository | Méthode redéfinie avec la même signature qu'une méthode Panache | Renommer la méthode |
 