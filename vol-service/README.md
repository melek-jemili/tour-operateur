# vol-service
 
Microservice de réservation de vol du projet tour-operateur (voir le README à la racine pour l'architecture globale).
 
## 1. Présentation
 
| | |
|---|---|
| Port | 8082 |
| Base de données | `vol_db` |
| Table | `reservation_vol` |
| Séquence | `vol_seq` (démarre à 100) |
| Entité | `ReservationVol` |
| Attributs métier | `numeroVol`, `nombreSieges` |
| Chemin de base | `/vol` |
| Référence publique | `VOL-100`, `VOL-101`, ... |
| Package racine | `tn.enit.touroperateur.vol` |
 
## 2. Organisation en couches
 
```
src/main/java/tn/enit/touroperateur/vol/
├── entity/        ReservationVol
├── repository/    ReservationVolRepository
├── service/       ReservationVolService
└── resource/      ReservationVolResource
src/test/java/tn/enit/touroperateur/vol/
               ReservationVolResourceTest
```
 
Parcours d'une requête : `resource` puis `service` puis `repository` puis PostgreSQL. Chaque couche n'appelle que celle située juste en dessous.
 
### 2.1 Couche d'accès aux données (packages entity et repository)
 
Rôle : c'est la seule couche qui connaît la base de données.
 
Elle représente : la donnée persistante du service, telle qu'elle est stockée, et les moyens de la lire et de l'écrire.
 
À mettre dans `entity` :
- la classe qui correspond à la table `reservation_vol` ;
- la clé primaire technique, générée par la séquence ;
- la référence publique, unique ;
- les attributs `numeroVol` et `nombreSieges` ;
- les contraintes de validation sur ces attributs (numéro de vol non vide, nombre de sièges supérieur ou égal à 1).
À mettre dans `repository` :
- la classe qui exécute les lectures et écritures (elle s'appuie sur Panache) ;
- les requêtes propres à l'entité, par exemple la recherche par référence ou la liste triée.
À ne pas y mettre : règles métier, gestion des transactions, annotations REST, codes HTTP.
 
Attention : ne redéfinissez pas, avec la même signature, une méthode déjà fournie par Panache (`listAll`, `findById`, `persist`, `delete`...). La méthode s'appellerait elle-même et provoquerait une `StackOverflowError`. Donnez un nom différent aux méthodes personnalisées.
 
### 2.2 Couche métier (package service)
 
Rôle : appliquer les règles du service et coordonner les opérations.
 
Elle représente : la logique du domaine, indépendante du protocole HTTP et du détail du stockage.
 
À y mettre :
- les opérations lister, trouver, créer, modifier, supprimer ;
- la génération de la référence publique à la création (préfixe `VOL-` suivi du numéro de séquence) ;
- la garantie que l'identifiant technique n'est jamais imposé par le client ;
- la protection de la référence contre toute modification ;
- la gestion des transactions sur toutes les opérations d'écriture ;
- la levée d'une erreur lorsqu'une réservation est introuvable.
À ne pas y mettre : requêtes SQL, annotations de chemins et de méthodes HTTP, construction de réponses HTTP.
 
### 2.3 Couche présentation (package resource)
 
Rôle : exposer l'API REST.
 
Elle représente : le contrat visible par les clients du service.
 
À y mettre :
- la déclaration du chemin `/vol` et des endpoints ;
- les types de médias (JSON en entrée et en sortie) ;
- le déclenchement de la validation des corps de requête ;
- le choix des codes de retour (200, 201, 204, 400, 404) ;
- l'en-tête `Location` renvoyé à la création.
À ne pas y mettre : règles métier, accès direct au repository.
 
### 2.4 Tests
 
Les tests d'intégration appellent l'API réelle avec REST Assured. Ils vérifient le cycle complet (création, lecture, modification, suppression), le rejet d'une requête invalide (400) et la réponse pour une référence inconnue (404). Ils utilisent la base du conteneur Docker, qui doit donc être démarrée.
 
## 3. API REST
 
| Opération | Méthode | URL | Succès | Erreurs |
|---|---|---|---|---|
| Lister | GET | /vol | 200 | |
| Afficher | GET | /vol/{reference} | 200 | 404 |
| Créer | POST | /vol | 201 avec Location | 400 |
| Modifier | PUT | /vol/{reference} | 200 | 400, 404 |
| Supprimer | DELETE | /vol/{reference} | 204 | 404 |
 
Exemple de corps JSON : `{"numeroVol": "TU123", "nombreSieges": 150}`
 
Exemple de réponse à la création : `{"reference": "VOL-100", "numeroVol": "TU123", "nombreSieges": 150}`
 
## 4. Exécution du microservice
 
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
cd vol-service
mvn quarkus:dev
```
 
4. Tester l'API : `http://localhost:8082/q/swagger-ui`
5. Lancer les tests : `mvn test`, ou taper `r` dans la console de `quarkus:dev`.
6. Arrêter : `Ctrl+C` pour le service, `docker compose stop` pour la base.
## 5. Base de données
 
Paramètres de connexion :
 
| | |
|---|---|
| Hôte | localhost |
| Port | 5432 |
| Utilisateur | user |
| Mot de passe | azerty |
| Base | vol_db |
| URL JDBC | `jdbc:postgresql://localhost:5432/vol_db` |
 
La table `reservation_vol` et la séquence `vol_seq` sont créées automatiquement par Hibernate au premier démarrage du service.
 
### 5.1 Consulter le contenu avec VS Code
 
1. Installer l'extension Database Client (JDBC) depuis l'onglet Extensions. PostgreSQL est pris en charge directement. Si vous utilisez l'extension compagnon Database Client JDBC, les paramètres ci-dessus sont identiques et l'URL JDBC est celle indiquée dans le tableau.
2. Ouvrir le panneau de l'extension (icône de base de données dans la barre latérale) et créer une nouvelle connexion.
3. Choisir le type PostgreSQL et renseigner : hôte `localhost`, port `5432`, utilisateur `user`, mot de passe `azerty`.
4. Valider avec Connect (ou Save).

 
Les libellés exacts des boutons peuvent varier selon la version de l'extension. Après chaque appel POST, PUT ou DELETE depuis Swagger, rafraîchir la table pour voir le résultat.
 

 
### 5.3 Réinitialiser les données
 
```powershell
docker compose down -v
docker compose up -d
```
 
Cette commande supprime les données de toutes les bases du conteneur.
 
## 6. Dépannage
 
| Symptôme | Cause probable | Action |
|---|---|---|
| La base `vol_db` n'existe pas | Le volume existait avant la création du script d'initialisation | `docker compose down -v` puis `docker compose up -d` |
| Connexion refusée sur le port 5432 | Conteneur arrêté, ou PostgreSQL local en conflit | `docker ps`, arrêter le PostgreSQL local ou changer le mapping de port |
| Maven ne trouve pas `quarkus-bom` | Version Quarkus absente ou erronée dans le POM parent | Renseigner `3.29.4` dans `quarkus.platform.version` |
| Échec au démarrage après modification de l'entité | Le schéma existant ne correspond plus (colonne non nulle ajoutée, type de clé changé) | Réinitialiser les données (5.3) |
| Erreur « GET /vol is declared by » | Deux méthodes pour la même méthode HTTP et le même chemin | Garder une seule méthode par couple méthode et chemin |
| `StackOverflowError` dans le repository | Méthode redéfinie avec la même signature qu'une méthode Panache | Renommer la méthode |
 