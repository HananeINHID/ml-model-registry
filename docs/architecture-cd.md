# Architecture CD du registre de modèles ML

## Cible

Le déploiement utilise un runner GitHub Actions auto-hébergé sur le PC Windows, avec Docker Desktop et des conteneurs Linux. L’API et MySQL s’exécutent sur ce PC avec Docker Compose.

## Enchaînement des jobs

```text
Pull request vers main ──> build

Push vers main ──> build ──> package ──> deploy
                                 │           │
                                 v           v
                               GHCR     PC Windows
```

| Job | Exécution | Résultat |
| --- | --- | --- |
| `build` | Runner GitHub Linux | Exécute les étapes Maven existantes de Karima. |
| `package` | Runner GitHub Linux, après `build`, sur un push vers `main` | Construit l’image et publie les tags du SHA et `latest` dans GHCR. Expose le SHA en sortie `image_tag`. |
| `deploy` | Runner Windows auto-hébergé, après `package` | Récupère l’image par SHA et lance Docker Compose avec `IMAGE_TAG` issu de `needs.package.outputs.image_tag`. |

Les étapes du job CI existant sont conservées. Son identifiant passera de `build-and-test` à `build` pour correspondre aux dépendances ci-dessus.

## Services et données

- `mysql` utilise `mysql:8.0`, un volume nommé persistant et un contrôle de santé.
- `api` expose le port `8080` et attend que `mysql` soit sain. Dans Compose, l’URL de connexion du profil Spring `mysql` pointe vers `mysql:3306`.
- Un nom de projet Compose stable permet de retrouver le même volume lors des redéploiements.
- Le fichier `.env` nécessaire à Compose est créé au moment du déploiement.

## Vérification du déploiement

Après le démarrage, le job vérifie `GET http://localhost:8080/users?page=1&limit=10` depuis le PC Windows. Il réessaie avec un délai et un nombre maximal de tentatives. Le job échoue si aucune tentative ne reçoit le statut HTTP `200`.
