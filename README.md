# Plateforme de gestion d’entreprise

Le dépôt Maven regroupe douze applications Spring Boot : neuf services métier et trois composants d'infrastructure. Chaque application possède son propre `pom.xml`, sa classe de démarrage et sa configuration. La racine centralise les versions et permet de tester tous les modules ensemble.

| Module | Port local | Responsabilité | État |
| --- | --- | --- | --- |
| `service-discovery` | 8761 | Annuaire Eureka | Opérationnel |
| `config-server` | 8888 | Distribution de la configuration depuis `config-repo/` | Opérationnel |
| `api-gateway` | 8080 | Point d’entrée HTTP et routage vers les services | Routes des neuf domaines |
| `service-catalogue` | 8081 | Fiches produit et catégories | Schéma PostgreSQL |
| `service-stock` | 8082 | Entrepôts, quantités, réservations et mouvements | Lecture du stock disponible et schéma PostgreSQL |
| `service-commande` | 8083 | Vérification de la disponibilité, puis gestion des commandes | Vérification via OpenFeign |
| `service-utilisateurs` | 8084 | Profils associés aux identités Keycloak | API de profil |
| `service-notification` | 8085 | Notifications et suivi des envois | Schéma PostgreSQL |
| `service-fournisseurs` | 8086 | Fournisseurs, achats et réceptions | Schéma PostgreSQL |
| `service-finance` | 8087 | Facturation, paiements et comptabilité | Schéma PostgreSQL |
| `service-analytics` | 8088 | Indicateurs, rapports et données agrégées | Schéma PostgreSQL |
| `service-agents-ia` | 8089 | Agents, exécutions, conversations et documents | Schéma PostgreSQL |

## Organisation d’un service métier

```text
service-*/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/org/example/plateformegestiondentreprise/<domaine>/
    │   │   ├── audit/
    │   │   ├── config/
    │   │   ├── dtos/
    │   │   ├── entities/
    │   │   ├── enums/
    │   │   ├── exceptions/
    │   │   ├── mappers/
    │   │   ├── repositories/
    │   │   ├── restcontrollers/
    │   │   └── services/
    │   └── resources/
    │       └── application.yml
    └── test/                         # tests propres au service, au fur et à mesure
```

Les contrôleurs délèguent les cas d’usage à `services`. Les API échangent des DTO et le service propriétaire accède à ses données via `repositories`. Les migrations Flyway résident dans `src/main/resources/db/migration/` du module concerné. Les clients HTTP sortants sont regroupés dans `clients` dans les modules qui en consomment.

### Parcours OpenFeign

La passerelle résout `service-commande` via Eureka. `CommandeService` appelle ensuite `StockClient`, dont le nom Feign `service-stock` correspond au nom enregistré dans Eureka. Spring Cloud LoadBalancer sélectionne une instance du stock. Le contrat HTTP expose la référence et sa quantité. Un stock insuffisant renvoie une réponse métier avec `disponible: false`, une référence inconnue renvoie HTTP 404 et une indisponibilité du service de stock renvoie HTTP 503.

La vérification est en lecture seule et agrège les quantités disponibles par SKU dans les différents entrepôts, après déduction des réservations. La réservation du stock et la création d’une commande sont prévues dans le backlog.

## Démarrage local sous Windows

Suivre la procédure de [démarrage local avec PostgreSQL](#démarrage-local-manuel-avec-postgresql), depuis la racine du dépôt avec Java 17 ou supérieur, Maven, Node.js et Docker Desktop. Le Config Server lit le dossier `config-repo/` relatif au répertoire de lancement.

Quand `SERVICE-STOCK` et `SERVICE-COMMANDE` apparaissent dans Eureka sur le port 8761, vérifier les routes publiques. Le parcours métier nécessite un access token Keycloak.

```powershell
Invoke-RestMethod http://localhost:8080/api/stock/public/ping
Invoke-RestMethod http://localhost:8080/api/commandes/public/ping

$demande = @{ sku = 'DEMO-001'; quantite = 3 } | ConvertTo-Json -Compress
# Utiliser le token d'une session Keycloak authentifiée dans $token.
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/commandes/verification-stock -Headers @{ Authorization = "Bearer $token" } -ContentType 'application/json' -Body $demande
```

Les neuf services métier utilisent PostgreSQL par défaut. Flyway applique leurs migrations de schéma. Pour essayer le parcours de démonstration sur une base stock vide, insérer les références suivantes depuis l'éditeur SQL de pgAdmin, après le premier démarrage du service Stock.

```sql
INSERT INTO warehouses (name) VALUES ('Entrepôt principal')
ON CONFLICT (name) DO NOTHING;
INSERT INTO stocks (sku, warehouse_id, quantity)
SELECT demo.sku, warehouse.id, demo.quantity
FROM (VALUES ('DEMO-001', 25), ('DEMO-002', 0)) AS demo(sku, quantity)
CROSS JOIN warehouses warehouse
WHERE warehouse.name = 'Entrepôt principal'
ON CONFLICT (sku, warehouse_id) DO NOTHING;
```

Le profil explicite `local` conserve H2 en mémoire pour les tests automatisés et l'exécution isolée. Les URL de découverte et de configuration se règlent via `EUREKA_URL` et `CONFIG_SERVER_URL`.

## Bases de données PostgreSQL et pgAdmin

Chaque service métier possède ses propres identifiants, conteneur PostgreSQL 16 et volume Docker en développement. Le catalogue est séparé du stock pour conserver le découpage existant. Les identifiants de ressources appartenant à un autre domaine sont des références externes, sans clé étrangère entre bases. Keycloak gère l'authentification, les mots de passe et les rôles.

| Base | Hôte Docker (pgAdmin) | Port Docker | Port hôte | Utilisateur |
| --- | --- | --- | --- | --- |
| `utilisateurs` | `utilisateurs-db` | 5432 | 5432 | `UTILISATEURS_DB_USER` |
| `stock` | `stock-db` | 5432 | 5433 | `STOCK_DB_USER` |
| `catalogue` | `catalogue-db` | 5432 | 5434 | `CATALOGUE_DB_USER` |
| `commande` | `commande-db` | 5432 | 5435 | `COMMANDE_DB_USER` |
| `notification` | `notification-db` | 5432 | 5436 | `NOTIFICATION_DB_USER` |
| `fournisseurs` | `fournisseurs-db` | 5432 | 5437 | `FOURNISSEURS_DB_USER` |
| `finance` | `finance-db` | 5432 | 5438 | `FINANCE_DB_USER` |
| `analytics` | `analytics-db` | 5432 | 5439 | `ANALYTICS_DB_USER` |
| `agents_ia` | `agents-ia-db` | 5432 | 5440 | `AGENTS_IA_DB_USER` |
| `keycloak` (nom défini dans `KC_DB_NAME`) | `keycloak-db` | 5432 | interne | `KC_DB_USER` |

Ouvrir [pgAdmin](http://localhost:5050) et se connecter avec `PGADMIN_DEFAULT_EMAIL` et `PGADMIN_DEFAULT_PASSWORD` définis dans `.env`. Les dix serveurs sont définis dans `docker/pgadmin/servers.json` avec les noms et utilisateurs par défaut. Lors de la première initialisation du volume pgAdmin, ils sont préenregistrés. Sur un volume pgAdmin préexistant, ajouter les nouveaux serveurs à partir du tableau ou importer leurs définitions avec l'outil Import/Export Servers. Saisir le mot de passe correspondant dans `.env` à la première connexion. Flyway crée les tables automatiquement au démarrage des services Java.

### Schéma métier (59 tables)

| Base | Tables métier |
| --- | --- |
| `utilisateurs` (5) | `users`, `employees`, `departments`, `addresses`, `audit_logs` |
| `catalogue` (2) | `products`, `categories` |
| `stock` (5) | `warehouses`, `stocks`, `stock_movements`, `stock_reservations`, `stock_alerts` |
| `commande` (9) | `customers`, `customer_addresses`, `orders`, `order_items`, `order_status_history`, `quotations`, `quotation_items`, `returns`, `return_items` |
| `fournisseurs` (8) | `suppliers`, `supplier_products`, `purchase_requests`, `purchase_request_items`, `purchase_orders`, `purchase_order_items`, `goods_receipts`, `goods_receipt_items` |
| `finance` (9) | `invoices`, `invoice_items`, `payments`, `expenses`, `expense_categories`, `accounts`, `journal_entries`, `journal_entry_lines`, `budgets` |
| `notification` (5) | `notifications`, `notification_templates`, `notification_preferences`, `notification_logs`, `device_tokens` |
| `analytics` (7) | `sales_metrics`, `product_metrics`, `inventory_metrics`, `financial_metrics`, `supplier_metrics`, `reports`, `kpi_definitions` |
| `agents_ia` (9) | `agents`, `conversations`, `messages`, `agent_executions`, `tool_executions`, `documents`, `document_chunks`, `ai_recommendations`, `ai_feedback` |

Les migrations préservent les profils en renommant `user_profiles` en `users` et recopient les stocks existants vers `stocks` dans un entrepôt de référence. `stock_items_legacy` conserve les anciennes données. Les SKU historiques sans identifiant Catalogue restent utilisables jusqu'à leur association à un produit.

Les schémas techniques comprennent `outbox_events` pour les producteurs, `processed_events` pour les consommateurs, `idempotency_keys` pour les opérations métier sensibles et l'historique Flyway automatique de chaque base. Les tables préparent les futurs flux Kafka. Le stockage des embeddings utilise un tableau de flottants PostgreSQL, en attendant une migration vers pgvector destinée à la recherche vectorielle. Les nouveaux services exposent un ping public et possèdent la structure Java nécessaire aux futurs cas d'usage. Les opérations CRUD, le traitement Kafka et l'exécution Spring AI seront implémentés dans leurs sprints métier.

Les services Java lancés depuis la racine lisent également le fichier `.env` pour le profil PostgreSQL. Des variables d'environnement explicites permettent de remplacer ces valeurs, notamment pour une installation distante. Enregistrer les paramètres de base sous forme de valeurs simples (sans guillemets) dans `.env`.

## Cache Redis

Catalogue utilise Redis pour mettre en cache la liste des produits pendant 15 secondes (`smart-enterprise:catalogue:products:v1`). Analytics conserve également le tableau de bord agrégé pendant 15 secondes (`smart-enterprise:analytics:dashboard:v1`), ce qui évite de répéter les appels OpenFeign lors de consultations rapprochées. Les données métier restent enregistrées dans leurs bases PostgreSQL respectives. Les vérifications de disponibilité continuent à interroger Stock directement. Le bouton Actualiser et l'enregistrement d'une entrée de stock forcent Analytics à recalculer le résultat en appelant les services métier (`GET /api/analytics/dashboard?refresh=true`).

Ajouter `REDIS_PASSWORD` au fichier `.env` si ce paramètre est absent, avec un mot de passe propre à l'installation. Depuis la racine du projet, démarrer Redis seul ou avec les autres conteneurs.

```powershell
docker compose up -d --wait redis
docker compose exec redis redis-cli ping
```

Le port local est `6379`. Les variables `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD`, `CATALOGUE_CACHE_TTL_SECONDS` et `ANALYTICS_CACHE_TTL_SECONDS` peuvent être renseignées dans `.env`. Utiliser un mot de passe Redis sur une installation distante et restreindre l'accès réseau. Le cache local n'utilise pas de volume persistant. Si Redis est indisponible, Catalogue continue à lire PostgreSQL et Analytics continue à interroger les services via OpenFeign. Le profil H2 `local` désactive les caches. Les variables `CATALOGUE_CACHE_ENABLED=false` et `ANALYTICS_CACHE_ENABLED=false` permettent de les désactiver séparément.

Après avoir consulté le tableau de bord, vérifier la clé dans Redis.

```powershell
docker compose exec redis redis-cli TTL smart-enterprise:catalogue:products:v1
docker compose exec redis redis-cli TTL smart-enterprise:analytics:dashboard:v1
```

## Frontend Angular

Le dossier [frontend/](frontend/) contient une application Angular avec sa propre configuration npm. Depuis la racine, lancer `cd frontend`, puis `npm ci` et `npm start`. Le serveur de développement écoute sur le port 4200 et transmet les requêtes `/api/**` à la passerelle sur le port 8080.

### Tableau de bord synchronisé

Le frontend charge `GET /api/analytics/dashboard` via la Gateway et actualise les données toutes les 30 secondes lorsque l'espace de travail est affiché. Le service Analytics agrège les informations métier via OpenFeign en relayant le jeton Keycloak.

| API | Source PostgreSQL |
| --- | --- |
| `GET /api/catalogue/products` | Catalogue : produits, catégories et statut |
| `GET /api/stock/dashboard` | Stock : quantités disponibles par entrepôt, seuils et mouvements sur sept jours (UTC) |
| `GET /api/commandes` | Commandes : clients, articles et statuts |
| `POST /api/stock/entries` | Entrée sur une position de stock existante, quantité et mouvement enregistrés dans une seule transaction |
| `POST /api/commandes/verification-stock` | Disponibilité actuelle vérifiée via OpenFeign |

Le tableau affiche les données présentes dans les bases, y compris les états vides. Actualiser permet de récupérer les modifications faites dans les bases ou les API. Pour l'entrée de stock, le produit doit déjà disposer d'une position dans un entrepôt. La confirmation et la réservation de commande demeurent des cas d'usage métier à implémenter ; le formulaire actuel vérifie la disponibilité réellement sans créer de commande fictive.

## Stock AI Agent (première version)

L’assistant du dashboard et la page Agent de stock utilisent désormais `POST /api/agents/stock/ask` via la Gateway. `service-agents-ia` orchestre Spring AI 2.1.1 et les appels OpenFeign vers Stock. Les trois outils disponibles consultent une quantité par SKU, les références en rupture ou sous seuil et les quantités par entrepôt. Les calculs utilisent les quantités métier après déduction des réservations.

Installer Ollama, démarrer le serveur local et télécharger le modèle compatible avec le Tool Calling. Ollama exécute le modèle sur la machine locale et ne demande pas de clé API.

```powershell
ollama serve
```

Depuis un autre terminal :

```powershell
ollama pull qwen2.5:1.5b
ollama list
```

Renseigner ces variables dans le fichier `.env` local (ignoré par Git). Si Ollama est déjà lancé, il suffit de vérifier que le modèle est présent. Le service peut être démarré avec `STOCK_AI_PROVIDER=none` pour désactiver l'agent.

```dotenv
STOCK_AI_PROVIDER=ollama
STOCK_AI_MODEL=qwen2.5:1.5b
OLLAMA_BASE_URL=http://localhost:11434
OLLAMA_CONTEXT_SIZE=2048
```

Compiler `mvn -pl service-agents-ia -am package`, démarrer ou redémarrer `service-agents-ia` (port 8089) et vérifier que Stock, Discovery, Gateway et Keycloak sont démarrés. Dans Angular, ouvrir Agent de stock et essayer `Quel est le stock disponible de DEMO-001 ?`, `Quels produits sont en rupture ?` ou `Dans quel entrepôt se trouve DEMO-001 ?` avec une référence réellement présente en base.

L'API nécessite un JWT Keycloak avec le rôle USER ou ADMIN. Le jeton de la session est relayé uniquement vers Stock dans le contexte serveur des outils. Les outils n'exposent que des lectures. Les conversations persistantes, la recherche RAG, les ventes, les fournisseurs et les événements Kafka font partie des évolutions suivantes.

## Authentification et autorisation (Keycloak + OAuth2/OIDC)

Le socle d’authentification est désormais basé sur Keycloak, OAuth 2.0 Authorization Code + PKCE (S256), et des API Spring Boot protégées en Resource Server JWT.

### Ce qui est en place

- **Keycloak**: realm `smart-enterprise`, client public SPA, inscription activée, vérification email activée, mot de passe oublié activé, protection brute-force activée.
- **Spring Security**: validation JWT (signature/JWKS, issuer, audience, expiration), RBAC (`USER`, `ADMIN`), sécurité stateless, réponses 401/403 JSON.
- **API Gateway + microservices sensibles**: sécurité appliquée au niveau gateway **et** dans `service-stock`, `service-commande`, `service-utilisateurs`.
- **Frontend Angular**: intégration Keycloak JS, garde d’authentification, garde par rôle, interceptor Bearer token uniquement vers URLs API de confiance, renouvellement automatique.
- **Provisioning utilisateur métier**: `service-utilisateurs` utilise le `sub` et les informations signées du JWT. Le courriel doit être vérifié et les données transmises doivent correspondre aux claims. Les credentials restent dans Keycloak.

### Démarrage local (manuel avec PostgreSQL)

1. Ouvrir Docker Desktop. Depuis la racine, créer `.env` si le fichier est absent, puis renseigner les identifiants Keycloak, PostgreSQL et pgAdmin. Pour une installation existante, ajouter les nouvelles variables des bases métier de `.env.example` au fichier `.env`. Les paramètres SMTP de l'exemple utilisent Mailpit pour les courriels locaux.
   ```powershell
   if (-not (Test-Path .env)) { Copy-Item .env.example .env }
   notepad .env
   ```
2. Démarrer PostgreSQL, pgAdmin, Redis, Keycloak et Mailpit, puis attendre que Keycloak soit prêt. Pour une installation Keycloak ayant utilisé H2, suivre d'abord la procédure de migration ci-dessous afin de conserver les comptes.
   ```powershell
   docker compose up -d --wait
   ```
3. Compiler les services:
   ```powershell
   mvn clean package
   ```
4. Lancer les services dans des terminaux distincts depuis la racine, dans cet ordre. Attendre que les services précédents soient prêts.
   ```powershell
   java -jar service-discovery/target/service-discovery-0.0.1-SNAPSHOT.jar
   java -jar config-server/target/config-server-0.0.1-SNAPSHOT.jar
   java -jar service-utilisateurs/target/service-utilisateurs-0.0.1-SNAPSHOT.jar
   java -jar service-catalogue/target/service-catalogue-0.0.1-SNAPSHOT.jar
   java -jar service-stock/target/service-stock-0.0.1-SNAPSHOT.jar
   java -jar service-commande/target/service-commande-0.0.1-SNAPSHOT.jar
   java -jar service-notification/target/service-notification-0.0.1-SNAPSHOT.jar
   java -jar service-fournisseurs/target/service-fournisseurs-0.0.1-SNAPSHOT.jar
   java -jar service-finance/target/service-finance-0.0.1-SNAPSHOT.jar
   java -jar service-analytics/target/service-analytics-0.0.1-SNAPSHOT.jar
   java -jar service-agents-ia/target/service-agents-ia-0.0.1-SNAPSHOT.jar
   java -jar api-gateway/target/api-gateway-0.0.1-SNAPSHOT.jar
   ```
5. Démarrer le frontend:
   ```powershell
   cd frontend
   npm ci
   npm start
   ```
6. Ouvrir `http://localhost:4200/auth/register`, créer un compte, puis ouvrir le message de vérification dans Mailpit à `http://localhost:8025`. Cliquer sur le lien pour valider le courriel et terminer la connexion.

La console d'administration Keycloak est disponible à `http://localhost:9000/admin/`. Utiliser le compte bootstrap du fichier `.env` pour administrer le realm `smart-enterprise` et attribuer le rôle `ADMIN` à un utilisateur autorisé.

Un realm déjà importé dans une base possède sa propre configuration. Pour conserver ses utilisateurs et appliquer les changements, modifier les paramètres SMTP, les URLs du client `smart-enterprise-spa` et son scope par défaut `basic` depuis la console d'administration. Keycloak ignore l'import au démarrage si le realm existe.

### Migration d'un Keycloak local H2 existant

L'ancien volume `plateformegestiondentreprise_keycloak-dev-data` conserve la base H2. Si des comptes existent déjà dans ce volume, exporter ses realms et utilisateurs à l'arrêt, puis importer l'export dans une base PostgreSQL Keycloak vide avant de démarrer le serveur. Les commandes suivantes utilisent le nom de projet Docker Compose par défaut du dépôt. L'export contient des données sensibles et reste dans l'ancien volume local.

```powershell
docker compose up -d --wait keycloak-db
docker compose stop keycloak
docker run --rm -v plateformegestiondentreprise_keycloak-dev-data:/opt/keycloak/data quay.io/keycloak/keycloak:26.0.7 export --db=dev-file --dir /opt/keycloak/data/postgres-migration --users different_files
docker compose run --rm --no-deps --entrypoint /bin/bash -v plateformegestiondentreprise_keycloak-dev-data:/opt/keycloak/migration-source:ro keycloak -ec 'unset KC_BOOTSTRAP_ADMIN_USERNAME KC_BOOTSTRAP_ADMIN_PASSWORD; exec /opt/keycloak/bin/kc.sh import --dir /opt/keycloak/migration-source/postgres-migration --override=false'
docker compose up -d --wait
```

Vérifier le nombre d'utilisateurs et les rôles dans la console Keycloak. Les sessions actives devront se reconnecter. Conserver le volume H2 jusqu'à validation de la migration.

### Production (PostgreSQL Keycloak)

Le fichier `docker-compose.prod.yml` déploie Keycloak avec PostgreSQL. Préparer un fichier `.env.prod` à partir de `.env.example`, avec les secrets, les URLs HTTPS publiques `KEYCLOAK_HOSTNAME` et `APP_BASE_URL`, le serveur SMTP réel et `SMTP_AUTH=true`. Le port HTTP de Keycloak est lié à la boucle locale sur l'hôte. Un reverse proxy HTTPS sur cet hôte termine TLS, transmet les requêtes vers `127.0.0.1:9000` et remplace les en-têtes X-Forwarded.

```powershell
docker compose --env-file .env.prod -f docker-compose.prod.yml up -d --wait
```

Configurer les services Java avec `KEYCLOAK_ISSUER_URI` (URL HTTPS publique suivie de `/realms/smart-enterprise`) et `CORS_ALLOWED_ORIGINS` (URL HTTPS du frontend). Dans le frontend déployé, renseigner `auth-config.js` avec l'URL publique Keycloak et les URLs API de confiance. La passerelle doit être accessible derrière le chemin `/api` du frontend ou via une URL HTTPS autorisée.

### Notes de sécurité

- Ne jamais exposer de secrets dans le frontend.
- Ne pas utiliser d’origines CORS ou redirect URIs wildcard en production.
- Forcer HTTPS en production.
- Conserver les rôles privilégiés (`ADMIN`) hors auto-attribution.
- Les mots de passe et hashing sont uniquement gérés par Keycloak.

## Plan de livraison

| Sprint | Modules concernés | Critère d’acceptation |
| --- | --- | --- |
| 1 · Socle et disponibilité | Discovery, Config, Gateway, Stock, Commande | La passerelle consulte le stock via Commande et Feign, avec des réponses distinctes pour la rupture, la référence inconnue et le service indisponible. |
| 2 · Catalogue, comptes et interface Angular | Catalogue, Utilisateurs, Gateway, frontend | Un utilisateur authentifié consulte les produits et leur disponibilité selon son rôle. |
| 3 · Commandes et notifications | Commande, Stock, Notification | Une commande réserve le stock sans survente et produit un événement Kafka pouvant être traité sans envoi en double. |
| 4 · Premier micro-agent IA | Stock, `service-agents-ia`, Analytics | L’agent explique les stocks critiques à partir des données de l’API de stock. |
| 5 · Extension des domaines | Fournisseurs, Finance, Analytics et agents spécialisés | Les données métier alimentent les agents de ventes, finances et documents, puis le superviseur coordonne les demandes qui couvrent plusieurs domaines. |

Chaque tâche précise le module responsable, le contrat API ou événementiel touché et le résultat à démontrer en revue de sprint.
