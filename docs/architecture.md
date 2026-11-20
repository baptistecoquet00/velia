# Architecture Velia

## Screaming architecture

Le code est rangé **par feature métier**, pas par couche technique : en ouvrant `com.velia.velia`, on lit ce que fait l'app.

```
com.velia.velia
├── core/            socle partagé, sans métier
│   ├── theme/       couleurs, typo Manrope, VeliaTheme
│   ├── component/   VeliaHeader, VeliaPrimaryButton, VeliaTextField, VeliaAvatar, VeliaSectionHeader, VeliaAmountText…
│   ├── format/      montants "12 480,35 €", dates "Aujourd'hui", IBAN masqué
│   ├── network/     ApiClient (Retrofit), safeApiCall
│   ├── session/     SessionStateFlow : utilisateur connecté
│   ├── di/          AppContainer + veliaViewModel { }
│   ├── ui/          LoadState
│   └── navigation/  routes, barre d'onglets, VeliaNavHost
├── user/            connexion, profil
├── account/         accueil, comptes
├── card/            ma carte
├── transfer/        virement, confirmation
├── operation/       historique, budget
└── notification/    notifications
```

Chaque feature a toujours les trois mêmes dossiers :

| Dossier | Contenu |
|---|---|
| `data/` | `XxxApi` (interface Retrofit), `XxxDto` + mapper `toDomain()`, `XxxRepository.kt` (interface) et `RemoteXxxRepository.kt` (implémentation), chacun dans son propre fichier |
| `domain/` | `model/` (data classes et enums métier), `stateflow/` (état métier observable), `usecase/` (une classe par action, `operator fun invoke`) |
| `ui/` | `XxxRoute` (point d'entrée appelé par la navigation), `XxxViewModel`, `component/` (composables sans état : `XxxContent` + morceaux), previews |

Règles de dépendance :
- `ui` → `domain` → `data` (dans la feature) ; `core` ne dépend d'aucune feature.
- Une feature peut utiliser le `domain/model` et le `XxxRepository` (interface `data`) d'une autre feature : `account` lit les opérations via `OperationRepository`, `transfer` lit les comptes via `AccountRepository`. Jamais son `ui`.
- Les composables `XxxContent` ne reçoivent que des valeurs et des lambdas : prévisualisables, testables, sans ViewModel.

## StateFlow métier

L'état métier d'une feature est exposé par une interface en lecture seule, et modifié uniquement via sa version mutable (pattern hérité du premier login, commit `cee81b9`) :

```kotlin
interface CardStateFlow { val card: StateFlow<Card?> }

interface MutableCardStateFlow : CardStateFlow {
    fun set(card: Card)
    fun toggleContactless()
    fun asCardStateFlow(): CardStateFlow = ReadOnlyCardStateFlow(this)
}

private class ReadOnlyCardStateFlow(d: CardStateFlow) : CardStateFlow by d
private class CardStateFlowImpl : MutableCardStateFlow { /* MutableStateFlow privé + update { } */ }
fun mutableCardStateFlow(): MutableCardStateFlow = CardStateFlowImpl()
```

Tout le code (classes, fonctions, variables, champs JSON) est en anglais ; seuls les textes affichés sont en français. Aucun commentaire dans le code.

Les règles métier (validation d'un code à 6 chiffres, montant d'un virement, calcul du budget…) vivent dans le domaine (stateflow ou use case), pas dans le composable.

## Injection

Pas de framework : `VeliaApplication.container` (`AppContainer`) fournit `retrofit` et `session`. Chaque feature construit ce dont elle a besoin dans sa `Route` :

```kotlin
val vm = veliaViewModel { c ->
    CardViewModel(GetCardUseCase(RemoteCardRepository(c.retrofit.create(CardApi::class.java))), c.session)
}
```

## Réseau

Le contrat d'API est dans [`api.md`](api.md). Les DTO gardent les dates en `String` et les montants en `BigDecimal` ; la conversion vers le domaine se fait dans `toDomain()` (helpers `core/format/Dates.kt`). Les appels passent par `safeApiCall { }` qui renvoie un `Result` avec un message lisible.

## Git (trunk-based)

- `main` est le tronc, toujours compilable.
- Une branche courte par sujet (`feat/card`, `fix/login`…), mergée dans `main` dès que ça compile et que les tests passent, puis supprimée.
- Commits conventionnels en anglais : `feat(card): add card controls`.
