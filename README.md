# XalOptimizer

Mod client-side d'optimisation pour **Minecraft Java 1.21.11 → 26.4.1** (Fabric), développé par **Xaltar Studio**.
Il s'appuie sur la bibliothèque maison [XalLib](https://github.com/RitchiQc/XalLib) (imbriquée en Jar-in-Jar : aucune dépendance externe à installer, pas même Fabric API).

> Licence : **PolyForm Shield 1.0.0** (voir [LICENSE.md](LICENSE.md) et [NOTICE](NOTICE)).

## État actuel (Phase 0)

- Socle multi-version : 5 cibles Stonecutter (`1.21.11`, `26.1`, `26.2`, `26.3`, `26.4`), un jar par cible.
- `fabric.mod.json` minimal : `fabricloader`, `minecraft`, `java` uniquement.
- Configuration JSON typée (`config/xaloptimizer.json`), profils `performance` et `battery`, migrations, sauvegarde atomique via XalLib.
- Sentinelle anti-crash (`config/xal-safety.json`) : si une session se termine mal, la dernière feature armée est auto-désactivée et retirée de la config.
- Métriques locales par feature (`org.xaltar.xallib.metrics`).
- Première feature : **`dynamicFps`** — abaisse la limite de FPS quand la fenêtre du jeu n'a plus le focus (30 FPS par défaut) puis après le délai d'inactivité (15 FPS par défaut, 300 s). Restaure la limite d'origine à la fermeture / désactivation.

## Feuille de route

| Phase | Contenu |
|---|---|
| 0 | Socle, config, safety, metrics, `dynamicFps` |
| 1 | `f3Cache`, `guiItemCache`, `entityCullCache`, `entityShadowCache`, `quickPackLoad`, `sodiumCompat`, écran de config + keybind + commande |
| 1.5 | NeoForge, particules, cache HUD |
| 2 | Latence Vulkan 26.2+ (Reflex / Anti-Lag 2) et via XalVulkan |
| 3 | Upscaling (FSR 3.1 → FSR 4.1.2 Redstone → DLSS 4.5) |

## Construire

Prérequis : JDK 25 (Gradle tourne sur Java 25, les cibles 1.21.11 compilent en `--release 21`), et XalLib publié en local ou résolu par JitPack.

```powershell
# une seule cible :
./gradlew :26.4-fabric:build
./gradlew :1.21.11-fabric:build

# liste des nœuds :
./gradlew projects
```

Le jar est produit dans `versions/<cible>-fabric/build/libs/xaloptimizer-<version>+<mc>.jar`.

Pour développer avec XalLib en local :

```powershell
# dans ../XalLib
./gradlew publishToMavenLocal
```

## Licence

PolyForm Shield 1.0.0 — Copyright Xaltar Studio. Voir [LICENSE.md](LICENSE.md) et [NOTICE](NOTICE).
