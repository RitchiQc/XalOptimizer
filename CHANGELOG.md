# Changelog

## 0.1.0

Première version (Phase 0).

- Build multi-version Stonecutter : `1.21.11`, `26.1`, `26.2`, `26.3`, `26.4` (Fabric), un jar par cible.
- Intégration XalLib (Jar-in-Jar), aucune dépendance externe requise à l'exécution.
- Configuration JSON typée avec profils, via `XalConfig`.
- `SafetyGuard` : sentinelle anti-crash avec auto-désactivation de la dernière feature armée.
- `MetricsRegistry` local par feature, journalisation via SLF4J.
- Première feature : `dynamicFps` (limite de FPS réduite quand la fenêtre est sans focus, puis après un délai d'inactivité).
- Feature `f3Cache` (Minecraft 1.21.11 à 26.3) : met en cache les lignes de l'écran F3 (`f3CacheMs`, 250 ms par défaut) et saute le calcul des entrées debug pendant l'intervalle ; cache `F3LineCache` testé unitairement. 26.4 en attente du nouveau système de debug.
- Feature `textWidthCache` : cache LRU des mesures `Font.width(String)` (`textWidthCacheSize`, 4096 entrées par défaut), invalidé au rechargement des ressources et au changement d'options de police.
- Intégration du résolveur de compatibilité : classification Sodium/Iris/Voxy/Distant Horizons, désactivation de `dynamicFps` si le mod Dynamic FPS est présent, avertissements pour Polydium et PolyReflex.
- Auto-désactivation anti-crash généralisée à toutes les features (clé de config repassée à `false`).
