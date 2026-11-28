# Microservice Event Sourcing & CQRS avec Axon Framework et Spring Boot

**Auteur :** Mohamed SAIFI  
**Architecture :** Event-Driven Architecture (EDA), CQRS (Command Query Responsibility Segregation), Event Sourcing  

---

## 1. Présentation du Projet

Ce projet implémente un système bancaire complet fondé sur les modèles **CQRS (Command Query Responsibility Segregation)** et **Event Sourcing** en s'appuyant sur **Spring Boot** et **Axon Framework**.

L'application découple strictement les opérations d'écriture (gestion des commandes et règles métier via un Event Store) des opérations de lecture (projections optimisées dans une base de données relationnelle) avec streaming réactif en temps réel.

```
                    ┌──────────────────────────────────────────────┐
                    │               Client / Swagger               │
                    └──────────────┬────────────────┬──────────────┘
               HTTP POST/PUT       │                │ HTTP GET / SSE
               (Commands)          ▼                ▼ (Queries)
         ┌───────────────────────────┐    ┌───────────────────────────┐
         │ AccountCommandController  │    │  AccountQueryController   │
         └─────────────┬─────────────┘    └─────────────▲─────────────┘
                       │ CommandGateway                 │ QueryGateway
                       ▼                                │
             ┌───────────────────┐                      │
             │ AccountAggregate  │                      │
             └─────────┬─────────┘                      │
                       │ AggregateLifecycle.apply()     │
                       ▼                                │
            ┌─────────────────────┐                     │
            │ Axon Server / Store ├─────────────────┐   │
            └─────────────────────┘ (Domain Events) │   │
                                                    ▼   │
                                         ┌─────────────────────┐
                                         │ AccountEventHandler │
                                         └──────────┬──────────┘
                                                    │ JPA Save / Emit
                                                    ▼
                                         ┌─────────────────────┐
                                         │ PostgreSQL / H2 DB  │
                                         └─────────────────────┘
```

---

## 2. Architecture et Fonctionnalités

### Partie Command (Écriture)
- **Agrégat (`AccountAggregate`)** :
  - **Fonction de décision (`@CommandHandler`)** : validation stricte des règles métier (montants positifs, solde suffisant, compte activé).
  - **Fonction d'évolution (`@EventSourcingHandler`)** : réhydratation de l'état interne de l'agrégat à partir des événements.
- **Opérations disponibles** :
  - Création de compte (`AddAccountCommand` -> `AccountCreatedEvent`, `AccountActivatedEvent`)
  - Crédit d'un compte (`CreditAccountCommand` -> `AccountCreditedEvent`)
  - Débit d'un compte (`DebitAccountCommand` -> `AccountDebitedEvent`)
  - Mise à jour du statut (`UpdateAccountStatusCommand` -> `AccountStatusUpdatedEvent`)
- **Inspection d'Event Store** : consultation directe du flux d'événements bruts via `GET /commands/events/{accountId}`.

### Partie Query (Lecture)
- **Projections relationnelles (`AccountEventHandler`)** :
  - Réception asynchrone des événements de domaine.
  - Projection et persistance des entités `Account` et `AccountOperation` dans la base relationnelle.
- **Query Handlers (`AccountQueryHandler`)** :
  - `GetAllAccountsQuery` : liste complète des comptes.
  - `GetAccountStatementQuery` : relevé complet avec solde actuel et historique des opérations.
  - `WatchEventQuery` : streaming réactif des opérations en temps réel.
- **Temps Réel / Server-Sent Events (SSE)** :
  - Utilisation de `QueryUpdateEmitter` et `SubscriptionQueryResult` couplé à Reactor (`Flux`) sur l'endpoint `GET /query/account/watch/{accountId}`.

---

## 3. Stack Technologique

- **Langage :** Java 21
- **Framework :** Spring Boot, Spring Data JPA, Spring WebMVC
- **CQRS & Event Sourcing :** Axon Framework 4.13.2 (Axon Server Connector, Axon Messaging, Axon Test)
- **Bases de données :** PostgreSQL 16 (production/Docker) & H2 Database (in-memory test)
- **Réactivité :** Project Reactor (`reactor-core`)
- **Documentation d'API :** SpringDoc OpenAPI 3 / Swagger UI
- **Outils & Conteneurs :** Docker, Docker Compose, Maven Wrapper

---

## 4. Endpoints de l'API REST

### Commandes (`/commands`)
| Méthode | Endpoint | Description |
|---|---|---|
| `POST` | `/commands/account/add` | Créer un nouveau compte bancaire |
| `POST` | `/commands/account/credit` | Créditer un compte existant |
| `POST` | `/commands/account/debit` | Débiter un compte existant |
| `PUT` | `/commands/account/updateStatus` | Modifier le statut d'un compte |
| `GET` | `/commands/events/{accountId}` | Consulter l'historique des événements de l'agrégat |

### Requêtes (`/query/account`)
| Méthode | Endpoint | Description |
|---|---|---|
| `GET` | `/query/account/all` | Récupérer tous les comptes |
| `GET` | `/query/account/accountStatement/{accountId}` | Consulter le relevé et les opérations d'un compte |
| `GET` | `/query/account/watch/{accountId}` | Flux SSE (Server-Sent Events) en temps réel |

---

## 5. Démarrage de l'Application

### 1. Démarrer l'infrastructure Docker

Lancez Axon Server, PostgreSQL et pgAdmin à l'aide de Docker Compose :

```bash
docker compose up -d
```

Services disponibles :
- **Axon Server Dashboard :** [http://localhost:8024](http://localhost:8024) (gRPC sur le port `8124`)
- **PostgreSQL :** Port `5432` (Base : `es-accounts_db`, Utilisateur : `admin`, Mot de passe : `1234`)
- **pgAdmin :** [http://localhost:8088](http://localhost:8088)

### 2. Compiler et exécuter les tests

```bash
./mvnw clean test
```

### 3. Lancer le microservice

```bash
./mvnw spring-boot:run
```

L'application démarre sur le port **8066**.

### 4. Accéder à la documentation Swagger

Ouvrez votre navigateur sur :  
[http://localhost:8066/swagger-ui.html](http://localhost:8066/swagger-ui.html)
