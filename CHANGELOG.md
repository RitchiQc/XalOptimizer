# Changelog

## 0.3.4

- **Message `irisGuard` exact selon le mode XalVulkan** : quand aucun shaderpack n'est actif, journalise « flip OpenGL natif (mode auto, aucune composition) » si `-Dxalvulkan.compose=auto` (XalVulkan 0.15+ en mode auto ne compose pas sans shader), sinon l'ancien message « rendu OpenGL composé vers Vulkan ». `XalVulkanBridge.composeAuto()` + test.

## 0.3.3

**Correctif — faux avertissement IrisGuard quand les shaders sont désactivés**

- **`XalVulkanBridge.activeShaderPack`** lit désormais `enableShaders` dans `config/iris.properties` : si `enableShaders=false` (shaders coupés dans Iris), plus aucun pack n'est considéré comme actif même si un pack reste sélectionné — `irisGuard` ne journalise plus « shaderpack … rendu sur le chemin OpenGL interne » alors que le jeu affiche « Shaders are disabled because enableShaders is set to false ». Clé `enableShaders` absente : comportement historique conservé (shaders considérés comme activés).
- Tests : `XalVulkanBridgeTest` (enableShaders false/true, pack `off`/vide/absent, clé manquante, casse des clés).

## 0.3.2

**Correctif — coexistence avec Sodium Extra (`f3Cache`) + filet du mixin gate**

- **Conflit `@Redirect` fatal avec Sodium Extra** : `f3Cache` (`F3CacheMixin`) redirige `DebugScreenOverlay.renderLines(...)` — exactement l'appel que redirige `sodium-extra.mixins.json:steady_debug_hud.MixinDebugScreenOverlay`. Les deux `@Redirect` au même point de priorité : celui de sodium-extra est **écarté** par Mixin, mais son injecteur est requis → `InjectionError: Critical injection failure: Redirector sodiumExtra$redirectDrawLeftText … failed injection check (0/1)` → `Mixin transformation of net.minecraft.class_340 failed` au chargement de `Gui` (donc plantage au démarrage silencieux via Ixeris). Désormais `XalMixinGate` n'applique pas `F3CacheMixin` quand `sodium-extra` est chargé, et `XalOptimizer` laisse `f3Cache` à sodium-extra (`Compat: f3Cache laissé à sodium-extra`) au lieu de le lister comme actif.
- **Mixin gate complété** : `xaloptimizer.f3.mixins.json`, `xaloptimizer.latency.mixins.json`, `xaloptimizer.client.mixins.json` et `xaloptimizer.pack.mixins.json` déclarent maintenant `"plugin": "org.xaltar.xaloptimizer.mixin.XalMixinGate"`, et `MixinGatePolicy.allows` honore le maître `enabled=false` même pour les mixins hors famille (paquet racine) : couper `enabled` désactive réellement **tous** les mixins.
- Validé de bout en bout sur l'instance 1.21.11 du pack performance (199 mods) : écran-titre, options vidéo, écran XalOptimizer et chargement d'un monde, sans crash-report ni exception.

## 0.3.1

**Correctif — démarrage cassé par le mixin `textSplitter` (1.21.11 → 26.4)**

- **Cause** : `stringSplitter.WidthLimitedSink` et `stringSplitter.TailWidthSink`, classes utilitaires référencées par `StringSplitterWidthMixin`, vivaient dans le package de mixins `org.xaltar.xaloptimizer.mixin.textSplitter`. Mixin interdit toute référence directe à une classe d'un package de mixins : au premier chargement de `StringSplitter` (constructeur de `Minecraft`, padding des composants de texte), Mixin levait `IllegalClassLoadError: … is in a defined mixin package org.xaltar.xaloptimizer.mixin.* … and cannot be referenced directly`, le transformateur enveloppait l'erreur en `RuntimeException: Mixin transformation of …WidthLimitedSink failed`, et le thread de rendu mourait sans crash-report (avec Ixeris, `RenderThreadStarter` → NPE dans la construction du `CrashReport` → JVM code 0, sortie totalement silencieuse).
- **Correctif** : les deux sinks déplacés dans `org.xaltar.xaloptimizer.text` (`public final`), `StringSplitterWidthMixin` mis à jour. Aucun autre helper ne vit dans un package de mixins.
- **`quickPackLoad`** : `XalFilePackResourcesMixin.listResources` retirait le préfixe jusqu'à `<path>/` au lieu du namespace, produisant des identifiants sans dossier (`en_us.json` au lieu de `lang/en_us.json`) ; l'identifiant est désormais calculé comme dans vanilla (`substring` depuis `addPrefix(<type>/<namespace>/)`).

## 0.24.0

**Palier 3 — Démarrage : lecture des langues (famille `startup`)**

- **`startup`** (config `startup`, activée par défaut) : `Language.loadFromJson(InputStream, BiConsumer)` (identique 1.21.11 → 26.4) appliquait `UNSUPPORTED_FORMAT_PATTERN.matcher(valeur).replaceAll("%$1s")` à **chaque** entrée de traduction (des milliers par fichier de langue, à chaque démarrage et rechargement de ressources). Seules les valeurs contenant un `%` peuvent changer : le motif (`%(\d+$)?[\d.]*[df]`) et le remplacement sont reproduits à l'identique, et la regex est sautée sinon (lecture Gson + `GsonHelper.convertToString` inchangées).
- `StartupFeature` + `XalOptimizer.startupActive()`.

**Clôture des Paliers 3 et 4** : `sodium`, `iris`, `outline`, `audio` et `compat` (punchy, atmospherics, xaero, wwaypoints, bobby, dh, skyboxify) sont rejetés avec une raison mesurée (voir `ROADMAP.md`).

## 0.23.0

**Palier 2 — Chunks et modèles (familles `chunks`, `models`)**

- **`chunks`** (config `chunks`, activée par défaut) : `VisGraph.floodFill` (utilisé par `SectionCompiler` pour la visibilité de chaque section) allouait un `EnumSet<Direction>` et un `IntArrayFIFOQueue` **à chaque remplissage** — jusqu'à six par section et par reconstruction de maillage. Les deux sont désormais réutilisés sur l'instance `VisGraph` (`EnumSet` vidé, file vidée), via `@Redirect` sur `EnumSet.noneOf(...)` et sur `new IntArrayFIFOQueue()` (`@At("NEW")`, Mixin 0.8.7). Méthode privée, résultat consommé immédiatement par `VisibilitySet.add`, graphe mono-thread par instance.
- **`models`** (config `models`, activée par défaut, 2 mixins) :
  - `ModelPartMixin` : `ModelPart.translateAndRotate` allouait `new Quaternionf().rotationZYX(zRot, yRot, xRot)` **par partie en rotation et par frame** (chaque entité rendue). Le quaternion est réutilisé par thread ; `PoseStack.mulPose`/`rotate` le multiplie immédiatement sans le retenir. Le reste de la méthode (translation `/16`, scale si ≠ 1) est reproduit à l'identique ; renommage `mulPose` → `rotate` géré par Stonecutter au seuil **26.3**.
  - `ModelPartCubeMixin` : `ModelPart.Cube.compile` construisait `new Vector3f()` **par cube et par frame** ; vecteur de travail réutilisé par thread (`@At("NEW")`).
- **Clôture du Palier 2** : les cibles restantes (`SectionAirCount`, `FrustumBoxTest`, `MipmapCoverage`, `TransformDirectWrite`, `occlusion`, `buffers`, `skyFog`) sont rejetées avec une raison mesurée (voir `ROADMAP.md`).

## 0.22.0

**Palier 1.1 — Collisions des particules en plein air (famille versionnée `particleCollision`)**

- **`particleCollision`** (config `particleCollision`, activée par défaut) : `Particle.move` appelait `Entity.collideBoundingBox(...)` pour chaque particule physique et chaque tick, même en plein air : `new Vec3(déplacement)`, `AABB.expandTowards`, `ImmutableList.Builder` + liste, `BlockCollisions` et parcours des formes. Si **tous** les blocs du volume balayé sont de l'air (`Level.getBlockState(...).isAir()` sur les bornes `AABB + déplacement`, volume ≤ 27 blocs, sinon repli), le déplacement est renvoyé tel quel — aucune collision n'était possible.
- **Versionné au seuil 26.2** : `Particle.move` appelle `collideBoundingBox(Entity, Vec3, AABB, Level, List)` en 1.21.11–26.1 et `collideBoundingBox(CollisionContext, Vec3, AABB, Level, List)` en 26.2+.
- `ParticleCollisionFeature`, `AirSweep` (bornes pures, équivalent exact de `AABB.expandTowards` + parcours inclusif), `AirSweepTest`.

**Clôture du Palier 1** : toutes les cibles restantes ont été vérifiées au javap et sont soit livrées, soit rejetées avec une raison mesurée (voir `ROADMAP.md`).

## 0.21.0

**Palier 1.3 — Nom des joueurs (famille `playerName`)**

- **`playerName`** (config `playerName`, activée par défaut) : `Player.getName()` construisait un `Component.literal(nom du profil)` **à chaque appel** (une fois par joueur et par frame pour les nametags, la tab list et le scoreboard). Le composant est mémorisé par joueur, validé par le nom du profil, dans `PlayerNameCache` (direct-mapped 256 entrées) ; HEAD = lecture, RETURN = écriture. Les appelants vanilla copient le composant avant décoration (`PlayerTeam.formatNameForTeam` → `Component.copy()` / `team.getFormattedName`), vérifié au javap. Signature identique 1.21.11 → 26.4.
- `PlayerNameFeature` + `PlayerNameCache` (pur) + `PlayerNameCacheTest`.

## 0.20.0

**Palier 1.1 — Rotation des particules (famille versionnée `particleRotation`)**

- **`particleRotation`** (config `particleRotation`, activée par défaut) : `SingleQuadParticle.extract(QuadParticleRenderState, Camera, float)` faisait `new Quaternionf()` **par particule et par frame** pour l'orientation face caméra (puis `rotateZ` si `roll != 0`). Le quaternion de travail est désormais réutilisé par thread (`ThreadLocal`, `identity()` avant usage) — `extractRotatedQuad` ne lit que `x/y/z/w`, rien n'est retenu par l'état de rendu. Le reste de `extract` (mode caméra, `roll`, délégation) est reproduit à l'identique.
- **Versionné au seuil 26.1** : `QuadParticleRenderState` vit dans `net.minecraft.client.renderer.state` en 1.21.11 et `net.minecraft.client.renderer.state.level` en 26.1+ → `SingleQuadParticleRotationMixin` / `SingleQuadParticleRotation261Mixin`.
- `ParticleRotationFeature` + `XalOptimizer.particleRotationActive()`.

## 0.19.0

**Palier 1.3 / 1.D — Modèles de traduction et block entities (familles `translationTemplate`, `blockEntities`)**

- **`translationTemplate`** (config `translationTemplate`, activée par défaut) : chaque `TranslatableContents` recréé (noms de mobs, tooltips, libellés d'items) relançait `decompose()` → `Matcher` regex + `String.substring` + `ImmutableList`. La décomposition **sans argument** est mémorisée par (clé de traduction, repli, **identité de la `Language`** courante) dans `TranslationTemplateCache` (direct-mapped, `synchronized`) : HEAD = lecture (pose `decomposedWith`/`decomposedParts` puis annule), RETURN = écriture. Aucun calcul vanilla réécrit ; un changement de langue (identité de `Language`) invalide de fait les entrées. Vidé aussi au rechargement des ressources.
- **`blockEntities`** (config `blockEntities`, activée par défaut) : `BlockEntityRenderer.shouldRender(T, Vec3)` (méthode par défaut, identique 1.21.11 → 26.4) appelait `Vec3.atCenterOf(blockPos)` puis `closerThan(cameraPos, getViewDistance())` → **une allocation de `Vec3` par block entity et par frame**. Le test est fait sans allocation (`DistanceCull.closerThan` : centre du bloc +0,5, distance au carré strictement inférieure à la portée — même arithmétique flottante que vanilla).
- `TranslationTemplateFeature` + `TranslationTemplateCache` + `BlockEntitiesFeature` + `DistanceCull` (purs) + `TranslationTemplateCacheTest`, `DistanceCullTest` + `XalOptimizer.translationTemplateLookup/Store`, `blockEntitiesActive()`, `invalidateTranslationTemplateCache()`.

## 0.18.0

**Palier 1.7 — Graphes F3 (famille versionnée `debugChart`)**

- **`debugChart`** (config `debugChart`, activée par défaut) : `AbstractDebugChart` dessinait **une colonne par `fill`** (≈ 240 par graphe et par frame). Les colonnes adjacentes de même hauteur et de même couleur sont fusionnées en un seul rectangle (`ChartBarMerger`), sans changer l'ordre de rendu (le rectangle fusionné est émis avant les bordures et les libellés). `TpsDebugChart` empile des segments par-dessus la barre principale → **pas de fusion** pour ce graphe (repli sur le chemin vanilla).
- **Versionné en 3 classes** : `AbstractDebugChartMergeMixin` (1.21.11 : `drawChart` + `drawDimensions` + `GuiGraphics`), `AbstractDebugChartMerge261Mixin` (26.1–26.2 : `extractRenderState` à 3 paramètres), `AbstractDebugChartMerge263Mixin` (26.3+ : `extractRenderState` à 4 paramètres dont `guiHeight`), toutes sur `GuiGraphicsExtractor`.
- `DebugChartFeature` + `ChartBarMerger` (pur) + `ChartBarMergerTest` + `XalOptimizer.debugChartActive()`.

## 0.17.0

**Palier 1.3 — Texte de score sous le pseudo (famille versionnée `avatarScore`)**

- **`avatarScore`** (config `avatarScore`, activée par défaut) : `AbstractClientPlayer.belowNameDisplay()` (1.21.11) / `Entity.belowNameDisplay()` (26.1+) reconstruisaient `Component.empty().append(valeur formatée).append(espace).append(nom d'objectif)` **pour chaque entité et chaque frame**. Le composant est mémorisé par (identifiant d'entité, objectif, valeur du score, format, nom d'objectif — références stables chez vanilla, vérifié au javap) dans `AvatarScoreCache` (direct-mapped 256 entités) ; HEAD = lecture, RETURN = écriture, aucun calcul vanilla réécrit.
- **Versionné au seuil 26.1** : `AbstractClientPlayerScoreMixin` (1.21.11, méthode dans `AbstractClientPlayer`) / `EntityScoreMixin` (26.1+, méthode remontée dans `Entity`).
- `AvatarScoreFeature` + `AvatarScoreCache` (pur) + `AvatarScoreCacheTest`.

## 0.16.0

**Palier 1.3 — Largeur des séquences formatées (`textWidthCache`, suite)**

- **`textWidthCache`** : `Font.width(FormattedCharSequence)` (appelé par frame par les widgets centrés/alignés et les tooltips) est désormais mémorisé par **identité** (police + séquence) dans `IdentityIntCache` (direct-mapped, aucune allocation par lecture). Les `MutableComponent` conservent leur `visualOrderText`, donc la clé est stable d'une frame à l'autre ; une mutation du composant produit une nouvelle séquence et ne peut pas servir une largeur périmée. Cache vidé avec `textWidthCache` au rechargement des ressources / changement d'options de police.
- `FontMixin` (HEAD/RETURN sur `width(Lnet/minecraft/util/FormattedCharSequence;)I`) + `IdentityIntCache` (pur) + `IdentityIntCacheTest`.

## 0.15.0

**Palier 1.5 — Palette de carte (famille `mapColor`)**

- **`mapColor`** (config `mapColor`, activée par défaut) : `MapColor.getColorFromPackedId(int)` (appelé par `MapTextureManager$MapInstance` **par pixel** lors des mises à jour de carte) décodait l'octet compact (matériau 6 bits + luminosité 2 bits) puis appliquait `ARGB.opaque` + `ARGB.scaleRGB`. Le résultat est désormais tabulé (256 entrées, remplissage paresseux sur le chemin vanilla : HEAD = lecture, RETURN = écriture ; `0` = sentinelle, seule `MapColor.NONE` renvoie 0). Signature et descripteur identiques 1.21.11 → 26.4.
- `MapColorFeature` + `PackedColorTable` (pur) + `PackedColorTableTest`.

## 0.14.0

**Palier 1.3 — Texte préparé et ordre visuel (familles `preparedText` et `bidiFastPath`)**

- **`preparedText`** (config `preparedText`, activée par défaut) : `Font.prepareText` (variantes `String` et `FormattedCharSequence`) reconstruisait les glyphes (`PreparedTextBuilder` + `BakedGlyph.createGlyph`) pour **chaque texte et chaque frame**. Le résultat, immuable après construction, est mémorisé par (police, séquence, x/y, couleur, fond, ombre) dans `PreparedTextCache` (cache direct-mapped, aucune allocation par lecture) ; HEAD = lecture, RETURN = écriture, le calcul vanilla n'est jamais réécrit. Caches vidés au rechargement des ressources et au changement d'options de police.
- **Ordre visuel mémoïsé** (même famille) : chaque `drawString(String)` (1.21.11) / `text(String)` (26.1+) recréait `FormattedText.of` + l'ordre visuel puis une nouvelle `FormattedCharSequence`, ce qui rendait le cache de `prepareText` inopérant. La séquence est désormais mémorisée par contenu de chaîne (`VisualOrderCache`, 1024 entrées) dans `GuiGraphicsTextMixin` (1.21.11) / `GuiGraphicsExtractorTextMixin` (26.1+).
- **`bidiFastPath`** (config `bidiFastPath`, activée par défaut) : `FormattedBidiReorder.reorder` construisait un `SubStringSource` et un `Bidi` ICU (puis parcourait les runs et composait une liste) **même pour du texte LTR sans caractère de droite à gauche**. Si la langue n'est pas RTL et que le texte ne contient aucun caractère bidi (`BidiFastPath.requiresBidi` : hébreu, arabe, contrôles bidi, paires de substitution), la séquence est produite directement par `StringDecomposer.iterateFormatted` ; sinon le calcul vanilla reste inchangé. Versionné au seuil **26.4** (`FormattedText.visit` à 3 arguments).
- `PreparedTextFeature`, `BidiFastPathFeature`, `PreparedTextCache` + `VisualOrderCache` + `BidiFastPath` (purs) + tests `PreparedTextCacheTest`, `VisualOrderCacheTest`, `BidiFastPathTest`.

## 0.13.0

**Palier 1.2 — Cooldown d'items (suite de la famille `guiItems`)**

- **`guiItems`** : `GuiGraphics.renderItemCooldown` (1.21.11) / `GuiGraphicsExtractor.itemCooldown` (26.1+) demandaient `ItemCooldowns.getCooldownPercent(stack, partialTick)` **par item et par frame**. `@Redirect` sur cet appel → cache par frame (`FloatFrameCache`, clé = identité de la pile + `partialTick`, tampon `Minecraft.getFrameTimeNs()`).
- `GuiGraphicsItemCooldownMixin` (1.21.11) / `GuiGraphicsExtractorItemCooldownMixin` (26.1+), `FloatFrameCache` (pur) + accès `XalOptimizer.guiCooldownCache()`.

## 0.12.0

**Palier 1.1 — Cap par groupe de particules (suite de la famille `particles`)**

- **`particles`** : `ParticleGroup.add(Particle)` refuse désormais au-delà de **8192** particules par groupe (vanilla : `MAX_PARTICLES = 16384`). Protection contre les rafales d'émetteurs, en complément du cap de la file `particlesToAdd` (2048).
- **Versionné au seuil 26.2** : `add` est `void` en 1.21.11/26.1 et `boolean` à partir de 26.2 → `ParticleGroupCapMixin` (annule) et `ParticleGroupCapReturnMixin` (`false`).

## 0.11.0

**Palier 1.5 — Divers CPU (famille `yieldSkip`)**

- **`yieldSkip`** (config `yieldSkip`, activée par défaut) : `BlockableEventLoop.waitForTasks()` faisait `Thread.yield()` puis `LockSupport.parkNanos("waiting for tasks", 100_000)` — le yield avant un park de 100 µs ne sert à rien et provoque un changement de contexte à chaque attente. `@Redirect` sur `Thread.yield()` → vide. Méthode et appel identiques sur 1.21.11 → 26.4.
- `YieldSkipFeature` + config + libellé.

## 0.10.0

**Palier 2 — Culling d'entités par frame (famille versionnée `entityCull`)**

- **`entityCull`** (config `entityCull`, activée par défaut) : `EntityRenderDispatcher.shouldRender` est appelé **deux fois par entité et par frame** (ombres + rendu principal). Le résultat est mémorisé pour la frame courante, tamponné par `Minecraft.getFrameTimeNs()` (champ mis à jour une fois par frame, aucune remise à zéro nécessaire). HEAD = lecture, RETURN = écriture — le test de frustum vanilla n'est jamais réécrit.
- **Versionné au seuil 26.3** : `shouldRender` gagne un `partialTick` (5 → 6 paramètres). `EntityRenderDispatcherCullMixin` pour 1.21.11/26.1/26.2, `EntityRenderDispatcherCullPartialMixin` pour 26.3+.
- `EntityCullFeature` + `FrameBooleanCache` (pur) + `FrameBooleanCacheTest`.

## 0.9.0

**Palier 1.2 — Compteurs d'items GUI (famille versionnée `guiItems`)**

- **`guiItems`** (config `guiItems`, activée par défaut) : `GuiGraphics.renderItemCount` (1.21.11) et `GuiGraphicsExtractor.itemCount` (26.1+) appellent `String.valueOf(stack.getCount())` **pour chaque item et chaque frame**. `@Redirect` sur `String.valueOf(I)` → `CountStrings.of(count)` (cache 0 → 256, repli `Integer.toString` au-delà). Aucun état de rendu réutilisé (contrairement à la piste abandonnée en 0.8.0).
- **Versionné** : `GuiGraphicsItemCountMixin` (1.21.11) / `GuiGraphicsExtractorItemCountMixin` (26.1+).
- `GuiItemsFeature` + `CountStrings` (pur) + `CountStringsTest` (3 tests × 5 cibles).

## 0.8.0

- **`fabric.mod.json` généré par le build** : les entrées de mixins des familles passent par `${familyMixinConfigs}` (une famille limitée à une plage de versions disparaît des autres versions). Les props de `processResources` sont calculées après la table `familyMixins`.
- **Famille `guiItems` retirée après vérification** : `GuiGraphics.renderItem` (1.21.11) comme `GuiGraphicsExtractor.item` (26.x) construisent un `GuiItemRenderState` qui **retient** le `TrackingItemStackRenderState` soumis au rendu différé — réutiliser une instance unique corromprait tous les items déjà soumis. Aucun mixin n'est livré pour les items GUI tant qu'une autre piste n'est pas validée.

## 0.7.0

**Palier 1.4 — Luminosité par bloc (famille `blockLight`)**

- **`blockLight`** (config `blockLight`, activée par défaut) : `getBrightness(LightLayer, BlockPos)` **et** `getRawBrightness(BlockPos, int)` — les deux méthodes **par défaut d'interface** traversées par les lectures de lumière par bloc (block entities, entités, particules, rendu). Résultat mémorisé par (position, couche) et (position, ambient) pendant un tick via HEAD/RETURN ; espaces de clés disjoints (bit de poids fort). Le calcul vanilla n'est jamais réécrit. Cache `LightValueCache` 8192 entrées vidé au tick client.
- **Deux classes selon la version** : `BlockAndTintGetterBrightnessMixin` sur 1.21.11 (`BlockAndTintGetter`), `BlockAndLightGetterBrightnessMixin` sur 26.1+ (`BlockAndLightGetter`, renommée en 26.1). Le `build.gradle.kts` choisit la classe selon `stonecutter.current.parsed` — première famille **versionnée**.
- `BlockLightFeature` + `XalOptimizer.blockLightCache()` + tick.

## 0.6.0

**Palier 1.4 — Entités (famille `entityLight`)**

- **`entityLight`** (config `entityLight`, activée par défaut) : `EntityRenderer.getPackedLightCoords(Entity, float)` recalcule la lumière de chaque entité à chaque image ; la valeur ne change pas au sein d'un tick, elle est donc mémorisée par identifiant d'entité (`LightValueCache` 1024 entrées, vidé au tick client) via HEAD (lecture) + RETURN (écriture) — le calcul vanilla n'est jamais reproduit, donc **aucune branche de version** (`getPackedLightCoords` identique 1.21.11 → 26.4).
- `EntityLightFeature` + `LightValueCache` (pur) + `XalOptimizer.entityLightCache()` + tick.

## 0.5.0

**Palier 1.3 — Texte (famille `textSplitter`)**

- **`textSplitter`** (config `textSplitter`, activée par défaut) : les **trois** `StringSplitter.stringWidth` (FormattedCharSequence, FormattedText, String) allouaient un `MutableFloat` et un lambda `FormattedCharSink` à chaque mesure ; le mixin réutilise un sink unique et un champ de largeur (même calcul, le style passe toujours par `widthProvider.getWidth(codepoint, style)`, `StringDecomposer.iterateFormatted` pour les deux autres), zéro allocation par appel. **`plainIndexAtWidth`** réutilise aussi un `WidthLimitedSink` (réplique exacte du `WidthLimitedCharSink` vanilla, package-private) et **`plainTailByWidth`** un `TailWidthSink` (réplique du lambda vanilla) au lieu d'allouer un sink / `MutableFloat` + `MutableInt` + lambda par appel. API identique sur 1.21.11 → 26.4, aucune branche de version.
- `TextSplitterFeature` + famille `textSplitter`.

## 0.4.0

**Socle des familles de mixins (Lot 0)** — pré-requis aux 4 paliers de portage Polydium.

- **`XalMixinGate`** (`mixin/XalMixinGate.java`) : `IMixinConfigPlugin` de XalOptimizer. N'applique les mixins d'une famille que si sa clé est active dans `config/xaloptimizer.json` (le maître `enabled` coupe tout) ; clé absente ou fichier illisible → famille active. Bypass de test : `-Dxaloptimizer.mixinGate=off`.
- **`MixinGatePolicy`** (logique pure) : la famille est le segment de paquet après `org.xaltar.xaloptimizer.mixin` (`mixin.particleLight.*` → `particleLight`), qui est aussi la clé de configuration. Testé par `MixinGatePolicyTest` (3 tests × 5 cibles).
- **`build.gradle.kts`** : table `familyMixins` (famille → classes) qui génère un `xaloptimizer.<famille>.mixins.json` par version avec le plugin ; `fabric.mod.json` déclare le nouveau config.

**Palier 1.1 — Particules (1er mixin)**

- **`particleLight`** (config `particleLight`, activée par défaut) : `Particle.getLightColor` (1.21.11) / `getLightCoords` (26.1+) passe par `ParticleLightCache` (cache direct-mapped 4096 entrées, vidé au tick client) au lieu de refaire une recherche de lumière à chaque tick de chaque particule. Cibles vérifiées par version : `LevelRenderer.getLightColor` (1.21.11), `LevelRenderer.getLightCoords` (26.1), `LightCoordsUtil.getLightCoords` (26.2+).
- `ParticleLightFeature` + `ParticleLightCache` (pur, testable) + accès `XalOptimizer.particleLightCache()` + tick dans `XalOptimizer.onClientTick`.
- Libellé `particleLight` dans `FeatureLabels`.

**Palier 1.1 — Particules (famille `particles`)**

- **`particles`** (config `particles`, activée par défaut) : famille de mixins qui coupe le travail inutile de `ParticleEngine` — `extract` quand aucune particule n'existe (évite le parcours des types de rendu à chaque frame), `tick` quand groupes, émetteurs et file d'ajout sont tous vides, et plafonne la file `particlesToAdd` à 2048 entrées (`add(Particle)` est `void` sur 1.21.11 comme sur 26.4). Cibles sans descripteur, stables 1.21.11 → 26.4. `ParticleExtractFeature` + famille `particles`.

## 0.3.1

- **Feature `irisGuard`** (activée par défaut, config `irisGuard`) : au démarrage, si XalVulkan et Iris sont installés, journalise l'état réel — pas de shaderpack (rendu OpenGL composé vers Vulkan), ou shaderpack actif détecté dans `config/iris.properties` avec l'avertissement du coût de readback par image. Iris n'est jamais désactivé.
- **Compatibilité XalVulkan** : `compat/XalVulkanBridge` (détection du mod, de l'état Iris, du shaderpack actif) ; `CompatRules` classe désormais `xalvulkan` en `VULKAN_READY`, et la règle qui forçait OpenGL pour Voxy devient un simple avertissement quand XalVulkan est présent (le rendu reste OpenGL interne).
- `XalOptimizer.onInitializeClient` transmet `xalvulkan` comme backend Vulkan disponible au `CompatResolver` (au lieu de `false`), ce qui laisse le mode automatique choisir Vulkan avec Sodium 0.8 et Iris 1.10.
- Libellé `irisGuard` ajouté à `FeatureLabels`.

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
