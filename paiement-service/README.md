# paiement-service

Microservice de paiement du projet tour-operateur (voir le README à la racine pour l'architecture globale).
Il gère des comptes, débite un compte pour payer une réservation et rembourse si la réservation est annulée.

| | |
|---|---|
| Port | 8083 |
| Base de données | `paiement_db` (PostgreSQL) |
| Tables | `compte`, `operation` |
| Swagger UI | http://localhost:8083/q/swagger-ui |
| Contrat OpenAPI | http://localhost:8083/q/openapi |

## 1. API REST

### Paiements

| Opération | Requête | Succès | Erreurs |
|---|---|---|---|
| Payer | `POST /paiements` avec l'en-tête `Idempotency-Key` | 204 | 400, 404, 409, 422 |
| Consulter | `GET /paiements/{cle}` | 200 | 404 |
| Annuler et rembourser | `DELETE /paiements/{cle}` | 204 | 404 |

### Comptes

| Opération | Requête | Succès | Erreurs |
|---|---|---|---|
| Lister | `GET /comptes` | 200 | |
| Afficher | `GET /comptes/{numero}` | 200 | 404 |
| Historique | `GET /comptes/{numero}/operations` | 200 | 404 |
| Créer | `POST /comptes` | 201 + `Location` | 400, 409 |
| Créditer | `POST /comptes/{numero}/credit?montant=50` | 200 | 400, 404 |
| Débiter | `POST /comptes/{numero}/debit?montant=50` | 200 | 400, 404, 409 |
| Supprimer | `DELETE /comptes/{numero}` | 204 | 404, 409 |

### Codes d'erreur

| Code | Signification |
|---|---|
| 400 | Requête invalide : champ absent, montant négatif ou avec plus de 2 décimales, en-tête manquant |
| 404 | Compte ou paiement introuvable |
| 409 | Refus lié à l'état : solde insuffisant, paiement déjà annulé, compte existant, compte avec des paiements actifs, requêtes simultanées en conflit |
| 422 | `Idempotency-Key` déjà utilisée avec un autre compte ou un autre montant |

Les erreurs 4xx suivent la RFC 9457 (`application/problem+json`) :

```json
{"type":"about:blank","title":"Conflict","status":409,"detail":"Solde insuffisant","instance":"/paiements"}
```

### Exemple

```powershell
$j = "application/json"
Invoke-RestMethod -Method Post http://localhost:8083/comptes -ContentType $j -Body '{"numero":"C-1","solde":1000}'
Invoke-RestMethod -Method Post http://localhost:8083/paiements -ContentType $j -Headers @{"Idempotency-Key"="demo-1"} -Body '{"compte":"C-1","montant":200}'
Invoke-RestMethod http://localhost:8083/paiements/demo-1
Invoke-RestMethod -Method Delete http://localhost:8083/paiements/demo-1
Invoke-RestMethod http://localhost:8083/comptes/C-1/operations
```

## 2. Patterns et garanties

- **Idempotence du paiement.** Le booking-service peut rejouer une demande sans savoir si la première a abouti. Avec la même clé et le même contenu, le compte n'est débité qu'une fois.
- **Compensation.** `DELETE /paiements/{cle}` est l'action inverse du paiement dans la saga. Elle peut être rejouée : le remboursement n'a lieu qu'une fois.
- **Annulation avant paiement (tombstone).** Si l'annulation arrive avant le paiement, elle est mémorisée. Le paiement en retard est alors refusé (409), et aucun débit n'est oublié.
- **Verrou pessimiste.** Le compte ou l'opération est verrouillé (`SELECT ... FOR UPDATE`) avant d'être lu puis modifié. Deux requêtes simultanées passent donc l'une après l'autre.
- **Transaction locale.** Le solde et la ligne `operation` sont enregistrés ensemble ou pas du tout.

Limites connues : `credit` et `debit` ne sont pas idempotents, un paiement refusé n'apparaît que dans les logs, et l'API n'a pas d'authentification.

## 3. Organisation du code

| Package | Rôle |
|---|---|
| `resource` | API REST |
| `service` | Règles métier et transactions |
| `repository` | Accès aux données et verrous |
| `entity` | Tables `Compte` et `Operation` |
| `dto` | Formats d'entrée et de sortie |
| `error` | Conversion des exceptions en `problem+json` |

La table `operation` contient `cle`, `type` (PAIEMENT, CREDIT, DEBIT), `compte`, `montant`, `annulee`, `dateCreation` et `dateAnnulation`.

## 4. Démarrage

Prérequis : JDK 21, Maven, Docker Desktop démarré.

```powershell
# depuis la racine du projet
docker compose up -d
cd paiement-service
mvn quarkus:dev
```

Hibernate crée ou complète les tables au démarrage. `docker compose down -v` efface les données de **tous** les services.

## 5. Tests

```powershell
# depuis la racine du projet, sans Docker
mvn -pl paiement-service test
```

Les tests appellent l'API réelle avec une base H2 en mémoire. Ils couvrent le cas nominal, les erreurs, le rejeu, l'annulation avant paiement et les requêtes simultanées.
