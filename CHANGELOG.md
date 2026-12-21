# Changelog

## 0.1.0

Première version (Phase 0).

- Build multi-version Stonecutter : `1.21.11`, `26.1`, `26.2`, `26.3`, `26.4` (Fabric), un jar par cible.
- Intégration XalLib (Jar-in-Jar), aucune dépendance externe requise à l'exécution.
- Configuration JSON typée avec profils, via `XalConfig`.
- `SafetyGuard` : sentinelle anti-crash avec auto-désactivation de la dernière feature armée.
- `MetricsRegistry` local par feature, journalisation via SLF4J.
- Première feature : `dynamicFps` (limite de FPS réduite quand la fenêtre est sans focus, puis après un délai d'inactivité).
