# tour-operateur
 
Projet d'entraînement à l'écriture de web services REST en architecture microservices, avec Java et Quarkus. Il comporte quatre microservices indépendants, chacun avec sa propre table, exposant une API REST de création, modification, affichage et suppression. Il n'y a pas de front : les API sont testées avec Swagger UI.
 
## 1. Stack technique
 
| Domaine | Technologie |
|---|---|
| Langage | Java 21 |
| Framework | Quarkus 3.29.4 |
| API REST | Quarkus REST avec Jackson (JSON) |
| Persistance | Hibernate ORM with Panache (pattern Repository) |
| Base de données | PostgreSQL 16, exécuté dans Docker |
| Validation | Hibernate Validator (Jakarta Bean Validation) |
| Documentation et test manuel de l'API | SmallRye OpenAPI et Swagger UI |
| Build | Maven, projet multi-modules |
| Tests | JUnit 5, REST Assured (`@QuarkusTest`) |
| Conteneurisation | Docker Compose (base de données uniquement) |
| Outils | VS Code (extension Database Client JDBC) |
 
## 2. Architecture
 
```
                 Client (Swagger UI, PowerShell, Postman)
                                |
        +-----------+-----------+-----------+------------------+
        |           |           |           |                  |
  hotel-service  vol-service  paiement-   hotel-defaillant-
     :8081         :8082      service        service
                               :8083          :8084
        |           |           |           |
     hotel_db     vol_db    paiement_db  hotel_defaillant_db
        \___________\___________/___________/
                          |
              un conteneur PostgreSQL (port 5432)
              une base de données par microservice
```
 
Principes appliqués :
 
- Un microservice correspond à un module Maven, à une application Quarkus, à un port et à une base de données.
- Chaque service possède ses données et n'accède jamais à la base d'un autre service.
- À ce stade, les services sont indépendants : aucun n'appelle les autres.
- Chaque service est organisé en trois couches : accès aux données, métier, présentation REST.
- Une seule instance PostgreSQL héberge quatre bases distinctes, créées par un script d'initialisation. Cela garde l'isolation des données tout en limitant le nombre de conteneurs.
## 3. Squelette du projet
 
```
tour-operateur/
├── pom.xml                         POM parent : version Quarkus, plugins, liste des modules
├── docker-compose.yml              Conteneur PostgreSQL
├── docker/postgres/init.sql        Création des quatre bases au premier démarrage
├── README.md
├── hotel-service/
├── vol-service/
├── paiement-service/
└── hotel-defaillant-service/
    ├── pom.xml                     POM du module (dépendances Quarkus)
    ├── README.md
    └── src/
        ├── main/
        │   ├── java/tn/enit/touroperateur/<service>/
        │   │   ├── entity/
        │   │   ├── repository/
        │   │   ├── service/
        │   │   └── resource/
        │   └── resources/application.properties
        └── test/java/tn/enit/touroperateur/<service>/
```
 
Le POM parent importe le BOM de Quarkus pour fixer les versions de toutes les dépendances. Chaque module déclare uniquement les extensions dont il a besoin.
 
## 4. Les microservices
 
| Service | Rôle | Port | Base | Table | Attributs métier | Chemin | Référence |
|---|---|---|---|---|---|---|---|
| hotel-service | Réservation d'hôtel | 8081 | hotel_db | reservation_hotel | nomHotel, nombreChambres, typeChambre | /hotel | HOTEL-100 |
| vol-service | Réservation de vol | 8082 | vol_db | reservation_vol | numeroVol, nombreSieges | /vol | VOL-100 |
| paiement-service | Paiement | 8083 | paiement_db | paiement | numeroCarte, montant | /paiement | PAY-100 |
| hotel-defaillant-service | Version non robuste du service hôtel | 8084 | hotel_defaillant_db | reservation_hotel | identiques à l'hôtel | /hotel | HOTEL-100 |
 
Le quatrième service reprend la structure et le contrat du service hôtel, mais avec des défauts volontaires de robustesse. Il sert à comparer le comportement d'un service bien conçu et d'un service fragile (voir son README).
 
Documentation détaillée de chaque service :
 
- [vol-service](vol-service/README.md)
- [paiement-service](paiement-service/README.md)
- [hotel-defaillant-service](hotel-defaillant-service/README.md)
## 5. Architecture interne : les trois couches
 
Chaque microservice applique la même organisation.
 
```
Requête HTTP
    -> resource     (couche présentation REST)
    -> service      (couche métier)
    -> repository   (couche d'accès aux données)
    -> PostgreSQL
```
 
| Couche | Packages | Responsabilité | Ne contient pas |
|---|---|---|---|
| Accès aux données | entity, repository | Représenter les données persistantes et les lire ou les écrire en base | Règles métier, notions HTTP |
| Métier | service | Appliquer les règles, gérer les transactions, enchaîner les opérations | Détails SQL, annotations REST |
| Présentation | resource | Exposer les endpoints, valider les entrées, choisir les codes HTTP | Règles métier, accès direct à la base |
 
Règle de dépendance : chaque couche n'appelle que celle située juste en dessous. Une `resource` ne parle jamais directement au `repository`, et un `repository` ne connaît ni le `service` ni la `resource`.
 
Cette séparation permet de modifier une couche (par exemple changer une requête, un format de réponse ou une règle) sans toucher aux autres, et de tester chaque niveau isolément.
 
## 6. Conventions communes
 
Ressources et chemins : un nom au singulier ou au pluriel métier, sans verbe, avec les méthodes HTTP pour exprimer l'action.
 
| Opération | Méthode | URL | Succès | Erreurs |
|---|---|---|---|---|
| Lister | GET | /{ressource} | 200 | |
| Afficher | GET | /{ressource}/{reference} | 200 | 404 |
| Créer | POST | /{ressource} | 201 et en-tête Location | 400 |
| Modifier | PUT | /{ressource}/{reference} | 200 | 400, 404 |
| Supprimer | DELETE | /{ressource}/{reference} | 204 | 404 |
 
Identifiants : la clé primaire technique (numérique, issue d'une séquence démarrant à 100) reste interne. L'API expose uniquement une référence lisible et unique, formée d'un préfixe et du numéro de séquence (par exemple HOTEL-100). La référence est calculée à la création et n'est jamais modifiable.
 
Validation : les contraintes sont déclarées sur les attributs des entités et déclenchées dans la couche présentation. Une requête invalide reçoit une réponse 400.
 
Format : JSON en entrée et en sortie.
 
## 7. Base de données
 
- Image : `postgres:16`, conteneur `tour-operateur-postgres`.
- Utilisateur `tour`, mot de passe `tour`, hôte `localhost`, port `5432`.
- Les quatre bases (`hotel_db`, `vol_db`, `paiement_db`, `hotel_defaillant_db`) sont créées par `docker/postgres/init.sql`, exécuté uniquement à la première création du volume.
- Les tables et les séquences sont générées par Hibernate au démarrage de chaque service (`quarkus.hibernate-orm.database.generation=update`).
- Les données sont conservées dans le volume Docker `pgdata`.
## 8. Démarrage rapide
 
Prérequis : JDK 21, Maven 3.9 ou plus, Docker Desktop, VS Code (optionnel).
 
```powershell
cd tour-operateur
docker compose up -d
 
cd hotel-service
mvn quarkus:dev
```
 
Un terminal par service. Les interfaces de test sont disponibles sur `http://localhost:<port>/q/swagger-ui`.
 
Pour tout réinitialiser, y compris les données et les bases :
 
```powershell
docker compose down -v
docker compose up -d
```
 

 