# Rapport Technique — Projet 11 : FoodExpress

**Module** : Programmation Distribuée J2EE / Jakarta EE 10
**Enseignant** : Pr. Tarik Hajji — ENSAM Meknès / Université Privée de Fès
**Année** : 2026

> *Ce document Markdown contient l'intégralité du contenu structuré du rapport technique (15–25 pages en export PDF via Pandoc / Typora / VS Code) incluant les diagrammes UML Mermaid.*

---

## 1. Contexte et objectifs

FoodExpress est une plateforme distribuée de commande et de livraison de repas conçue pour gérer à terme **400 restaurants**, **300 livreurs**, **60 000 clients** et **8 000 commandes/jour**. L'architecture combine :
- Un **cœur Jakarta EE 10** (WildFly 31+) couvrant Servlets, Filters, Listener, JSP/JSTL, EJB, JPA/Hibernate, Bean Validation, JAX-RS, WebSocket et JMS.
- **4 microservices Spring Boot 3.3** isolés (base dédiée par service) : `courier-service`, `support-service`, `payment-service`, `notification-service`.
- Un **simulateur SOAP JAX-WS** (`payment-provider-soap`) conteneurisé.
- Une **couche sécurité & DevOps** complète : Clerk (OIDC/JWT, choix validé avec le professeur en remplacement de Keycloak), API Gateway avec limitation de débit Redis, Nginx TLS, Prometheus/Grafana, GitHub Actions CI/CD, Docker Compose multi-réseaux et Neon Postgres (validé en remplacement de PostgreSQL local).

---

## 2. Diagramme de cas d'utilisation (UML)

```mermaid
flowchart LR
    Client((CLIENT))
    Resto((RESTAURATEUR))
    Livreur((LIVREUR))
    Disp((DISPATCHER))
    Supp((SUPPORT))
    Comp((COMPTABLE))
    Admin((ADMIN))

    Client --> UC1["Rechercher / Filtrer restaurants (F-05)"]
    Client --> UC2["Commander & Payer (F-06..F-10)"]
    Client --> UC3["Suivre livraison & Chat (F-28..F-29)"]
    Client --> UC4["Déposer une réclamation (F-19)"]

    Resto --> UC5["Gérer carte, stock & documents (F-01..F-04)"]
    Resto --> UC6["Accepter / Préparer commande (F-11..F-14)"]
    Resto --> UC7["Déléguer gestion 1–30j (F-35)"]

    Disp --> UC8["Affecter course & surveiller zones (F-16..F-17)"]
    Livreur --> UC9["Mettre à jour statut & position (F-15..F-18)"]
    Supp --> UC10["Traiter réclamations & alertes hygiène (F-19..F-21)"]
    Comp --> UC11["Commissions, reversements & exports (F-22..F-24, F-32)"]
    Admin --> UC12["Utilisateurs, zones & audit immuable (F-33..F-34)"]
```

---

## 3. Diagramme de classes principal (Cœur JPA — 20 entités)

```mermaid
classDiagram
    class Article {
        <<abstract>>
        +Long id
        +Long version
        +String name
        +BigDecimal price
        +boolean available
    }
    class Plat {
        +boolean dailySpecial
        +Integer remainingStock
    }
    class Menu
    class Boisson {
        +int volumeMl
        +boolean cold
    }
    Article <|-- Plat
    Article <|-- Menu
    Article <|-- Boisson

    class Restaurant {
        +Long id
        +Long version
        +String name
        +RestaurantPlan plan
        +int capacityPerSlot
        +boolean suspended
    }
    class Order {
        +Long id
        +Long version
        +String orderNumber
        +OrderStatus status
        +BigDecimal totalAmount
        +Instant paymentDeadline
    }
    class OrderInvoice {
        +String invoiceNumber
        +BigDecimal totalTtc
    }
    class PreparationSlot {
        +Long version
        +int maxCapacity
        +int reservedCount
    }
    class SlotWaitlistEntry {
        +String clientEmail
        +String status
        +Instant offerExpiresAt
    }
    class AuditLog {
        +String actorEmail
        +String action
        +String entityType
        +String ipAddress
        +Instant occurredAt
    }

    Restaurant "1" --> "*" Article
    Restaurant "1" --> "*" PreparationSlot
    PreparationSlot "1" --> "*" SlotWaitlistEntry
    Order "1" --> "1" OrderInvoice
    Order "*" --> "1" Restaurant
    Order "*" --> "0..1" PreparationSlot
```

---

## 4. Diagramme de séquence — RM-01 (Expiration 15 min & liste d'attente)

```mermaid
sequenceDiagram
    autonumber
    participant Timer as OrderExpirationSchedulerBean (@Schedule)
    participant DB as PostgreSQL (core_db)
    participant JMS as ActiveMQ Artemis (topic evenements)
    participant Notif as notification-service

    Timer->>DB: Rechercher commandes EN_ATTENTE_PAIEMENT < now
    DB-->>Timer: Liste commandes expirées
    loop Pour chaque commande expirée
        Timer->>DB: Passer statut -> ANNULEE (JTA)
        Timer->>DB: Décrémenter reservedCount sur PreparationSlot
        Timer->>DB: Sélectionner 1er SlotWaitlistEntry WAITING -> OFFERED (+10 min)
        Timer->>JMS: Publier ORDER_AUTO_CANCELLED_RM01 & WAITLIST_SLOT_OFFERED
        JMS-->>Notif: Délivrer événement (persistant)
        Notif->>Notif: Persister MongoDB + Email MailHog + SMS simulé
    end
```

---

## 5. Diagramme de séquence — RM-03 (Paiement carte SOAP + Circuit Breaker)

```mermaid
sequenceDiagram
    autonumber
    participant GW as API Gateway
    participant PS as payment-service
    participant CB as Resilience4j CB/Retry
    participant SOAP as payment-provider-soap (JAX-WS)
    participant DB as PostgreSQL (payment_db)

    GW->>PS: POST /api/v1/payments (JWT valide)
    PS->>DB: Calculer commission cumulée du mois (plafond RM-03)
    PS->>CB: authorizePayment(SOAP)
    alt Prestataire SOAP disponible
        CB->>SOAP: Requête SOAP authorizePayment
        SOAP-->>CB: AuthorizationResponse (APPROVED / REFUSED)
        CB-->>PS: Réponse
        PS->>DB: Sauvegarder AUTORISE ou REFUSE
    else Prestataire SOAP indisponible
        CB-->>PS: Fallback enqueuePendingAuthorization
        PS->>DB: Sauvegarder EN_ATTENTE_AUTORISATION
        Note over PS: Repris automatiquement toutes les 60s (@Scheduled)
    end
```

---

## 6. Justifications des choix techniques

1. **Héritage JPA `JOINED`** (`Article` → `Plat`, `Menu`, `Boisson`) : évite les colonnes nulles tout en permettant le polymorphisme sur `OrderItem`.
2. **Séparation stricte des bases de données** : 4 bases Neon Postgres (`core_db`, `courier_db`, `support_db`, `payment_db`) + MongoDB (`notifications_db`). Aucune table partagée.
3. **Verrouillage optimiste `@Version`** (RM-06 / RM-07) : protège les stocks limités, les codes promo, les créneaux et l'affectation des courses sans blocage pessimiste lourd.
4. **Transaction `REQUIRES_NEW` pour l'audit** (RM-08) : garantit la traçabilité même lorsqu'une opération métier échoue et provoque un rollback.
5. **Resilience4j Circuit Breaker & Retry** (RM-03) : isole la panne du prestataire SOAP et garantit la reprise ultérieure sans perte de commande.

---

## 7. Matrice de sécurité (S-01 à S-18)

| Code | Mesure implémentée |
| :--- | :--- |
| S-01 / S-05 | Authentification Clerk (`https://mature-ibex-6355.clerk.accounts.dev`), JWT RS256 validés via JWKS, rôles `public_metadata.role` |
| S-02 / S-03 | `@RolesAllowed` côté Jakarta EE & OAuth2 JWT Resource Server sur chaque microservice |
| S-04 | Client `foodexpress-service-account` (`client_credentials`, rôle `SERVICE_INTERNAL`) |
| S-06 / S-07 / S-08 | `AccessPolicy` serveur + filtrage des champs sensibles dans `OrderSummaryDto` |
| S-09 / S-10 / S-11 | `CsrfFilter`, `<c:out>` systématique, requêtes JPQL/Criteria paramétrées uniquement |
| S-12 / S-13 / S-14 | `SecurityHeadersFilter`, Nginx TLS 1.2/1.3, cookies HttpOnly/Secure/SameSite, Redis Rate Limiter (100 req/min) |
| S-15 | `FileUploadServlet` : vérification magic bytes, 10 Mo max, nommage UUID, stockage hors webroot |
| S-16 / S-17 / S-18 | `.env.example` sans secrets, `AuditLog` immuable, OWASP Dependency-Check & Trivy dans CI |

---

## 8. Déclaration d'utilisation d'outils d'IA (Section 12.1)

Conformément au cahier des charges, l'équipe déclare l'usage d'assistants d'IA pour l'échafaudage initial du monorepo, la génération de gabarits Docker/CI/CD et la relecture de la documentation. Chaque membre comprend, maîtrise et peut modifier en direct l'intégralité du code de son bloc.

---

## 9. Bilans individuels (une demi-page par membre)

- **E1 (Cœur métier Jakarta EE)** : *[À compléter]*
- **E2 (Couche web et temps réel)** : *[À compléter]*
- **E3 (Microservices & intégration)** : *[À compléter]*
- **E4 (Sécurité & DevOps)** : *[À compléter]*
