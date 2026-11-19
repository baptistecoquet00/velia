# Contrat d'API Velia (mock serveur)

Base URL : `http://10.0.2.2:3000/` depuis l'émulateur Android (`http://localhost:3000/` depuis le PC).
Le mock serveur vit dans `Documents/velia-mock-server/` (TypeScript, `npm start`).

Conventions :
- JSON uniquement, champs en camelCase français comme le modèle métier.
- Montants : nombres JSON (`2850.00`), toujours **positifs** ; le sens est donné par `type` et `fromAccountId`/`toAccountId`.
- Dates : chaînes ISO 8601. `LocalDate` → `"2026-10-29"`, `LocalDateTime` → `"2026-10-29T14:32:00"` (heure locale, sans fuseau).
- Erreur : statut HTTP 4xx/5xx avec `{ "error": "message lisible" }`.
- Pas d'authentification par jeton : l'app garde l'`id` de l'utilisateur connecté en session.

Compte de démo : identifiant client `0482193755`, code secret `123456` (Camille Martin, id 1).

## Objets

```ts
User         { id: number, nom: string, prenom: string, idClient: string, email: string,
               telephone: string, dateNaissance: LocalDate, statut: string /* "Client Premium" */ }

Account      { id: number, ownerId: number, libelle: string /* "Compte courant" */, iban: string,
               soldeTotal: number, openDate: LocalDate, type: "COURANT" | "EPARGNE",
               decouvertAutorise: number | null /* seulement si COURANT */ }

Card         { id: number, accountId: number, nom: string, prenom: string, numero: string /* 16 chiffres */,
               gamme: string /* "Premium" */, dateExpiration: LocalDate, plafond: number, plafondUtilise: number,
               bloquee: boolean, paiementSansContact: boolean, paiementEnLigne: boolean, paiementEtranger: boolean }

Operation    { id: number, fromAccountId: number | null, toAccountId: number | null, nom: string,
               categorie: string /* "Courses", "Transport", "Logement", "Loisirs", "Salaire", "Virement"... */,
               libelle: string /* sous-titre : "Carte •4821", "Prélèvement · Énergie", "Virement reçu" */,
               montant: number, type: "DEPENSE" | "REVENU" | "VIREMENT", date: LocalDateTime }

Beneficiaire { userId: number, nom: string, prenom: string, iban: string }

Virement     { id: number, fromAccountId: number, toUserId: number, beneficiaireNom: string, iban: string,
               montant: number, motif: string, type: "INSTANTANE" | "CLASSIQUE" | "DIFFERE", date: LocalDateTime }

Budget       { mois: string /* "2026-10" */, plafondMensuel: number,
               categories: [{ categorie: string, plafond: number }] }

Notification { id: number, fromAccountId: number | null, date: LocalDateTime,
               type: "SECURITE" | "OPERATION", titre: string, message: string, lue: boolean }
```

## Routes

| Méthode | Route | Corps | Réponse |
|---|---|---|---|
| POST | `/auth/login` | `{ idClient, codeSecret }` (chaînes) | `User`, ou 401 |
| GET | `/users/:id` | | `User` |
| PATCH | `/users/:id` | `{ email?, telephone? }` | `User` |
| GET | `/users/:id/accounts` | | `Account[]` (courant en premier) |
| GET | `/accounts/:id/operations` | query optionnelle `type`, `q` | `Operation[]` (plus récente d'abord) |
| GET | `/users/:id/cards` | | `Card[]` |
| PATCH | `/cards/:id` | `{ bloquee?, plafond?, paiementSansContact?, paiementEnLigne?, paiementEtranger? }` | `Card` |
| GET | `/cards/:id/code` | | `{ code: "4821" }` |
| GET | `/users/:id/beneficiaires` | | `Beneficiaire[]` (récents d'abord) |
| POST | `/virements` | `{ fromAccountId, toUserId, montant, motif, type }` | `Virement` (201) ; débite le compte, crée l'opération et une notification ; 422 si solde + découvert insuffisant |
| GET | `/virements/:id` | | `Virement` |
| GET | `/users/:id/budget` | | `Budget` du mois courant |
| GET | `/users/:id/notifications` | | `Notification[]` (plus récente d'abord) |
| POST | `/users/:id/notifications/read-all` | | 204 |

Le budget dépensé par catégorie n'est pas renvoyé par le serveur : l'app le calcule à partir des opérations `DEPENSE` du mois (use case du domaine `operation`).
