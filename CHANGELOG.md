# Changelog

## 0.3.0

- **Écran de réglage style options vanilla** : `XalOptimizerScreen` étend désormais `OptionsSubScreen` (titre, sections, liste défilante, bouton Done, retour à l'écran parent) avec des `CycleButton` : **Optimisation** (`enabled`, `dynamicFps`, `f3Cache`, `textWidthCache`, `quickPackLoad`), **Limitation de FPS** (`unfocusedFps`, `idleFps`, `idleSeconds`, `batteryFps`), **Latence (Vulkan)** (`antilag2`, `reflex` — 26.2+ seulement), **Diagnostic** (ligne d'état réelle « N / M fonctionnalités actives » + échecs, bouton Réinitialiser). Chaque changement met à jour la config, active/désactive la feature à chaud (`FeatureRegistry`) et est enregistré immédiatement.
- **Nouveaux accès** : touche `key.xaloptimizer.menu` liée à **F10** par défaut (F9 est déjà pris par XalUpscaler) ; **bouton « XalOptimizer (optimisations) » en tête de l'écran Options Vidéo** (nouveau `VideoSettingsScreenMixin` + `OptionsSubScreenAccessor` ; `OptionsList.addBig(AbstractWidget)` sur 26.2+, repli `addSmall(List)` + largeur 310 sur 1.21.11/26.1) ; Mod Menu et `/xaloptimizer open` conservés.
- **Crochets de test** : `XALOPTIMIZER_OPEN_SCREEN=true` (écran de réglage) ou `=video` (Options Vidéo) ouvrent l'écran automatiquement sur l'écran-titre.
- `ui/FeatureLabels` (libellés et formatage des valeurs, logique pure) + tests `FeatureLabelsTest` (44 tests par cible, 220 au total).
- Validé en jeu : 26.4 (écran complet avec sections, bouton dans Options Vidéo) et 1.21.11 (même écran, sans la section Latence, via le chemin `addSmall`).

## 0.2.0

Première version publique (Phase 0 + Phase 1 + début Phase 2).

- Build multi-version Stonecutter : `1.21.11`, `26.1`, `26.2`, `26.3`, `26.4` (Fabric), un jar par cible.
- Intégration XalLib (Jar-in-Jar), aucune dépendance externe requise à l'exécution.
- Configuration JSON typée avec profils, via `XalConfig`.
- `SafetyGuard` : sentinelle anti-crash avec auto-désactivation de la dernière feature armée.
- `MetricsRegistry` local par feature, journalisation via SLF4J.
- Première feature : `dynamicFps` (limite de FPS réduite quand la fenêtre est sans focus, puis après un délai d'inactivité ; plafond `batteryFps` sur batterie via FFM Java 25 sur 26.1+).
- Feature `f3Cache` (Minecraft 1.21.11 à 26.4) : met en cache les lignes de l'écran F3 (`f3CacheMs`, 250 ms par défaut) et saute le calcul des entrées debug pendant l'intervalle. 1.21.11–26.3 : cache des listes de lignes (`F3LineCache`) ; 26.4 : enregistrement/rejeu des sorties de chaque entrée (`F3EntryCache`).
- Feature `textWidthCache` : cache LRU des mesures `Font.width(String)` (`textWidthCacheSize`, 4096 entrées par défaut), invalidé au rechargement des ressources et au changement d'options de police.
- Feature `quickPackLoad` : index trié des entrées ZIP par pack (`FilePackResources.listResources` / `getNamespaces`), recherche par préfixe en O(log n + k), cache faible par `ZipFile` ; désactivé si le mod `quick-pack` est installé.
- UI : keybind `key.xaloptimizer.menu` (catégorie `xaloptimizer:main`, non lié par défaut) ajouté à `Options.keyMappings` (mixin `processOptions`, chargement/sauvegarde vanilla) + écran de réglages vanilla listant chaque feature avec bascule ON/OFF à chaud (config + `FeatureRegistry.enable/disable`).
- Commande client `/xaloptimizer` (`list`, `open`, `toggle <feature>`, `on <feature>`, `off <feature>`) interceptée dans `ClientPacketListener.sendCommand` et jamais envoyée au serveur ; retour dans le chat (`displayClientMessage` en 1.21.11, `sendSystemMessage` en 26.1+).
- Intégration Mod Menu optionnelle (entrypoint `modmenu`, dépendance `compileOnly` par version) ; l'écran de réglages revient à l'écran parent.
- Feature `antilag2` (Minecraft 26.2+, Vulkan, AMD) : extension `VK_AMD_anti_lag` activée à la création du device (`blaze3d.vulkan` en 26.2, `renderpearl.backend.vulkan` en 26.3+), marqueurs `vkAntiLagUpdateAMD` avant chaque `present` ; conflit PolyReflex géré (désactivation automatique). Validé en jeu sur RX 9070 XT (`enabling VK_AMD_anti_lag at device creation` / `active (presentation markers enabled)`).
- Feature `reflex` (Minecraft 26.2+, Vulkan, NVIDIA) : `VK_NV_low_latency2` (vérifiée avant activation), swapchain `VkSwapchainLatencyCreateInfoNV`, `vkSetLatencySleepModeNV`, marqueurs `vkSetLatencyMarkerNV` ; ignorée proprement sur GPU non NVIDIA ; conflit PolyReflex géré (`antilag2` et `reflex` désactivés).
- Intégration du résolveur de compatibilité : classification Sodium/Iris/Voxy/Distant Horizons, désactivation de `dynamicFps` si le mod Dynamic FPS est présent, avertissements pour Polydium et PolyReflex.
- Auto-désactivation anti-crash généralisée à toutes les features (clé de config repassée à `false`).
- Validation en jeu (`runClient`) sur 26.4 (Vulkan) et 1.21.11 (OpenGL) : features chargées, aucune erreur de mixin, récupération après crash vérifiée (`Previous session ended unexpectedly; auto-disabled feature 'textWidthCache'`).
