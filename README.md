# Velia

COQUET Baptiste
DANTHON Paulyn

Application bancaire mobile en Kotlin et Jetpack Compose : connexion, accueil, carte, virement, historique, profil, budget et notifications.

## Lancer le projet

1. Démarrer le mock serveur (Node 24+) **depuis un terminal Windows** (PowerShell), pas depuis WSL :
   ```powershell
   cd $HOME\Documents\velia-mock-server
   npm start
   ```
   Il écoute sur le port 3000. L'émulateur Android le joint via `http://10.0.2.2:3000/`.
   Lancé dans WSL, il répond au navigateur du PC mais pas à l'émulateur : le relais de ports WSL renvoie des réponses vides.
2. Ouvrir le projet dans Android Studio et lancer la configuration `app` sur un émulateur.
3. Au premier lancement, accepter la demande d'accès aux appareils à proximité : depuis Android 17, c'est la permission `ACCESS_LOCAL_NETWORK` qui autorise l'app à joindre le mock sur `10.0.2.2`. Sans elle, les requêtes partent en timeout (« Serveur injoignable »).
4. Se connecter avec l'identifiant client `0482193755` et le code secret `123456`.

## Documentation

- [Architecture](docs/architecture.md) : screaming architecture par feature (`data` / `domain` / `ui`), StateFlow métier, injection, git trunk-based.
- [Contrat d'API](docs/api.md) : routes et objets JSON du mock serveur.
