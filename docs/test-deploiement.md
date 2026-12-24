# Résultats du test local de déploiement

## Image Docker

Le build local a réussi pour le commit `58c95bff64ddb01ff9ab4134f23c0cd2fa7bfb94`. L’image porte ce SHA comme tag. Maven a terminé avec `BUILD SUCCESS`.

## Recréation de l’API avec Compose

Un projet Compose temporaire a utilisé l’image locale et une surcharge pour démarrer l’API avec H2 en mémoire. MySQL n’a pas été démarré pendant ce test.

| Passage | Conteneur | Vérification HTTP |
| --- | --- | --- |
| 1 | `9258650822b9` | `200` |
| 2, après recréation | `65e595c5121c` | `200` |

La requête vérifiée était `GET http://localhost:8080/users?page=1&limit=10`. Les conteneurs, le réseau et le volume vide du projet temporaire ont été supprimés après le test.

## Vérifications restantes

Le déploiement complet avec MySQL, la persistance des données et le parcours GitHub Actions vers GHCR restent à tester. Les paramètres d’authentification nécessaires ne sont pas configurés dans le workflow actuel.
