# Paramètres du déploiement CD

## Variables GitHub non sensibles

Les variables suivantes sont facultatives. Pour ce devoir, le port attendu est `8080`.

Dans le dépôt GitHub, elles se trouvent sous **Settings → Secrets and variables → Actions → Variables**.

| Variable | Valeur | Comportement par défaut |
| --- | --- | --- |
| `IMAGE_NAME` | `ghcr.io/<proprietaire>/<image>` | Nom du dépôt GitHub en minuscules, préfixé par `ghcr.io/`. |
| `API_PORT` | `8080` | Port `8080` sur le PC Windows. |

Le port interne de l’API reste `8080`. La vérification HTTP utilise le port publié sur le PC.

## Valeurs calculées au déploiement

`IMAGE_TAG` provient du SHA du commit transmis par `package`. Il ne doit pas être défini comme variable GitHub. Le workflow crée le fichier `.env` pendant le déploiement et le supprime à la fin de l’étape.

La base MySQL s’appelle `ml_registry_db` et écoute sur le port interne `3306`.

## Paramètres restant à finaliser

Les paramètres d’authentification GHCR et MySQL ne sont pas configurés par ce workflow. Le fichier `.env` généré contient pour l’instant uniquement les paramètres non sensibles décrits ci-dessus. Le déploiement réel reste à vérifier.
