# Plateforme de gestion d’entreprise

Le dépôt Maven regroupe huit applications Spring Boot. Chaque application possède son propre `pom.xml`, sa classe de démarrage et sa configuration. La racine centralise les versions et permet de tester tous les modules ensemble.

| Module | Port local | Responsabilité | État |
| --- | --- | --- | --- |
| `service-discovery` | 8761 | Annuaire Eureka | Opérationnel |
| `config-server` | 8888 | Distribution de la configuration depuis `config-repo/` | Opérationnel |
| `api-gateway` | 8080 | Point d’entrée HTTP et routage vers les services | Routes stock et commandes |
| `service-catalogue` | 8081 | Fiches produit et catégories | Squelette |
| `service-stock` | 8082 | Quantités en stock par référence | Lecture du stock |
| `service-commande` | 8083 | Vérification de la disponibilité, puis gestion des commandes | Vérification via OpenFeign |
| `service-utilisateurs` | 8084 | Profils, rôles et droits métier | Squelette |
| `service-notification` | 8085 | Notifications et suivi des envois | Squelette |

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

La vérification est en lecture seule. La réservation du stock et la création d’une commande sont prévues dans le backlog.

## Démarrage local sous Windows

À la racine, avec Java 17 ou supérieur et Maven installé.

```powershell
mvn package
```

Lancer les commandes suivantes dans des terminaux distincts, depuis la racine. Le Config Server lit le dossier `config-repo/` relatif au répertoire de lancement.

```powershell
java -jar service-discovery/target/service-discovery-0.0.1-SNAPSHOT.jar
java -jar config-server/target/config-server-0.0.1-SNAPSHOT.jar
java -jar service-stock/target/service-stock-0.0.1-SNAPSHOT.jar
java -jar service-commande/target/service-commande-0.0.1-SNAPSHOT.jar
java -jar api-gateway/target/api-gateway-0.0.1-SNAPSHOT.jar
```

Quand `SERVICE-STOCK` et `SERVICE-COMMANDE` apparaissent dans Eureka sur le port 8761, appeler la passerelle.

```powershell
Invoke-RestMethod http://localhost:8080/api/stock/DEMO-001

$demande = @{ sku = 'DEMO-001'; quantite = 3 } | ConvertTo-Json -Compress
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/commandes/verification-stock -ContentType 'application/json' -Body $demande
```

Le profil local du stock utilise H2 en mémoire et charge deux références de démonstration. Pour utiliser MySQL, lancer le stock avec `SPRING_PROFILES_ACTIVE=mysql` et définir `STOCK_DB_URL`, `STOCK_DB_USER` et `STOCK_DB_PASSWORD`. Flyway applique alors uniquement la migration de schéma. Les URL de découverte et de configuration se règlent via `EUREKA_URL` et `CONFIG_SERVER_URL`.

## Frontend Angular

Le dossier [frontend/](frontend/) contient une application Angular avec sa propre configuration npm. Depuis la racine, lancer `cd frontend`, puis `npm ci` et `npm start`. Le serveur de développement écoute sur le port 4200 et transmet les requêtes `/api/**` à la passerelle sur le port 8080.

## Plan de livraison

| Sprint | Modules concernés | Critère d’acceptation |
| --- | --- | --- |
| 1 · Socle et disponibilité | Discovery, Config, Gateway, Stock, Commande | La passerelle consulte le stock via Commande et Feign, avec des réponses distinctes pour la rupture, la référence inconnue et le service indisponible. |
| 2 · Catalogue, comptes et interface Angular | Catalogue, Utilisateurs, Gateway, frontend | Un utilisateur authentifié consulte les produits et leur disponibilité selon son rôle. |
| 3 · Commandes et notifications | Commande, Stock, Notification | Une commande réserve le stock sans survente et produit un événement Kafka pouvant être traité sans envoi en double. |
| 4 · Premier micro-agent IA | Stock, futur service d’agents | L’agent explique les stocks critiques à partir des données de l’API de stock. |
| 5 · Extension des domaines | Fournisseurs, Finances et agents spécialisés | Les données métier alimentent les agents de ventes, finances et documents, puis le superviseur coordonne les demandes qui couvrent plusieurs domaines. |

Chaque tâche précise le module responsable, le contrat API ou événementiel touché et le résultat à démontrer en revue de sprint.
