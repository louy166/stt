# API de Télépaiement — Projet Spring Boot

Application de télépaiement : **liaison de comptes bancaires** et **exécution d'ordres de paiement**,
avec interface web (Thymeleaf), base MySQL et authentification par token (Bearer).

## Rôles / acteurs

**Nous construisons le système de la BANQUE (l'IF — Institution Financière / SI Banque).**

- **STT** = plateforme du système des impôts (espace où le contribuable ajoute son compte).
  STT **notifie** la banque et **expose** les endpoints `GET /notification/ACCOUNT/{transactionId}`
  et `POST /update`.
- **Nous (la banque / IF)** = nous **exposons** un endpoint que STT appelle pour nous notifier,
  puis nous **consommons** l'API STT (avec un token Bearer, Étape 3) pour récupérer le détail
  et renvoyer notre décision.

### Flux d'ajout de compte (Figure 1 de la spec)

1. STT → banque : `POST /notifications` avec `{ "notificationType": "ACCOUNT", "transactionId": "<uuid>" }`
2. banque → STT : `GET /notification/ACCOUNT/{transactionId}` → détail
   (`taxPayerIban`, `taxPayerLegalName`, `nif`, `taxPayerPhoneNumber`, `operationDate`)
3. la banque décide **OK / KO**
4. banque → STT : `POST /update` avec la décision

## Stack technique
- Spring Boot 3.3.x (Java 17)
- Spring Web + Thymeleaf (interface)
- Spring Data JPA / Hibernate (persistance)
- MySQL (base de données)
- Lombok
- Sécurité JWT (à venir — Étape 3)

## Démarrage

1. **Installer** : JDK 17+, Maven, MySQL.
2. **Configurer la base** : ouvrir `src/main/resources/application.properties` et remplacer
   `username` et `password` par vos identifiants MySQL. La base `telepaiement` est créée
   automatiquement au premier lancement.
3. **Lancer** :
   ```bash
   mvn spring-boot:run
   ```
   ou exécuter la classe `TelepaiementApplication` depuis votre IDE (IntelliJ / Eclipse / VS Code).
4. **Vérifier** : au démarrage, Hibernate crée les tables `clients`, `comptes_bancaires`,
   `ordres_paiement`, `fichiers_paiement`. Le serveur écoute sur http://localhost:8080.

## Modèle de données (déduit de vos diagrammes)

- **Client** — un contribuable, identifié par son `nif` (Numéro d'Identification Fiscale)
  et son `taxPayerIban` (IBAN déclaré à la DGI). Possède plusieurs comptes.
  Règle : la DGI vérifie que `nif` + `taxPayerIban` désignent **la même personne** (OK/KO).
- **CompteBancaire** — compte ajouté par un client. Statut : EN_ATTENTE → VALIDE / REJETE.
- **OrdrePaiement** — une transaction. Statut : INITIE → VALIDE → EXECUTE / REJETE.
- **FichierPaiement** — regroupe les transactions générées dans un fichier.

## Feuille de route (étapes)

- [x] **Étape 1** — Initialisation du projet (structure, pom.xml)
- [x] **Étape 2** — Base de données + entités + repositories
- [x] **Étape 3a** — OAuth2 `client_credentials` **côté banque** : acquisition + cache du token (5 min) et en-tête `Bearer` sur les appels vers STT (`SttTokenService`)
- [ ] **Étape 3b** — Protection de l'endpoint **entrant** `POST /notifications` (authentifier STT) — à préciser avec la spec
- [x] **Étape 4** — Flux d'ajout de compte conforme à la spec : `POST /notifications` (STT→banque), récupération du détail (GET), décision de la banque (OK/KO), `POST /update` (banque→STT). Client STT en mode mock.
- [x] **Étape 5** — Module « Paiement » conforme à la spec (Section IV) : notification PAYMENT, récupération du détail, initiation `IN_PROGRESS`, validation `EXECUTED`/`REJECTED` avec motifs de rejet
- [x] **Étape 6** — Génération de fichier (transactions non générées, avec téléchargement CSV)
- [x] **Étape 7** — Interface Thymeleaf intégrée : Consultation, Ajouter un compte, Paiement, Générer le fichier
- [ ] **Étape 8** — Tests, documentation (Swagger/OpenAPI), déploiement

> Le frontend est **inclus dans le backend** (Thymeleaf, dans `src/main/resources/templates`
> et `src/main/resources/static`). Aucun projet frontend séparé n'est nécessaire.

## Endpoints

### Exposé par la banque (appelé par STT)

| Méthode | URL | Rôle |
|---|---|---|
| `POST` | `/notifications` | STT notifie un nouvel ajout de compte : `{ notificationType, transactionId }`. Déclenche la récupération du détail, la décision et l'envoi à STT. |

### Consommés côté banque (API STT)

| Méthode | URL | Rôle |
|---|---|---|
| `GET` | `/notification/ACCOUNT/{transactionId}` | Récupérer le détail d'un compte. |
| `GET` | `/notification/PAYMENT/{transactionId}` | Récupérer le détail d'un ordre de paiement. |
| `POST` | `/update` | Envoyer la décision à STT (voir statuts ci-dessous). |

> Mode **mock** activé par défaut (`stt.mock=true`) : les appels vers STT sont simulés,
> le flux tourne en local. Passez `stt.mock=false` + `stt.base-url` pour la vraie API STT.

### Statuts envoyés à STT (`POST /update`)

- **ACCOUNT** : `AUTHORIZED` ou `REJECTED` (+ `rejectionReasonCode` si rejeté).
- **PAYMENT** : `IN_PROGRESS` (initiation), puis `EXECUTED` (+ `transactionIdBank`) ou `REJECTED` (+ `rejectionReasonCode`).

Motifs de rejet (Annexe 2) : 001 compte inexistant/invalide, 002 clôturé, 003 opposition,
005 provision insuffisante, 006 décision judiciaire, 007 titulaire décédé, 008 doublon,
009 non prise en charge, 800 pas de réponse, 801 rejet, 802 incident technique, 803 dépassement de plafond.

### Flux d'exécution de paiement (Figure 2)

1. STT → banque : `POST /notifications` `{ "notificationType": "PAYMENT", "transactionId": "<uuid>" }`
2. banque → STT : `GET /notification/PAYMENT/{transactionId}` → détail (`amount`, `ntd`, `nif`…)
3. banque → STT : `POST /update` `{ status: "IN_PROGRESS" }` (initiation)
4. banque → STT : `POST /update` `EXECUTED` (+ `transactionIdBank`) ou `REJECTED` (+ `rejectionReasonCode`)

### Authentification vers STT (OAuth2 client_credentials)

Avant chaque appel réel à STT, la banque obtient un token :

```
POST {stt.oauth.token-url}          (application/x-www-form-urlencoded)
grant_type=client_credentials
client_id=<communiqué par ADIAS>
client_secret=<communiqué par ADIAS>
→ { "accessToken": "TOKEN" }        (valable 5 minutes)
```

`SttTokenService` récupère ce token, le **met en cache** et le **renouvelle** ~30 s
avant l'expiration. `SttClient` l'ajoute en en-tête `Authorization: Bearer <token>`
sur `GET /notification/ACCOUNT/{id}` et `POST /update`.

Configurez les identifiants ADIAS dans `application.properties` (`stt.oauth.*`).

## Écrans web (interface interne)

| URL | Écran |
|---|---|
| `/consultation` | Liste des transactions et des comptes (avec téléphone client) |
| `/comptes/nouveau` | **Console de test** : simule une notification STT via un `transactionId` (canal réel : `POST /notifications`) |
| `/paiements/nouveau` | Créer un ordre de paiement |
| `/fichiers` | Générer et télécharger le fichier des transactions |

### Transactions de test (mode mock)

- `TX-OK` → ACCOUNT **AUTHORIZED** (compte créé)
- `TX-KO` → ACCOUNT **REJECTED** (motif 001)
- `PAY-OK` → PAYMENT **EXECUTED** (transactionIdBank généré)
- `PAY-KO` → PAYMENT **REJECTED** (motif 001)

Testez via la console web (`/comptes/nouveau`) ou directement :

```
curl -X POST http://localhost:8080/notifications \
  -H "Content-Type: application/json" \
  -d '{"notificationType":"ACCOUNT","transactionId":"TX-OK"}'
```

## Structure du projet

```
telepaiement/
├── pom.xml
└── src/main/
    ├── java/com/telepaiement/
    │   ├── TelepaiementApplication.java
    │   ├── entity/        (DemandeCompte, OrdrePaiement, Client, CompteBancaire, FichierPaiement, MotifRejet, enums)
    │   ├── dto/           (NotificationRequest, DetailCompteResponse, DetailPaiementResponse, DecisionRequest, TokenResponse)
    │   ├── repository/    (accès base de données)
    │   ├── service/       (SttClient, SttTokenService, DecisionService, DemandeCompteService, OrdrePaiementService, FichierService, CompteService)
    │   ├── controller/    (NotificationController = endpoint STT ; + pages web)
    │   └── config/        (DataInitializer ; sécurité à venir — Étape 3)
    └── resources/
        ├── application.properties
        ├── templates/     (pages Thymeleaf + fragments/layout.html)
        └── static/css/    (app.css)
```
#   s t t  
 