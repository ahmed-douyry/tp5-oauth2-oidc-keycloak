# TP Keycloak 19 — Spring microservices + Angular

Projet de démonstration pour les deux parties du sujet. Le dossier `keycloak` contient un realm importable ; `postman` contient les requêtes OAuth2 ; les services Spring exposent un inventaire et des commandes protégés ; Angular fournit une interface OIDC.

## Prérequis et démarrage

- Docker Engine et Docker Compose, avec environ 2 Go de mémoire disponibles.
- Depuis ce dossier : `docker compose up --build`.
- Console Keycloak : <http://localhost:8080> (`admin` / `admin`).
- Application : <http://localhost:4200>.
- Arrêt : `docker compose down`. Les données de ce TP sont en mémoire ; l’import du realm se rejoue au redémarrage.

L’image `quay.io/keycloak/keycloak:19.0.3` télécharge Keycloak 19.0.3 lors du premier démarrage. Si une installation locale est exigée, télécharger la distribution 19.0.3 depuis les archives officielles de Keycloak et lancer `bin/kc.sh start-dev --import-realm` après avoir placé `keycloak/realm-demo.json` dans `data/import/` et défini `KEYCLOAK_ADMIN=admin`, `KEYCLOAK_ADMIN_PASSWORD=admin`.

## Partie 1 — opérations dans Keycloak

L’import crée le realm **sdia**, les clients **angular-app** (public, authorization code + PKCE) et **postman-client** (confidentiel, secret de démonstration `postman-secret-demo`), les rôles de realm **USER** et **ADMIN**, et les utilisateurs suivants :

| Utilisateur | Mot de passe de démonstration | Rôles |
|---|---|---|
| `alice` | `Alice123!` | USER |
| `admin-sdia` | `Admin123!` | USER, ADMIN |

Dans la console, sélectionner `sdia` puis vérifier **Clients**, **Realm roles**, **Users → Role mapping**. L’admin initial appartient au realm `master` et sert seulement à administrer Keycloak.

Importer `postman/SDIA-Keycloak.postman_collection.json` dans Postman et exécuter dans l’ordre :

1. **Mot de passe** : `grant_type=password`, identifiants d’Alice. La réponse fournit `access_token` et `refresh_token`.
2. Ouvrir **Postman Console** : le script affiche le payload des deux JWT. Comparer `typ`, `iss`, `sub`, `aud`, `azp`, `iat`, `exp`, `realm_access.roles`. Le JWT d’accès est destiné aux API ; le refresh token sert uniquement à obtenir un nouveau jeton. Le script décode le payload pour observation ; ce décodage ne valide pas la signature.
3. **Refresh Token** : utilise le `refresh_token` enregistré à l’étape 1 et récupère un nouvel access token. Le refresh token peut aussi être renouvelé : utiliser la dernière valeur reçue.
4. **Client ID et Client Secret** : `grant_type=client_credentials`. Le sujet du JWT représente le compte de service, pas Alice. Aucun refresh token n’est garanti pour ce flux.
5. **Mot de passe (admin-sdia)** puis tester les endpoints POST.

La saisie d’un mot de passe dans le flux `password` est uniquement destinée à l’exercice Postman. L’application Angular utilise le flux `authorization_code` avec PKCE. Les secrets et mots de passe fournis sont des valeurs de TP à changer hors d’un environnement local.

### Modifier les durées des jetons

Dans `sdia` → **Realm settings** → **Tokens**, changer **Access Token Lifespan** (initialement 5 minutes), **SSO Session Idle** (30 minutes) et **SSO Session Max** (10 heures). Pour un réglage propre au client, ouvrir **Clients → postman-client → Advanced** et définir les durées disponibles. Enregistrer, refaire une authentification et comparer `exp - iat` dans le JWT ; un jeton déjà émis garde sa durée initiale. Le refresh token dépend également des paramètres de session. Pour rejouer l’import avec des réglages modifiés dans le JSON, supprimer d’abord le conteneur et ses données (`docker compose down -v` si un volume persistant a été ajouté).

## Partie 2 — architecture et droits

```text
Navigateur Angular :4200 ── OIDC/PKCE ──> Keycloak :8080
       │ Access Token JWT                    │ clés publiques JWKS
       ├── GET/POST /api/products ──> products-service :8081
       └── GET/POST /api/orders   ──> orders-service :8082
```

Chaque API vérifie la signature et l’émetteur du JWT avec Spring Security, puis extrait `realm_access.roles`. `GET` demande USER ou ADMIN ; `POST` demande ADMIN. Les produits et commandes sont enregistrés dans deux bases H2 en mémoire, initialisées avec des exemples et réinitialisées au redémarrage. Le service Order appelle Inventory par OpenFeign et transmet le même JWT dans l’en-tête `Authorization` pour enrichir les lignes de commande. L’interface montre les pages produits et commandes, y compris le détail et les formulaires de création réservés aux admins.

| Vérification | Résultat attendu |
|---|---|
| GET sans jeton | 401 |
| GET avec JWT d’Alice | 200 |
| POST avec JWT d’Alice | 403 |
| POST avec JWT d’admin-sdia | 201 |
| Jeton expiré ou altéré | 401 |

Les services peuvent aussi être lancés localement avec `mvn spring-boot:run` dans leurs dossiers, après le démarrage de Keycloak. L’interface se lance avec `npm install && npm start` dans `frontend`.

## Limites de cette démonstration

Le mode `start-dev`, les identifiants de démonstration et les bases H2 en mémoire conviennent uniquement au TP. En production, utiliser HTTPS, une base persistante, des secrets hors du dépôt, un paramétrage CORS/hostname adapté et une politique d’audience pour les API.

## Sources

- [Documentation officielle Keycloak : conteneurs et import de realm](https://www.keycloak.org/server/containers)
- [Documentation officielle Keycloak : import et export](https://www.keycloak.org/server/importExport)
- Vidéos du sujet : [partie 1](https://www.youtube.com/watch?v=GkdfhMiok3c), [partie 2A](https://www.youtube.com/watch?v=33B_nQgQaSs), [partie 2B](https://www.youtube.com/watch?v=YQRYMKbfJTA)

Les pages YouTube n’étaient pas accessibles dans l’environnement de réalisation ; la correspondance est basée sur les étapes écrites du sujet.

## Correspondance avec le dépôt fourni

Le [dépôt de Hafssa Miftah Idrissi](https://github.com/Hafssa-MI/S-curit-des-syst-mes-distribu-s---Oauth2-OIDC-Keycloak) a servi de référence pour la structure fonctionnelle : Inventory Service, Order Service, H2/JPA, OpenFeign avec transmission du JWT, Angular et Keycloak 19. Ce projet est une implémentation distincte avec ses propres fichiers et un démarrage Docker Compose.
