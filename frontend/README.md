# Frontend Angular

Application Angular 21 en TypeScript, avec composants standalone, routage et styles SCSS. Elle partage le dépôt Git des microservices et se compile avec npm.

## Développement local

Depuis le dossier `frontend/`. L’installation a été vérifiée avec Node.js 22.14 et npm 11.21.3.

```powershell
npm ci
npm start
```

Ouvrir `http://localhost:4200`. En développement, les requêtes `/api/**` sont transmises à la passerelle Spring sur `http://localhost:8080`. Lancer la passerelle et les services nécessaires en suivant le README à la racine.

## Authentification

L’application frontend utilise Keycloak via `keycloak-js` avec Authorization Code Flow + PKCE.

- Page d’entrée: `http://localhost:4200/auth/login`
- Inscription: `http://localhost:4200/auth/register`
- Callback OIDC: `http://localhost:4200/auth/callback`

Les tokens sont conservés en mémoire uniquement et injectés par interceptor seulement vers les URLs API de confiance.

Pour déployer le build avec d'autres URLs, configurer le fichier public `auth-config.js` servi avant le code Angular, par exemple pour une passerelle exposée par le même domaine.

```javascript
globalThis.__SMART_ENTERPRISE_AUTH__ = {
  authority: 'https://auth.example.com',
  trustedApiBaseUrls: ['/api'],
};
```

Le tableau de bord affiche des données de démonstration. Les entrées de stock et les confirmations de commande modifient cet état en mémoire jusqu’au rechargement de la page. L’assistant répond par règles à partir du même inventaire.

Le dossier `src/app/core/layout/` contient la navigation et le thème. Les pages et leurs composants sont rangés par domaine dans `src/app/features/`. Les éléments d’interface réutilisables se trouvent dans `src/app/shared/`.

```powershell
npm test -- --watch=false
npm run build
```
