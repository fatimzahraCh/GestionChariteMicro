# GestionChariteMicro — Plateforme Microservices de Gestion Caritative

`CharityManager` est une application distribuée basée sur une architecture **Microservices** avec **Spring Boot** et **Spring Cloud**. Elle permet de gérer de manière découplée les utilisateurs, les organisations, les actions de solidarité, les participations, les dons et l'envoi asynchrone de notifications.

---

## 🏗️ Architecture Technique & Stack

- **Framework Principal :** Spring Boot (`3.3.5`)
- **Écosystème Cloud :** Spring Cloud (`2023.0.3`)
- **Langage :** Java `17`
- **Build :** Maven (multi-modules)
- **Bases de données :** H2 (isolation *Database per Service*)
- **Découverte de services :** Netflix Eureka Server (`:8761`)
- **Configuration centralisée :** Spring Cloud Config Server (`:8888`)
- **API Gateway :** Spring Cloud Gateway (`:8080`)
- **Communication synchrone :** OpenFeign (avec résilience)
- **Communication asynchrone :** RabbitMQ (`Producer` / `Consumer / Subscriber`) + SMTP (`Mailpit`)

---

## 🧭 Schéma d'Architecture Globale

![Schéma d'architecture globale CharityManager](architecture.jpg)

| Service / Composant | Port | Rôle principal | Persistance / Notes |
| :--- | :---: | :--- | :--- |
| **Gateway** | `8080` | Point d'entrée unique et routage vers les services | — |
| **Service Registry (EUREKA)** | `8761` | Enregistrement et découverte des services | — |
| **Config Server** | `8888` | Centralisation des configurations des services | — |
| **`user-service`** | `8083` | Gestion des utilisateurs et profils (`GET /users/{id}`) | H2 |
| **`actioncharite-service`** | `8084` | Gestion des actions de charité (`GET /actions/{id}`) | H2 |
| **`participation-service`** | `8085` | Gestion des participations aux actions | H2 |
| **`don-service`** | `8081` | Création, consultation et mise en cache des dons | H2 + **Spring Cache** |
| **`notification-service`** | `8082` | Consommation des événements et envoi d'e-mails | H2 + **SMTP (Mailpit)** |
| **RabbitMQ** | `5672` / `15672` | Broker asynchrone (`Producer` côté `don-service`, `Consumer / Subscriber` côté `notification-service`) | — |

---

## 🧩 Modèle du Domaine & Diagramme de Classes

![Diagramme de classes CharityManager](charityClassDiagram.jpg)

### Classes et relations principales

- **`User`** : gestion des utilisateurs (`sInscrire()`, `modifierProfil()`, `creerOrganisation()`, `effectuerDon()`, `participerAction()`).
- **`Organisation`** : gestion des organisations (`registerOrganisation()`, `updateOrganisationDetails()`, `creerAction()`, `publierAction()`).
- **`ActionCharite`** : gestion des actions (`createAction()`, `updateAction()`, `closeAction()`, `ouvrir()`, `cloturer()`, `calculerProgression()`).
- **`Don`** : suivi des dons (`processDon()`, `verifyDonationAmount()`, `valider()`, `annuler()`).
- **`Participation`** : suivi des inscriptions/participations (`participate()`, `cancelParticipation()`, `confirmer()`, `annuler()`).

---

## 🐳 Commandes Docker

### 1. Démarrer RabbitMQ et Mailpit

```bash
# RabbitMQ (AMQP sur 5672, console d'administration sur http://localhost:15672 -> guest / guest)
docker run -d --name rabbitmq \
  -p 5672:5672 \
  -p 15672:15672 \
  rabbitmq:3.13-management

# Mailpit (SMTP sur 1025, interface web sur http://localhost:8025)
docker run -d --name mailpit \
  -p 1025:1025 \
  -p 8025:8025 \
  axllent/mailpit
