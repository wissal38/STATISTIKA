# 🔐 STATISTIKA — Guide Authentification Angular 17

## Structure des fichiers auth

```
src/app/
├── core/
│   ├── models/
│   │   └── user.model.ts          ← Interfaces User, AuthResponse, LoginRequest
│   ├── services/
│   │   └── auth.service.ts        ← Service principal (login/logout/refresh/signals)
│   ├── guards/
│   │   └── auth.guard.ts          ← authGuard + adminGuard + guestGuard
│   └── interceptors/
│       └── jwt.interceptor.ts     ← Injection Bearer token + auto-refresh 401
├── features/
│   └── auth/
│       └── login.component.ts     ← Page login (formulaire + validation + démo)
└── environments/
    ├── environment.ts             ← apiUrl dev (localhost:8080)
    └── environment.prod.ts        ← apiUrl prod (statistika.ommp.tn)
```

## Configuration des secrets

Avant de lancer le backend, définissez localement une valeur forte pour
`JWT_SECRET`; ne la stockez pas dans Git. Pour créer les comptes de démonstration
locaux, définissez aussi `INITIAL_USERS_PASSWORD`. Sans cette variable, aucun
compte de démonstration n'est créé. Les comptes d'exemple utilisent des adresses
`example.invalid`; configurez des comptes et mots de passe distincts pour tout
environnement réel.

## Flux d'authentification

```
[Login Page]
    ↓ POST /api/auth/login { email, motDePasse }
[Spring Boot]
    ↓ { accessToken, refreshToken, user, expiresIn }
[AuthService.saveSession()]
    ↓ Stocke dans localStorage + signal currentUser
[Router → /dashboard]

-- Chaque requête HTTP --
[JWT Interceptor]
    ↓ Ajoute Header: Authorization: Bearer <token>
[API Spring Boot]
    ↓ 401 Token expiré ?
[Interceptor → refreshAccessToken()]
    ↓ POST /api/auth/refresh
[Nouveau token → relance la requête]
```

## Guards utilisés dans app.routes.ts

- `authGuard`  → toutes les routes protégées
- `adminGuard` → /validation et /utilisateurs (DED uniquement)
- `guestGuard` → /login (redirige vers dashboard si déjà connecté)

## Endpoints Spring Boot attendus

```
POST /api/auth/login    → AuthResponse
POST /api/auth/refresh  → AuthResponse
POST /api/auth/logout   → 200 OK
```

## Lancer le projet

```bash
cd statistika-frontend
npm install
ng serve
# → http://localhost:4200
```

## Désactiver les comptes démo (production)

Dans `login.component.ts`, ligne :
```typescript
showDemo = true;   // ← mettre false
```
