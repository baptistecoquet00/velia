# Contrat d'API Velia (mock serveur)

Base URL : `http://10.0.2.2:3000/` depuis l'émulateur Android (`http://localhost:3000/` depuis le PC).
Le mock serveur vit dans `Documents/velia-mock-server/` (TypeScript, `npm start`).

Conventions :
- JSON uniquement, champs en camelCase anglais, identiques aux modèles du domaine.
- Montants : nombres JSON, toujours **positifs** ; le sens est donné par `type` et `fromAccountId` / `toAccountId`.
- Dates : chaînes ISO 8601. `LocalDate` → `"2026-10-29"`, `LocalDateTime` → `"2026-10-29T14:32:00"` (heure locale, sans fuseau).
- Erreur : statut HTTP 4xx/5xx avec `{ "error": "message lisible" }` (message en français, affiché tel quel).
- Pas de jeton : l'app garde l'`id` de l'utilisateur connecté en session.

Compte de démo : identifiant client `0482193755`, code secret `123456` (Camille Martin, id 1).

## Objets

```ts
User         { id: number, lastName: string, firstName: string, clientId: string, email: string,
               phone: string, birthDate: LocalDate, status: string /* "Client Premium" */ }

Account      { id: number, ownerId: number, label: string /* "Compte courant" */, iban: string,
               balance: number, openDate: LocalDate, type: "CHECKING" | "SAVINGS",
               overdraftLimit: number | null /* CHECKING uniquement */ }

Card         { id: number, accountId: number, lastName: string, firstName: string, number: string /* 16 chiffres */,
               tier: string /* "Premium" */, expirationDate: LocalDate, spendingLimit: number, spentAmount: number,
               blocked: boolean, contactlessEnabled: boolean, onlinePaymentEnabled: boolean, foreignPaymentEnabled: boolean }

Operation    { id: number, fromAccountId: number | null, toAccountId: number | null, name: string,
               category: string /* "Courses", "Transport", "Logement", "Loisirs", "Salaire", "Virement"... */,
               label: string /* "Carte •4821", "Prélèvement · Énergie", "Virement reçu" */,
               amount: number, type: "EXPENSE" | "INCOME" | "TRANSFER", date: LocalDateTime }

Beneficiary  { userId: number, lastName: string, firstName: string, iban: string }

Transfer     { id: number, fromAccountId: number, toUserId: number, beneficiaryName: string, iban: string,
               amount: number, reason: string, type: "INSTANT" | "STANDARD" | "SCHEDULED", date: LocalDateTime }

Budget       { month: string /* "2026-10" */, monthlyLimit: number,
               categories: [{ category: string, limit: number }] }

Notification { id: number, fromAccountId: number | null, date: LocalDateTime,
               type: "SECURITY" | "OPERATION", title: string, message: string, read: boolean }
```

Les valeurs affichées (`label`, `category`, `name`, `title`, `message`, `status`) restent en français : ce sont des données, pas du code.

## Routes

| Méthode | Route | Corps | Réponse |
|---|---|---|---|
| POST | `/auth/login` | `{ clientId, secretCode }` (chaînes) | `User`, ou 401 |
| GET | `/users/:id` | | `User` |
| PATCH | `/users/:id` | `{ email?, phone? }` | `User` |
| GET | `/users/:id/accounts` | | `Account[]` |
| GET | `/accounts/:id/operations` | query optionnelle `type`, `q` | `Operation[]` (plus récente d'abord) |
| GET | `/users/:id/cards` | | `Card[]` |
| PATCH | `/cards/:id` | `{ blocked?, spendingLimit?, contactlessEnabled?, onlinePaymentEnabled?, foreignPaymentEnabled? }` | `Card` |
| GET | `/cards/:id/code` | | `{ code: "4821" }` |
| GET | `/users/:id/beneficiaries` | | `Beneficiary[]` (récents d'abord) |
| POST | `/transfers` | `{ fromAccountId, toUserId, amount, reason, type }` | `Transfer` (201) ; débite le compte, crée l'opération et une notification ; 422 si solde + découvert insuffisant |
| GET | `/transfers/:id` | | `Transfer` |
| GET | `/users/:id/budget` | | `Budget` du mois courant |
| GET | `/users/:id/notifications` | | `Notification[]` (plus récente d'abord) |
| POST | `/users/:id/notifications/read-all` | | 204 |

Le dépensé par catégorie n'est pas renvoyé : l'app le calcule à partir des opérations `EXPENSE` du mois (use case du domaine `operation`).
