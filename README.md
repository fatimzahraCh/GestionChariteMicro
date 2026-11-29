# GestionChariteMicro — Plateforme Microservices de Gestion Caritative

`CharityManager` est une application distribuée basée sur une architecture **Microservices** avec **Spring Boot** et **Spring Cloud**. Elle permet de gérer de manière découplée les utilisateurs, les organisations, les actions de solidarité, les participations, les dons et l'envoi asynchrone de notifications.

---

## 🏗️ Architecture Technique & Stack

- **Framework Principal :** Spring Boot (`3.3.5`)
- **Écosystème Cloud :** Spring Cloud (`2023.0.3`)
- **Langage :** Java `17`
- **Build :** Maven (multi-modules)
- **Bases de données :** H2 (isolation *Database per Service*, en mémoire ou fichier local selon le service)
- **Découverte de services :** Netflix Eureka Server (`8761`)
- **Configuration centralisée :** Spring Cloud Config Server (`9999`)
- **API Gateway :** Spring Cloud Gateway (`8080`)
- **Communication synchrone :** OpenFeign (avec résilience)
- **Communication asynchrone :** RabbitMQ (`5672` AMQP / `15672` Management UI) + Mailpit (`1025` SMTP / `8025` Web UI)

---

## 📦 Services & Ports

| Service / Composant | Port | Rôle principal | Persistance |
| :--- | :---: | :--- | :---: |
| **`eureka-server`** | `8761` | Annuaire d'enregistrement et découverte des services | — |
| **`config-server`** | `9999` | Configuration centralisée des microservices | — |
| **`gateway-service`** *(ex. `gateway-source`)* | `8080` | Point d'entrée unique et routage vers les services | — |
| **`user-service`** | `8085` | Gestion des utilisateurs et profils (`GET /users/{id}`) | H2 |
| **`actioncharite-service`** | `8081` | Gestion des actions de charité (`GET /actions/{id}`) | H2 |
| **`don-service`** | `8083` | Création, consultation et cache des dons (`/dons/**`) | H2 + Cache |
| **`participation-service`** | *Selon config* | Gestion des inscriptions/participations aux actions | H2 |
| **`organisation-service`** | *Selon config* | Gestion des associations et structures partenaires | H2 |
| **`notification-service`** | *Selon config* | Consommation des événements RabbitMQ et envoi d'e-mails | H2 |
| **`rabbitmq`** | `5672` / `15672` | Broker de messages asynchrone (Producer / Consumer) | — |
| **`mailpit`** | `1025` / `8025` | Serveur SMTP de test et interface web de capture d'e-mails | — |

---

## 🧭 Schéma d'Architecture Globale

```mermaid
flowchart LR
    Client[Client / Frontend / Postman] --> GW[API Gateway :8080]

    GW --> USER[user-service :8085]
    GW --> ACTION[actioncharite-service :8081]
    GW --> DON[don-service :8083]
    GW -. routes .-> PART[participation-service]
    GW -. routes .-> ORG[organisation-service]

    DON -- "OpenFeign GET /users/{id}" --> USER
    DON -- "OpenFeign GET /actions/{id}" --> ACTION

    DON -- "Producer (événement)" --> RMQ[(RabbitMQ :5672)]
    RMQ -- "Consumer / Subscriber" --> NOTIF[notification-service]
    NOTIF -- "SMTP :1025" --> MAIL[Mailpit :8025]

    USER --> H2U[(H2)]
    ACTION --> H2A[(H2)]
    DON --> H2D[(H2)]
    PART --> H2P[(H2)]
    ORG --> H2O[(H2)]
    NOTIF --> H2N[(H2)]

    EUREKA[eureka-server :8761]
    CONFIG[config-server :9999]

    GW -. enregistrement .-> EUREKA
    USER -. enregistrement .-> EUREKA
    ACTION -. enregistrement .-> EUREKA
    DON -. enregistrement .-> EUREKA
    PART -. enregistrement .-> EUREKA
    ORG -. enregistrement .-> EUREKA
    NOTIF -. enregistrement .-> EUREKA

    USER -. config .-> CONFIG
    ACTION -. config .-> CONFIG
    DON -. config .-> CONFIG
    PART -. config .-> CONFIG
    ORG -. config .-> CONFIG
    NOTIF -. config .-> CONFIG
