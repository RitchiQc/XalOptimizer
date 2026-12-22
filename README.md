# XalOptimizer

Mod client-side d'optimisation pour **Minecraft Java 1.21.11 → 26.4.1** (Fabric), développé par **Xaltar Studio**.
Il s'appuie sur la bibliothèque maison [XalLib](https://github.com/RitchiQc/XalLib) (imbriquée en Jar-in-Jar : aucune dépendance externe à installer, pas même Fabric API).

> Licence : **PolyForm Shield 1.0.0** (voir [LICENSE.md](LICENSE.md) et [NOTICE](NOTICE)).

## État actuel (Phase 0 + début Phase 1)

- Socle multi-version : 5 cibles Stonecutter (`1.21.11`, `26.1`, `26.2`, `26.3`, `26.4`), un jar par cible.
- `fabric.mod.json` minimal : `fabricloader`, `minecraft`, `java` uniquement.
- Configuration JSON typée (`config/xaloptimizer.json`), profils `performance` et `battery`, migrations, sauvegarde atomique via XalLib.
- Sentinelle anti-crash (`config/xal-safety.json`) : si une session se termine mal, la dernière feature armée est auto-désactivée et retirée de la config.
- Métriques locales par feature (`org.xaltar.xallib.metrics`).
- **Résolveur de compatibilité** (`CompatResolver` de XalLib + `CompatRules`) : classe les mods installés (Sodium, Iris, Voxy, Distant Horizons), désactive `dynamicFps` si le mod Dynamic FPS est présent, avertit pour Polydium / PolyReflex et détecte les mods OpenGL-only.
- Feature **`dynamicFps`** — abaisse la limite de FPS quand la fenêtre du jeu n'a plus le focus (30 FPS par défaut) puis après le délai d'inactivité (15 FPS par défaut, 300 s), et **plafonne les FPS sur batterie** (`batteryFps`, 30 par défaut, 0 pour désactiver ; détection Windows `GetSystemPowerStatus` via l'API FFM sur Java 25 / 26.1+, stub sur 1.21.11). Restaure la limite d'origine à la fermeture / désactivation.
- Feature **`f3Cache`** (Minecraft 1.21.11 à 26.4) — met en cache les lignes de l'écran F3 entre deux rafraîchissements (`f3CacheMs`, 250 ms par défaut) et saute le calcul des entrées debug pendant l'intervalle. Sur 1.21.11–26.3 les listes de lignes sont mises en cache ; sur 26.4 les sorties de chaque entrée (lignes, groupes, faits, renderers) sont enregistrées puis rejouées.
- Feature **`textWidthCache`** — cache LRU (`textWidthCacheSize`, 4096 entrées par défaut) des mesures `Font.width(String)`, invalidé à chaque rechargement de ressources ou changement d'options de police (`reloadResourcePacks` / `updateFontOptions`).
- Feature **`antilag2`** (Minecraft 26.2+, Vulkan) — active l'extension `VK_AMD_anti_lag` à la création du device Vulkan (vérification préalable de `VkPhysicalDeviceAntiLagFeaturesAMD`, repli sans extension si échec) et envoie les marqueurs de présentation (`vkAntiLagUpdateAMD`, `VK_ANTI_LAG_STAGE_PRESENT_AMD`) avant chaque `present`. GPU AMD requis pour l'effet ; NVIDIA Reflex (`VK_NV_low_latency2`) reste à venir.
- Feature **`reflex`** (Minecraft 26.2+, Vulkan, NVIDIA) — active `VK_NV_low_latency2` à la création du device (vérifiée via `vkEnumerateDeviceExtensionProperties`, ignorée proprement sur GPU non NVIDIA avec un log « not supported »), crée la swapchain avec `VkSwapchainLatencyCreateInfoNV`, règle le mode faible latence (`vkSetLatencySleepModeNV`) et émet les marqueurs `vkSetLatencyMarkerNV` (SIMULATION, RENDERSUBMIT, PRESENT) autour de chaque frame. Non testable sur la machine de dev AMD : le chemin NVIDIA reste à valider sur un GPU RTX.
- Feature **`quickPackLoad`** — index trié des entrées ZIP par pack (`FilePackResources.listResources` / `getNamespaces` réécrits via un mixin dans `net.minecraft.server.packs`) : recherche par préfixe en O(log n + k) au lieu de scanner toutes les entrées, cache faible par `ZipFile` ; désactivé si le mod `quick-pack` est présent.
- **Écran de réglages style options vanilla** (`XalOptimizerScreen` étend `OptionsSubScreen` : titre, sections, liste défilante, bouton Done, retour à l'écran parent) — sections **Optimisation** (`enabled`, `dynamicFps`, `f3Cache`, `textWidthCache`, `quickPackLoad`), **Limitation de FPS** (`unfocusedFps`, `idleFps`, `idleSeconds`, `batteryFps` en listes de valeurs), **Latence (Vulkan)** (`antilag2`, `reflex` sur 26.2+ seulement), **Diagnostic** (état réel « N / M fonctionnalités actives » + échecs, bouton Réinitialiser). Chaque changement met à jour la config et active/désactive la feature à chaud. Accès : touche **`key.xaloptimizer.menu`** (**F10** par défaut, catégorie « XalOptimizer » dans Contrôles, ajoutée à `Options.keyMappings` via un mixin sur `Options.processOptions`), **bouton « XalOptimizer (optimisations) » en tête d'Options Vidéo** (`VideoSettingsScreenMixin` + accesseur `list`, `addBig(AbstractWidget)` sur 26.2+ et `addSmall` + largeur 310 sur 1.21.11/26.1), entrée Mod Menu, ou `/xaloptimizer open`. `Minecraft.setScreen`/`screen` (≤ 26.1) ou `Minecraft.gui.setScreen`/`screen()` (≥ 26.2) via Stonecutter.
- **Commande client `/xaloptimizer`** (interceptée dans `ClientPacketListener.sendCommand`, jamais envoyée au serveur) : `list`, `open`, `toggle <feature>`, `on <feature>`, `off <feature>` ; retour dans le chat via `displayClientMessage` (1.21.11) ou `sendSystemMessage` (26.1+).
- **Intégration Mod Menu optionnelle** : l'écran de réglages est exposé dans la liste des mods (entrypoint `modmenu`, dépendance `com.terraformersmc:modmenu` en `compileOnly` par version dans `stonecutter.properties.toml`) ; l'écran revient à l'écran parent à la fermeture.
- **Crochets de test** : `XALOPTIMIZER_OPEN_SCREEN=true` (écran de réglage) ou `=video` (Options Vidéo) ouvrent l'écran automatiquement sur l'écran-titre.

## Feuille de route

| Phase | Contenu |
|---|---|
| 0 | Socle, config, safety, metrics, `dynamicFps`, résolveur de compatibilité (`CompatResolver` + règles) — fait |
| 1 | `f3Cache` (1.21.11–26.4, fait), `textWidthCache` (fait), `quickPackLoad` (fait), keybind + écran de réglages (fait), commande `/xaloptimizer` (fait), puis `guiItemCache` |
| 1.5 | NeoForge, particules, cache HUD |
| 2 | Latence Vulkan : Anti-Lag 2 (26.2–26.4, validé RX 9070 XT) + Reflex (`VK_NV_low_latency2`, implémenté 26.2+, à valider sur NVIDIA) ; XalVulkan à faire |
| 3 | Upscaling (FSR 3.1 → FSR 4.1.2 Redstone → DLSS 4.5) |

## Validation en jeu

Vérifié via `./gradlew :26.4-fabric:runClient` et `./gradlew :1.21.11-fabric:runClient` :

- 26.4 (Vulkan natif, AMD RX 9070 XT) : `XalOptimizer 0.1.0+26.4 ready, enabled features: [dynamicFps, textWidthCache, f3Cache]` — aucune erreur de mixin.
- 1.21.11 (OpenGL) : `XalOptimizer 0.1.0+1.21.11 ready, enabled features: [f3Cache, textWidthCache, dynamicFps]` — compat : « OpenGL selected: Vulkan requires Minecraft 26.2 or XalVulkan ».
- Récupération après crash : après un arrêt forcé du client 26.4, le lancement suivant journalise `Previous session ended unexpectedly; auto-disabled feature 'textWidthCache'`, repasse `textWidthCache` à `false` dans la config et n'active que `[dynamicFps, f3Cache]`.
- Anti-Lag 2 (26.4, RX 9070 XT) : `AMD Anti-Lag 2: enabling VK_AMD_anti_lag at device creation` puis `AMD Anti-Lag 2: active (presentation markers enabled)` — features `[textWidthCache, dynamicFps, antilag2, f3Cache]`, aucun crash ni erreur de mixin.
- Anti-Lag 2 (26.2 et 26.3, RX 9070 XT) : validé également (Vulkan natif activé via `preferredGraphicsBackend:"vulkan"` dans `options.txt`, ces versions démarrant en OpenGL par défaut) — mêmes logs `enabling VK_AMD_anti_lag` / `active`, 4 features actives, aucune erreur de mixin. En 26.3, `DebugScreenOverlay.extractLines` prend un 4ᵉ paramètre `int` : variante dédiée dans le mixin F3.
- `quickPackLoad` : validé sur 26.4 (Vulkan) et 1.21.11 (OpenGL, chemin remappé) — `enabled features: [..., quickPackLoad, ...]`, rechargement des ressources et création des atlases sans erreur, aucune exception de mixin. L'accès au détenteur ZIP privé se fait par réflexion indépendante des noms (compatible intermédiaire).
- Keybind + écran : démarrage validé sur 26.4 et 1.21.11 sans erreur (mixin `Options.processOptions` appliqué, catégorie `xaloptimizer:main` et `key.xaloptimizer.menu` enregistrés) ; l'ouverture de l'écran via la touche liée dans Contrôles reste à vérifier manuellement en jeu (non automatisable ici).
- Commande `/xaloptimizer` : logique couverte par 5 tests unitaires (`XalCommandTest`) ; le mixin `ClientPacketListener.sendCommand` ne s'applique qu'à la connexion à un monde/serveur — à vérifier en jeu (non exercé au menu principal).
- `dynamicFps` batterie : `PowerStatus` (FFM Java 25, `GetSystemPowerStatus`) exécuté à chaque tick sur 26.4 sans erreur ni crash (machine de test sur secteur → pas de plafond appliqué) ; sur 1.21.11 le stub compile (Java 21).
- NVIDIA Reflex (26.4, RX 9070 XT) : `reflex` figure dans les features actives et le device/swapchain sont patchés sans erreur ; le GPU ne supportant pas `VK_NV_low_latency2`, le mod journalise `NVIDIA Reflex: VK_NV_low_latency2 not supported on this device, skipping` et laisse passer la création de swapchain normalement (aucun crash). Le chemin NVIDIA complet (sleep mode + marqueurs) reste à valider sur un GPU RTX.
- Mod Menu (26.4.1) : client lancé avec `modmenu-22.0.0-rc.3.jar` + `fabric-api-0.170.0+26.4.1.jar` dans `run/mods` → `Loading 53 mods` incluant `modmenu 22.0.0-rc.3` et `xaloptimizer 0.2.0+26.4`, aucune erreur ; l'écran de réglages est exposé via l'entrypoint `modmenu` (bouton de configuration dans la liste des mods).

## Publier une release

Le workflow `.github/workflows/release.yml` se déclenche à la création d’un tag `v*` (par exemple `v0.2.0`) :

1. il récupère `XalLib` au tag `v0.1.0` et le publie en local (`publishToMavenLocal`) ;
2. il compile les 5 cibles (`1.21.11`, `26.1`, `26.2`, `26.3`, `26.4`) ;
3. il publie une Release GitHub avec `xaloptimizer-<tag>.zip` (les 5 jars + `LICENSE.md` + `NOTICE`) et `SHA256SUMS`.

```powershell
git tag v0.2.0
git push origin v0.2.0
```

## Publier sur Modrinth

Chaque cible expose la tâche `publishMods` (plugin `me.modmuss50.mod-publish-plugin`) :

```powershell
# vérification à blanc (aucun jeton requis) : affiche ce qui serait publié
./gradlew :26.4-fabric:publishMods

# publication réelle
./gradlew :26.4-fabric:publishMods -Ppublish.modrinth=<project-id> -Ppublish.modrinth.token=<jeton>
```

Sans `publish.modrinth` / `publish.modrinth.token` (ou la variable d'environnement `XAL_MODRINTH_TOKEN`), le plugin reste en `dryRun`. Chaque jar est publié avec sa version `0.2.0+<mc>`, ses versions Minecraft (`mod.mc_releases`) et l'environnement `CLIENT_ONLY`.

Dans la Release GitHub, l'étape « Publish to Modrinth » s'exécute automatiquement si le secret `XAL_MODRINTH_TOKEN` et la variable `XAL_MODRINTH_PROJECT_ID` sont configurés dans le dépôt, sinon elle est ignorée.

## Construire

Prérequis : JDK 25 (Gradle tourne sur Java 25, les cibles 1.21.11 compilent en `--release 21`), et XalLib publié en local ou résolu par JitPack.

```powershell
# une seule cible :
./gradlew :26.4-fabric:build
./gradlew :1.21.11-fabric:build

# liste des nœuds :
./gradlew projects

# changer la version active (réécrit src/ selon les commentaires Stonecutter) :
./gradlew "Set active project to 1.21.11-fabric"
./gradlew "Refresh active project"
```

Le jar est produit dans `versions/<cible>-fabric/build/libs/xaloptimizer-<version>+<mc>.jar`.

Pour développer avec XalLib en local :

```powershell
# dans ../XalLib
./gradlew publishToMavenLocal
```

## Licence

PolyForm Shield 1.0.0 — Copyright Xaltar Studio. Voir [LICENSE.md](LICENSE.md) et [NOTICE](NOTICE).
