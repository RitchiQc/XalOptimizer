# Contribuer à XalOptimizer

## Règles du projet

- **Clean-room** : ne copier aucun code d'un autre mod (Polydium, PolyReflex, Sodium, etc.). Les seules exceptions sont les composants sous licence MIT/Apache-2.0/BSD, crédités dans `THIRD_PARTY_NOTICES.md`.
- **Zéro dépendance externe** : le mod ne dépend que de Fabric Loader (et de Minecraft). Pas de Fabric API, pas de Kotlin, pas de bibliothèque tierce. XalLib est imbriquée dans le jar.
- **Multi-version** : le code doit compiler sur les 5 cibles (`1.21.11`, `26.1`, `26.2`, `26.3`, `26.4`). Utiliser les commentaires Stonecutter `//? if` pour les différences d'API.
- **Java** : release 21 pour 1.21.11, release 25 pour 26.x (voir `stonecutter.properties.toml`).
- Chaque feature doit être désactivable, exposer une clé de config, et être isolée par le `FeatureRegistry` / `SafetyGuard`.

## Vérifications avant commit

```powershell
./gradlew :26.4-fabric:build
./gradlew :1.21.11-fabric:build
```

## Style

- 4 espaces, LF, UTF-8 (voir `.editorconfig`).
- Messages d'API et de documentation en anglais dans le code ; le README et ce guide restent en français.
