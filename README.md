# Velia

Application bancaire mobile en Kotlin et Jetpack Compose : connexion, accueil, carte, virement, historique, profil, budget et notifications.

## Lancer le projet

1. Démarrer le mock serveur (Node 26+) :
   ```sh
   cd ~/Documents/velia-mock-server
   npm start
   ```
   Il écoute sur le port 3000. L'émulateur Android le joint via `http://10.0.2.2:3000/`.
2. Ouvrir le projet dans Android Studio et lancer la configuration `app` sur un émulateur.
3. Se connecter avec l'identifiant client `0482193755` et le code secret `123456`.

## Documentation

- [Architecture](docs/architecture.md) : screaming architecture par feature (`data` / `domain` / `ui`), StateFlow métier, injection, git trunk-based.
- [Contrat d'API](docs/api.md) : routes et objets JSON du mock serveur.
