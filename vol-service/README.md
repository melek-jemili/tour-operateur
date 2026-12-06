# Microservice de réservation d'avion

Ce service permet de créer, lister, afficher, modifier et supprimer des réservations de vol. Il utilise Java 21, Quarkus et PostgreSQL, comme le reste du projet. Il n'y a pas de front.

## Les données

Une seule table : `reservation_vol`, dans la base `vol_db`.

| Champ | Rôle |
|---|---|
| `id` | Identifiant technique généré par la séquence `vol_seq`, à partir de 100. Caché dans le JSON. |
| `reference` | Référence générée par le service : `VOL-100`, `VOL-101`, etc. Le client ne peut pas la choisir ni la modifier. |
| `numeroVol` | Numéro de vol obligatoire, non vide, de 255 caractères maximum. Exemple : `TU123`. |
| `nombreSieges` | Nombre de sièges réservés, obligatoire et supérieur ou égal à 1. |
| `dateVol` | Date du vol, sans heure, au format `AAAA-MM-JJ`. Exemple : `2026-12-20`. Facultative pour rester compatible avec les réservations existantes. |

Chaque ligne représente une réservation. Plusieurs réservations peuvent avoir le même numéro de vol. Le service ne gère pas la capacité totale d'un avion.

## Les quatre classes à comprendre

Les classes sont dans `src/main/java/tn/enit/touroperateur/vol/`.

| Fichier | Explication simple |
|---|---|
| `entity/ReservationVol.java` | Représente une ligne de la table et les contraintes sur les champs. Les getters lisent les valeurs ; les setters les modifient. |
| `repository/ReservationVolRepository.java` | Accède à PostgreSQL. Panache fournit déjà `persist`, `listAll` et `delete`. On ajoute seulement la recherche par référence. |
| `service/ReservationVolService.java` | Effectue les opérations et génère la référence. Renvoie une erreur si la réservation est introuvable. |
| `resource/ReservationVolResource.java` | Reçoit les requêtes HTTP, valide le JSON et appelle le service. |

Parcours d'une requête : **Resource → Service → Repository → PostgreSQL**.

Les annotations principales :

- `@Entity` et `@Table` : associent la classe à une table.
- `@Id`, `@GeneratedValue` et `@SequenceGenerator` : génèrent l'identifiant interne.
- `@ApplicationScoped` et `@Inject` : permettent à Quarkus de créer et fournir les objets nécessaires.
- `@Transactional` : encadre une écriture en base. Lors d'une modification, Hibernate enregistre les changements à la fin de la transaction.
- `@Path`, `@GET`, `@POST`, `@PUT`, `@DELETE` : définissent les routes HTTP.
- `@Valid` : vérifie les contraintes des champs avant d'appeler le service. `@NotNull` sur le paramètre refuse également un corps JSON `null`.
- `@JsonIgnore` : cache l'identifiant interne. `@JsonProperty(READ_ONLY)` réserve la référence à la lecture dans le JSON.

## Démarrer

Prérequis : JDK 21, Maven 3.9 ou plus et Docker Desktop démarré.

Depuis la racine `tour-operateur` :

```powershell
docker compose up -d
cd vol-service
mvn quarkus:dev
```

Le service écoute sur `http://localhost:8082`.

Ouvrir **http://localhost:8082/q/swagger-ui** pour tester les routes. Déplier une opération, cliquer sur « Try it out », renseigner les champs puis cliquer sur « Execute ».

La configuration est dans `src/main/resources/application.properties` : base `vol_db`, utilisateur `user`, mot de passe `azerty`, URL `jdbc:postgresql://localhost:5432/vol_db`. Hibernate crée la table et la séquence au démarrage.

Après l'ajout de `dateVol`, redémarrer le service : la configuration `database.generation=update` permet à Hibernate d'ajouter la colonne `date_vol` de type SQL `DATE` à la table `reservation_vol`. Les réservations existantes sont conservées, avec une date vide (`NULL`) jusqu'à leur modification. Aucune réinitialisation de la base n'est nécessaire.

Si `vol_db` manque sur une installation existante, se connecter à PostgreSQL avec un client et exécuter `CREATE DATABASE vol_db;` uniquement si cette base n'existe pas encore.

## Tester les opérations

| Action | Méthode et URL | Résultat attendu |
|---|---|---|
| Créer | `POST /vol` | `201`, réservation créée et en-tête `Location` pour la retrouver |
| Lister | `GET /vol` | `200`, liste des réservations triée par identifiant |
| Afficher | `GET /vol/{reference}` | `200`, ou `404` si la référence n'existe pas |
| Modifier | `PUT /vol/{reference}` | `200`, ou `404` si la référence n'existe pas |
| Supprimer | `DELETE /vol/{reference}` | `204` sans corps, ou `404` si la référence n'existe pas |

Exemple de JSON à envoyer avec `POST /vol` :

```json
{
  "numeroVol": "TU123",
  "nombreSieges": 2,
  "dateVol": "2026-12-20"
}
```

Exemple de réponse sur une base neuve :

```json
{
  "reference": "VOL-100",
  "numeroVol": "TU123",
  "nombreSieges": 2,
  "dateVol": "2026-12-20"
}
```

Utiliser la référence réellement renvoyée pour les autres opérations. Les numéros de séquence peuvent avoir des trous.

Pour modifier, envoyer par exemple `{"numeroVol":"TU456","nombreSieges":3,"dateVol":"2026-12-22"}` avec `PUT /vol/VOL-100`. Le `PUT` remplace les trois champs métier : `numeroVol` et `nombreSieges` sont obligatoires ; `dateVol` est facultative. Une date absente ou `null` efface la date de cette réservation. Pour conserver une date lors d'une modification, la renvoyer dans le JSON.

Une date doit respecter le format `AAAA-MM-JJ`. Par exemple, `20/12/2026` est refusé avec une réponse **400**.

Pour montrer la validation, essayer `{"numeroVol":"","nombreSieges":0}` : le service répond **400**. Une référence comme `VOL-INCONNUE` donne **404** avec GET, PUT (avec un corps valide) ou DELETE.

## Tests automatiques

Avec PostgreSQL démarré, depuis `vol-service` :

```powershell
mvn test
```

Ou depuis la racine : `mvn -pl vol-service -am test`. Cette commande cible uniquement le module avion et son parent.

`ReservationVolResourceTest` vérifie le cycle complet, l'enregistrement et l'affichage de la date, son ajout ou son effacement, le rejet d'un format de date invalide, la référence automatique, le lien `Location`, les autres entrées invalides et les références inconnues. Les tests utilisent la base configurée et suppriment seulement les réservations qu'ils ont créées.

## Exemple d'explication à l'oral

« J'ai réalisé le microservice de réservation d'avion. Il possède une table contenant le numéro du vol, le nombre de sièges réservés et la date du vol, avec un identifiant interne et une référence générée automatiquement. La Resource reçoit la requête REST et valide les données. Elle appelle le Service, qui effectue l'opération en utilisant le Repository pour accéder à PostgreSQL. J'ai utilisé Panache pour éviter d'écrire les requêtes SQL courantes. Les écritures sont transactionnelles. Je peux montrer les cinq opérations dans Swagger, puis les erreurs 400 et 404. »

Documentation de référence : [Panache](https://quarkus.io/guides/hibernate-orm-panache/) et [validation](https://quarkus.io/guides/validation/).
