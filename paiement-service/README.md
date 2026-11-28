# paiement-service
 
Microservice de paiement du projet tour-operateur (voir le README à la racine pour l'architecture globale).
 
## 1. Présentation
 
| | |
|---|---|
| Port | 8083 |
| Base de données | `paiement_db` |
| Table | `paiement` |
| Séquence | `paiement_seq` (démarre à 100) |
| Entité | `Paiement` |
| Attributs métier | `numeroCarte`, `montant` |
| Chemin de base | `/paiement` |
| Référence publique | `PAY-100`, `PAY-101`, ... |
| Package racine | `tn.enit.touroperateur.paiement` |
 
## 2. Organisation en couches
 
```
src/main/java/tn/enit/touroperateur/paiement/
├── entity/        Paiement
├── repository/    PaiementRepository
├── service/       PaiementService
└── resource/      PaiementResource
src/test/java/tn/enit/touroperateur/paiement/
               PaiementResourceTest
```
 
Parcours d'une requête : `resource` puis `service` puis `repository` puis PostgreSQL. Chaque couche n'appelle que celle située juste en dessous.
 
### 2.1 Couche d'accès aux données (packages entity et repository)
 
Rôle : c'est la seule couche qui connaît la base de données.
 
Elle représente : la donnée persistante du service, telle qu'elle est stockée, et les moyens de la lire et de l'écrire.
 
À mettre dans `entity` :
- la classe qui correspond à la table `paiement` ;
- la clé primaire technique, générée par la séquence ;
- la référence publique, unique ;
- les attributs `numeroCarte` et `montant` ;
- les contraintes de validation : numéro de carte non vide et au format attendu, montant obligatoire et strictement positif.
Le montant est un type décimal exact (`BigDecimal`), jamais un nombre à virgule flottante, pour éviter les erreurs d'arrondi sur l'argent.
 
À mettre dans `repository` :
- la classe qui exécute les lectures et écritures (elle s'appuie sur Panache) ;
- les requêtes propres à l'entité, par exemple la recherche par référence.
À ne pas y mettre : règles métier, gestion des transactions, annotations REST, codes HTTP.
 
Attention : ne redéfinissez pas, avec la même signature, une méthode déjà fournie par Panache (`listAll`, `findById`, `persist`, `delete`...). La méthode s'appellerait elle-même et provoquerait une `StackOverflowError`. Donnez un nom différent aux méthodes personnalisées.
 
### 2.2 Couche métier (package service)
 
Rôle : appliquer les règles du service et coordonner les opérations.
 
Elle représente : la logique du domaine, indépendante du protocole HTTP et du détail du stockage.
 
À y mettre :
- les opérations lister, trouver, créer, modifier, supprimer ;
- la génération de la référence publique à la création (préfixe `PAY-` suivi du numéro de séquence) ;
- la garantie que l'identifiant technique n'est jamais imposé par le client ;
- la protection de la référence contre toute modification ;
- la gestion des transactions sur toutes les opérations d'écriture : un paiement doit être enregistré en entier ou pas du tout ;
- la levée d'une erreur lorsqu'un paiement est introuvable.
À ne pas y mettre : requêtes SQL, annotations de chemins et de méthodes HTTP, construction de réponses HTTP.
 
### 2.3 Couche présentation (package resource)
 
Rôle : exposer l'API REST.
 
Elle représente : le contrat visible par les clients du service.
 
À y mettre :
- la déclaration du chemin `/paiement` et des endpoints ;
- les types de médias (JSON en entrée et en sortie) ;
- le déclenchement de la validation des corps de requête ;
- le choix des codes de retour (200, 201, 204, 400, 404) ;
- l'en-tête `Location` renvoyé à la création.
À ne pas y mettre : règles métier, accès direct au repository.
 
### 2.4 Tests
 
Les tests d'intégration appellent l'API réelle avec REST Assured. Ils vérifient le cycle complet (création, lecture, modification, suppression), le rejet d'une requête invalide (montant négatif ou nul, numéro de carte vide : 400) et la réponse pour une référence inconnue (404). Ils utilisent la base du conteneur Docker, qui doit donc être démarrée.
 
## 3. API REST
 
| Opération | Méthode | URL | Succès | Erreurs |
|---|---|---|---|---|
| Lister | GET | /paiement | 200 | |
| Afficher | GET | /paiement/{reference} | 200 | 404 |
| Créer | POST | /paiement | 201 avec Location | 400 |
| Modifier | PUT | /paiement/{reference} | 200 | 400, 404 |
| Supprimer | DELETE | /paiement/{reference} | 204 | 404 |
 
Exemple de corps JSON : `{"numeroCarte": "4111111111111111", "montant": 250.00}`
 
Exemple de réponse à la création : `{"reference": "PAY-100", "numeroCarte": "4111111111111111", "montant": 250.00}`
 
Remarque de sécurité : dans cet exercice, le numéro de carte est stocké et renvoyé en clair. Dans un vrai système de paiement, on ne conserve jamais un numéro de carte complet et on ne renvoie que les derniers chiffres.
 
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
cd paiement-service
mvn quarkus:dev
```
 
4. Tester l'API : `http://localhost:8083/q/swagger-ui`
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
| Base | paiement_db |
| URL JDBC | `jdbc:postgresql://localhost:5432/paiement_db` |
 
La table `paiement` et la séquence `paiement_seq` sont créées automatiquement par Hibernate au premier démarrage du service.
 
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

 

 