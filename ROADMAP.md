# ROADMAP — portage Polydium → XalOptimizer

Coche au fur et à mesure. Une famille = un dossier `mixin/<famille>` = une clé de config
(gatée par `XalMixinGate`). Chaque case cochée = build + `gradlew test` verts sur les 5 cibles.

## Palier 1 — 75 mixins (10 %)

- [x] 1.1 `particleLight` — cache de lumière des particules (3 branches de version)
- [x] 1.1 `particles` — `extract`/`tick` sautés si vide, file `particlesToAdd` plafonnée (2048), **8192 particules max par groupe** (`ParticleGroup.add` versionné void/boolean au seuil 26.2) — 5 mixins
  - 1.A : `Particle.move` déjà gardé par `stoppedByCollision` + `hasPhysics` (vérifié au javap) ; `particleRotation` livré (`SingleQuadParticle.extract` sans `new Quaternionf()` par particule et par frame) ; `particleCollision` livré (`Particle.move` : `collideBoundingBox` sauté si le volume balayé est de l'air, seuil 26.2) ; rejets mesurés : `QuadParticleLayerCache` (toutes les particules renvoient les constantes statiques `Layer.OPAQUE/TRANSLUCENT/TERRAIN/ITEMS`), `ParticleCollisionReach` (la garde `MAXIMUM_COLLISION_VELOCITY_SQUARED` + `stoppedByCollision` existe déjà ; aucune portée à ajouter sans changer la sémantique), `ParticleDrawMapPool` (`QuadParticleGroup` garde **un seul** `QuadParticleRenderState` par groupe, champ `particleTypeRenderState`, déjà réutilisé chaque frame), `OpaqueParticleRenderOrder` / `OpaqueSpriteParticle` / `ParticleOitFallback` (1.21.11+ n'a plus que 4 `ParticleRenderType` — `SINGLE_QUADS`, `ITEM_PICKUP`, `ELDER_GUARDIANS`, `NO_RENDER` —, feuilles opaques/translucides unifiées dans `SingleQuadParticle$Layer`, plus de chemin OIT), `QuadParticleParallelExtract` (état de rendu et contexte GPU liés au thread de rendu), `ParticleFastExtract` (déjà couvert par la famille `particles` : `extract` sauté si vide + garde `isEmpty()` par groupe vanilla)
- [x] 1.3 `textSplitter` — `stringWidth` ×3 + `plainIndexAtWidth` + `plainTailByWidth` sans allocation
- [x] 1.3 `avatarScore` — texte de score sous le pseudo mémorisé par entité (versionné : `AbstractClientPlayer` 1.21.11 / `Entity` 26.1+)
- [x] 1.3 `textWidthCache` (étendu) — `Font.width(FormattedCharSequence)` mémorisé par identité (police + séquence, `IdentityIntCache`) en plus du cache LRU `width(String)`
- [x] 1.3 `preparedText` — cache de `Font.prepareText` (String + FormattedCharSequence) et séquence d'ordre visuel mémorisée par chaîne (3 classes, `GuiGraphics` 1.21.11 / `GuiGraphicsExtractor` 26.1+)
- [x] 1.3 `bidiFastPath` — `FormattedBidiReorder.reorder` sans `Bidi` ICU pour le texte LTR (seuil 26.4 pour `visit` à 3 arguments)
- [x] 1.3 `playerName` — `Player.getName()` mémorisé par joueur (composant littéral, copié par `PlayerTeam.formatNameForTeam`) — 1 classe, identique 1.21.11 → 26.4
- [x] 1.3 `translationTemplate` — décomposition des `TranslatableContents` sans argument mémorisée par (clé, repli, identité de `Language`) — 1 classe, calcul vanilla conservé (HEAD/RETURN)
  - 1.C rejets mesurés : `textEffect` (`Font$PreparedTextBuilder.addEffect` crée la liste d'effets au premier effet seulement ; fusionner des effets adjacents modifierait le rendu des soulignés/barrés) ; reste 1.C : `nameTag`, `glyphAtlasFreeSpace`, `preparedLanguage` → voir tableau des rejets ci-dessous
  - 1.C vérifiés et rejetés après javap : `nameTag` (plus aucune largeur calculée : `NameTagFeatureRenderer`/`extractNameTags` passent par `Font.drawInBatch` → `prepareText`, déjà couvert par `preparedText`), `glyphAtlasFreeSpace` (`FontTexture$Node.insert` sur 1.21.11–26.2 et `DynamicAtlasTree.insertInner` sur 26.3+ sont **le même algorithme** ; seul un `@Overwrite` apporterait un gain marginal au chargement), `preparedLanguage` (aucune cible : `Language`/`ClientLanguage` = simples lookups), `UnifontCache` (`UnihexProvider.getGlyph` = lookup `CodepointMap`, glyphes déjà mémoïsés par `FontSet.glyphCache`), `TextDisplaySplitter` (`TextDisplay.cacheDisplay` compare déjà texte + largeur)
- [x] 1.4 `entityLight` — `EntityRenderer.getPackedLightCoords` mémorisé par tick
- [x] 1.4 `blockLight` — `getBrightness` + `getRawBrightness` (versionné 1.21.11 / 26.1+)
- [x] 1.2 `guiItems` — compteurs d'items sans allocation + **cache de cooldown par frame** (versionné `GuiGraphics` / `GuiGraphicsExtractor`) — 4 classes
  - 1.B rejets mesurés : `itemBar` → garde `isBarVisible()` déjà présente ; `ItemStack.getHoverName()` → renvoie le nom personnalisé sinon `getItemName()` (pas d'allocation propre) ; **lignes de tooltip** → construites par `ItemStack.getTooltipLines` à partir de l'état du joueur/de la pile (recalculées à chaque frame, aucune clé d'invalidation fiable) ; le rendu du texte est déjà couvert par `preparedText` + `textWidthCache`
- [x] 1.5 `cpuMisc` — `YieldSkip` ✔ ; `mapColor` (ex-`MapColorTable`) ✔ ; `TaskWakeCoalesce` → **rejeté** (analysé : `BlockableEventLoop.schedule(R)` fait `queue.add` puis `LockSupport.unpark(getRunningThread())` par tâche ; ne pas déparker sur `queue` non vide / dans une fenêtre de temps ajouterait jusqu'à 100 µs de latence sur le thread principal via `waitForTasks` → `parkNanos(100_000)`, gain marginal) ; `BiomeColorMemo` (rejeté : vanilla cache déjà)
- [x] 1.6 `sprites` — **rejeté après javap** : en 26.x `SpriteContents.transparency()` est **précalculé** au chargement (champ final) et `getUniqueFrames()` y est précalculé dans `AnimatedTexture` ; en 1.21.11 `isTransparent(x,y,mip)` et `getUniqueFrames()` ne sont appelés qu'au bake des modèles / génération de mipmaps (chargement) → aucun coût par frame
- [x] 1.6 `blockEntities` (1.D) — `BlockEntityRenderer.shouldRender` sans `Vec3.atCenterOf` (1 classe, identique 1.21.11 → 26.4)
- [x] 1.7 `debug` — `DebugChartMerge` livré (famille versionnée `debugChart`, 3 classes, fusion des colonnes FPS/ping, TPS exclu) ; `DebugLineFastPath` déjà couvert par `f3Cache` + `preparedText`/`textWidthCache` ; `DebugEntryCache` = `f3Cache`

## Palier 2

- [x] 2.x `entityCull` — `EntityRenderDispatcher.shouldRender` mémorisé par frame (seuil 26.3 pour 6 paramètres)
- [x] `chunks` — `VisGraphScratch` livré (famille `chunks` : `EnumSet` + `IntArrayFIFOQueue` réutilisés dans `VisGraph.floodFill`) ; rejets mesurés : `SectionAirCount` (`LevelChunkSection.hasOnlyAir()` lit déjà `nonEmptyBlockCount == 0`), `FrustumBoxTest` (`Frustum.isVisible`/`cubeInFrustum` n'allouent rien, arithmétique JOML `FrustumIntersection`), `MipmapCoverage` (`MipmapGenerator.generateMipLevels` n'est appelé qu'au chargement des sprites, et 26.4 précalcule déjà `Transparency`)
- [x] `occlusion` — **rejeté** : `SectionOcclusionGraph` est déjà un graphe incrémental (mise à jour partielle/`runUpdates`), aucune allocation par frame trouvée ; l'API diverge totalement entre 1.21.11 (`update(boolean, Camera, Frustum, List, LongOpenHashSet)`) et 26.4 (`update(CameraRenderState, int, ChunkLoadingRenderState)`)
- [x] `buffers` — **rejeté** : gestion GPU au niveau du backend (`blaze3d` en 1.21.11, `com.mojang.renderpearl` en 26.x), aucun point d'entrée commun aux 5 cibles ; les pools existants (`SectionBufferBuilderPool`, `GlTransientMemory`) ne sont pas sollicités par frame
- [x] `models` — livré (famille `models`, 2 mixins) : `ModelPart.translateAndRotate` sans `new Quaternionf()` par partie et par frame (seuil 26.3 pour `mulPose` → `rotate`) + `ModelPart.Cube.compile` sans `new Vector3f()` par cube et par frame ; `TransformDirectWrite` rejeté (`PoseStack.translate`/`scale`/`mulPose(Matrix4fc)` écrivent directement dans la matrice, aucune allocation)
- [x] `skyFog` — **rejeté** : `GameRenderer` n'a **qu'un seul site d'appel** `FogRenderer.setupFog` par frame (vérifié au bytecode 1.21.11 et 26.4) → mémoïser `computeFogColor` n'apporte rien ; seule l'allocation d'un `Vector4f` par frame (1.21.11) serait évitée, et la signature change entre 1.21.11 (`Vector4f` retourné) et 26.4 (`FogData` + paramètre `boolean`)

## Palier 3 — moitié (~365 mixins)

- [x] `sodium` — **rejeté** : aucune dépendance mod dans le projet (`fabric.mod.json` ne dépend que de `fabricloader`/`minecraft`/`java`) et build hors-ligne → classes Sodium absentes du classpath, impossible de compiler ni vérifier un mixin d'interop (`remap = false` + application conditionnelle à la présence du mod, non gérée par `XalMixinGate` actuellement)
- [x] `outline` — **rejeté** : `extractBlockOutline`/`renderBlockOutline`/`renderHitOutline` (1.21.11) et `submitBlockOutline`/`submitHitOutline` (26.4) n'allouent rien par frame hormis le `BlockOutlineRenderState` (retenu par le `LevelRenderState`) ; le rendu est déjà batché (`RenderTypes.lines`/`secondaryBlockOutline` + `MultiBufferSource`) ; le rendu par scissor réécrirait le pipeline vanilla, avec en plus une divergence extract/render vs submit entre les deux ères
- [x] `startup` — livré (famille `startup` : `Language.loadFromJson` saute la regex de format quand la valeur ne contient pas `%`)
- [x] `iris` — **rejeté** : même raison que `sodium` (aucune dépendance Iris disponible, hors-ligne) ; `irisGuard` (avertissement sans mixin) reste en place
- [x] `audio` — **rejeté** : `SoundEngine.tickInGameSound` alloue un `new Vec3` par son tickable et par tick, mais ce `Vec3` est capturé par le lambda passé à `ChannelHandle.execute(...)` → `ChannelAccess.executor` (**asynchrone**, vérifié au bytecode) ; le réutiliser créerait une course de données. `updateSource`/`ListenerTransform` empruntent le même chemin asynchrone

## Palier 4 — trois quarts (~545 mixins)

- [x] reste `sodium` / `buffers` / `sprites` / `models` — `models` livré (Palier 2), `buffers` rejeté (Palier 2), `sprites` rejeté (Palier 1), `sodium` rejeté (Palier 3)
- [x] `compat` — **rejeté** : punchy, atmospherics, xaero, wwaypoints, bobby, dh, skyboxify ne sont pas installés dans l'environnement (aucun jar dans `run/mods` ni dans le cache Gradle) et le projet n'a aucune dépendance mod ; ces mixins exigeraient `remap = false` + application conditionnelle par mod, non vérifiable hors-ligne

## Cibles vérifiées puis REJETÉES (ne pas refaire)

| Piste | Raison mesurée |
|---|---|
| `guiItems` — réutiliser `TrackingItemStackRenderState` | l'état est **retenu** par `GuiItemRenderState` (rendu différé) → corruption des items soumis |
| `BiomeColors.getAverageGrassColor` | déjà caché par vanilla (`BlockTintCache` du `ClientLevel`) |
| `itemBar` / `renderItemBar` | garde `isBarVisible()` déjà présente (vérifié au javap) |
| `ItemStack.getHoverName()` | renvoie le nom personnalisé sinon `getItemName()` (pas d'allocation propre) |
| `Particle.move` | déjà gardé par `stoppedByCollision` + `hasPhysics` |
| `UnifontCache` | `UnihexProvider.getGlyph(int)` = lookup `CodepointMap` ; glyphes déjà mémoïsés par `FontSet.glyphCache` |
| `TextDisplaySplitter` | `Display$TextDisplay.cacheDisplay` compare déjà texte + largeur (`clientDisplayCache` par entité) |
| `nameTag` (largeur) | plus aucune largeur calculée : `NameTagFeatureRenderer` (1.21.11) / `extractNameTags` (26.4) passent par `Font.drawInBatch` → `prepareText`, déjà couvert par `preparedText` |
| `glyphAtlasFreeSpace` | `FontTexture$Node.insert` (1.21.11–26.2) et `DynamicAtlasTree.insertInner` (26.3+) sont **le même algorithme** ; aucun gain mesurable hors `@Overwrite` (chargement uniquement) |
| `preparedLanguage` | aucune cible : `Language` / `ClientLanguage` = simples lookups de map |
| `Font.width(FormattedText)` → déléguer à `width(getVisualOrderText())` | `MutableComponent` n'invalide **pas** son `visualOrderText`/`decomposedWith` sur `append`/`setStyle` (vérifié au javap) → une largeur déléguée serait périmée après mutation, alors que `width(FormattedText)` vanilla lit le contenu courant |

## Règle de versionnage (remplace les anciens « rejets pour divergence »)

Un écart de version n'est **pas** un motif de rejet : la cible devient une **famille versionnée**
(une clé de config, deux classes choisies par `parsedVersion` dans `familyMixins`, la famille
n'apparaissant dans `fabric.mod.json` que sur les versions concernées). Seuls restent rejetés
les cas du tableau ci-dessus (déjà caché par vanilla / aucun gain / objet retenu par un RenderState).

| Cible | Versionnage à faire |
|---|---|
| `blockEntities` | `BlockEntityRenderDispatcher` réécrit en 26.x → 2 classes |
| `particleTick` | `ParticleGroup.tickParticles` : `method_74286` (1.21.11) vs `lambda$tickParticles$0` (26.4) |
| `sprites` | `SpriteContents.transparency()` absent en 1.21.11 (et `getUniqueFrames()` `IntStream` vs `IntList` en 26.4) |
| `skyFog` | `FogRenderer.setupFog` : `Vector4f` (1.21.11) vs `FogData` (26.4) |
| `guiItems` (suite) | `GuiGraphics` (1.21.11) vs `GuiGraphicsExtractor` (26.1+) |
