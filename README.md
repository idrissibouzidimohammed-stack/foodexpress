# FoodExpress — Plateforme distribuée de commande et de livraison de repas

[![CI Pipeline](https://github.com/idrissibouzidimohammed-stack/foodexpress/actions/workflows/ci.yml/badge.svg)](https://github.com/idrissibouzidimohammed-stack/foodexpress/actions/workflows/ci.yml)
[![Release GHCR](https://github.com/idrissibouzidimohammed-stack/foodexpress/actions/workflows/release.yml/badge.svg)](https://github.com/idrissibouzidimohammed-stack/foodexpress/actions/workflows/release.yml)
![Java](https://img.shields.io/badge/Java-21%20LTS-orange)
![Jakarta EE](https://img.shields.io/badge/Jakarta%20EE-10%20(WildFly%2035)-red)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)

> **Projet 11 — Programmation Distribuée J2EE (2026)**
> Pr. Tarik Hajji • ENSAM Meknès — Université Privée de Fès
>
> *Adaptation validée avec le professeur : **Clerk** (authentification OIDC/JWT) à la place de Keycloak, et **Neon Postgres** (serverless) à la place de PostgreSQL local.*

---

## 1. Architecture hybride (4 couches)

```mermaid
flowchart TB
    Client["Client Web / Mobile (HTTPS :8443)"] --> Nginx["Nginx TLS 1.2/1.3 (S-13)"]
    Nginx --> GW["API Gateway (:8080)\nJWT Clerk • Rate Limit 100 req/min • Correlation ID"]
    GW --> CK["Clerk Auth (OIDC/JWT)\nhttps://mature-ibex-6355.clerk.accounts.dev"]

    subgraph Core["Cœur Jakarta EE 10 — WildFly 31+"]
        FE["foodexpress-core\nServlets • Filters • JSP/JSTL (i18n FR/EN)\nEJB (Stateless, Stateful, Singleton, Schedule, Async)\nJPA/Hibernate (20 entités) • JAX-RS /api/v1 • WebSocket • MDB"]
    end

    subgraph Microservices["Microservices Spring Boot 3.3"]
        CS["courier-service (:8082)\nRM-04 • RM-07"]
        SS["support-service (:8083)\nRM-05"]
        PS["payment-service (:8084)\nRM-03 • Resilience4j"]
        NS["notification-service (:8085)\nEmail • SMS • In-App"]
    end

    GW --> FE
    GW --> CS
    GW --> SS
    GW --> PS
    GW --> NS

    PS --> SOAP["payment-provider-soap (:8088)\nJAX-WS WSDL"]

    subgraph Infra["Infrastructure Docker (3 réseaux: frontend / backend / data)"]
        PG[("PostgreSQL 16\n1 DB par service")]
        MG[("MongoDB 7\nnotifications_db")]
        RD[("Redis 7\nRate limit & cache")]
        AMQ["ActiveMQ Artemis\nqueue reclamations • topic evenements • DLQ"]
        MH["MailHog (:8025)"]
        PM["Prometheus (:9090) + Grafana (:3000)"]
    end

    FE --> PG
    FE --> AMQ
    CS --> PG
    CS --> AMQ
    SS --> PG
    SS --> AMQ
    PS --> PG
    NS --> MG
    NS --> AMQ
    NS --> MH
    GW --> RD
```

---

## 2. Démarrage en une commande (D-10)

```bash
cd foodexpress
cp .env.example .env
# (Optionnel) Personnaliser les mots de passe dans .env
docker compose up -d
```

Mode production (images pré-construites GHCR, sans rebuild — D-08) :
```bash
docker compose -f docker-compose.prod.yml up -d
```

---

## 3. URL des services

| Service | URL | Description |
| :--- | :--- | :--- |
| Point d'entrée HTTPS | `https://localhost:8443/` | Reverse proxy Nginx TLS → API Gateway |
| API Gateway | `http://localhost:8080/` | Routage, validation JWT, rate limiting Redis |
| Eureka Discovery | `http://localhost:8761/` | Registre des microservices |
| ActiveMQ Artemis Console | `http://localhost:8161/` | Supervision JMS (queues, topic, DLQ) |
| MailHog (emails capturés) | `http://localhost:8025/` | Emails envoyés par `notification-service` |
| SOAP Payment Provider WSDL | `http://localhost:8088/ws/payment?wsdl` | Contrat WSDL du prestataire carte |
| Prometheus | `http://localhost:9090/` | Métriques brutes |
| Grafana | `http://localhost:3000/` | Tableau de bord pré-provisionné (D-13) |

---

## 4. Comptes de démonstration (Clerk — 1 par rôle, D-11)

Authentification gérée via **Clerk** (`https://localhost:8443/core/login` ou `http://localhost:8080/core/login`). En mode développement Clerk, les emails `+clerk_test@example.com` acceptent le code de vérification `424242`.

| Rôle (`public_metadata.role`) | Email | Droits principaux |
| :--- | :--- | :--- |
| `ADMIN` | `admin+clerk_test@example.com` | Utilisateurs, zones, catégories, journal d'audit (ne peut pas modifier une commande payée) |
| `RESTAURATEUR` | `resto+clerk_test@example.com` | Son restaurant, carte, commandes, délégation (1–30 jours) |
| `LIVREUR` | `livreur+clerk_test@example.com` | Ses courses, statut et position |
| `DISPATCHER` | `dispatcher+clerk_test@example.com` | Affectation des courses, zones et créneaux |
| `SUPPORT` | `support+clerk_test@example.com` | Traitement des réclamations, remboursements plafonnés |
| `COMPTABLE` | `comptable+clerk_test@example.com` | Commissions, reversements, factures (sans adresse/téléphone client) |
| `CLIENT` | `client+clerk_test@example.com` | Commande, paiement, suivi, notation, réclamation |

---

## 5. Règles métier obligatoires (RM-01 à RM-08)

| Code | Implémentation | Test automatisé |
| :--- | :--- | :--- |
| **RM-01** | `OrderExpirationSchedulerBean` (`@Schedule`) + liste d'attente `SlotWaitlistEntry` | `foodexpress-core/.../RM01Test.java` |
| **RM-02** | Contrôle allergène/rupture + `@ValidSubstitution` (`SubstitutionJustificationValidator`) | `foodexpress-core/.../RM02Test.java` |
| **RM-03** | `CommissionCalculator` + `SoapPaymentClient` + Resilience4j CB/Retry + replay scheduler | `payment-service/.../RM03Test.java` |
| **RM-04** | `CourierDispatchService` (max 2 commandes, alerte tension `pending > 2 * disponibles`) | `courier-service/.../RM04Test.java` |
| **RM-05** | `SupportClaimService` (3 hygiène/7j → suspension JMS ; retard >20 min → alerte) | `support-service/.../RM05Test.java` |
| **RM-06** | Max 3 commandes actives, `PromoCode` usage unique (`@Version`), restriction paiement | `foodexpress-core/.../RM06Test.java` |
| **RM-07** | Verrouillage optimiste `@Version` sur `Article`, `PreparationSlot`, `Delivery`, `Courier` | `foodexpress-core/.../RM07Test.java` |
| **RM-08** | `AuditLog` insertion seule (`@PreUpdate`/`@PreRemove` bloqués) + `AuditInterceptor` (`REQUIRES_NEW`) | `foodexpress-core/.../RM08Test.java` |

---

## 6. Réalisation du projet (Monôme — Section 10)

Projet réalisé individuellement par **Mohammed Idrissi Bouzidi**, couvrant l'ensemble du périmètre technique :
- **Cœur métier Jakarta EE 10 & Couche Web** : JPA (20 entités), EJB (Stateless, Stateful, Singleton, Timer), Servlets, Filters, JSP/JSTL, `.tag`, i18n FR/EN, WebSocket, QR code mobile, F-01..F-14, F-28..F-32, RM-01, RM-02, RM-06, RM-07.
- **Microservices & intégration** : `courier-service`, `support-service`, `payment-service`, `notification-service`, Gateway, Eureka, Config, JMS, SOAP, F-15..F-27, RM-03..RM-05.
- **Sécurité & DevOps** : Clerk OIDC/JWT, Neon Postgres, Jakarta Security, S-01..S-18, Audit RM-08, F-33..F-35, D-01..D-14.

---

## 7. Documentation complémentaire

- Rapport technique (LaTeX & Markdown) : [docs/rapport-technique.tex](docs/rapport-technique.tex) · [docs/RAPPORT_TECHNIQUE.md](docs/RAPPORT_TECHNIQUE.md)
- Contrat WSDL SOAP : [docs/WSDL/PaymentProviderService.wsdl](docs/WSDL/PaymentProviderService.wsdl)
- Collection Postman : [docs/postman/FoodExpress.postman_collection.json](docs/postman/FoodExpress.postman_collection.json)
- Accès mobile par QR code : bouton **Mobile** dans la barre de navigation ou sur `/foodexpress-core/login`
- Vidéo de démonstration (5 min max) : *(lien à ajouter après enregistrement)*
