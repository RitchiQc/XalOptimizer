import dev.kikugie.loomx.LoomCompatProjectExtension
import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import me.modmuss50.mpp.ReleaseType
import me.modmuss50.mpp.platforms.modrinth.ModrinthEnvironment

plugins {
    java
    id("dev.kikugie.loom-back-compat")
    id("me.modmuss50.mod-publish-plugin") version "2.2.0"
}

val stonecutter = extensions.getByName("stonecutter") as StonecutterBuildExtension
val (versionTag, loaderTag) = stonecutter.current.project.split("-", limit = 2)
stonecutter.properties.tags(versionTag, loaderTag)

val mcVersion: String = stonecutter.current.version
val legacy: Boolean = stonecutter.current.parsed < "26.1"
val loomx = extensions.getByType(LoomCompatProjectExtension::class.java)

val modId: String = property("mod.id") as String
val modName: String = property("mod.name") as String
val modVersion: String = property("mod.version") as String
val modGroup: String = property("mod.group") as String
val modMcCompat: String = property("mod.mc_compat") as String
val fabricLoaderVersion: String = property("deps.fabric_loader") as String
val xallibVersion: String = property("deps.xallib") as String
val modmenuVersion: String = property("deps.modmenu") as String
val javaVersion: Int = (property("deps.java") as String).toInt()

group = modGroup
version = "$modVersion+$mcVersion"

base {
    archivesName.set(modId)
}

repositories {
    mavenLocal()
    maven("https://jitpack.io")
    maven("https://maven.terraformersmc.com/releases/") {
        content {
            includeGroup("com.terraformersmc")
        }
    }
    mavenCentral()
}

java {
    sourceCompatibility = JavaVersion.toVersion(javaVersion)
    targetCompatibility = JavaVersion.toVersion(javaVersion)
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(javaVersion)
    options.encoding = "UTF-8"
}

dependencies {
    add("minecraft", "com.mojang:minecraft:$mcVersion")
    loomx.applyMojangMappings()
    add("modImplementation", "net.fabricmc:fabric-loader:$fabricLoaderVersion")
    add("implementation", "org.xaltar:xallib:$xallibVersion")
    add("include", "org.xaltar:xallib:$xallibVersion")
    val modmenuDependency = "com.terraformersmc:modmenu:$modmenuVersion"
    if (legacy) {
        add("modCompileOnly", modmenuDependency)
    } else {
        add("compileOnly", modmenuDependency)
    }
    add("testImplementation", "org.junit.jupiter:junit-jupiter:5.11.4")
    add("testRuntimeOnly", "org.junit.platform:junit-platform-launcher")
}

tasks.processResources {
    val f3ClientList = if (stonecutter.current.parsed < "26.4") {
        "[\"F3CacheMixin\", \"DebugScreenOverlayInvoker\"]"
    } else {
        "[\"F3CacheMixin264\"]"
    }
    val latencyClientList = if (stonecutter.current.parsed >= "26.2") {
        "[\"VulkanBackendAntiLagMixin\", \"VulkanGpuSurfaceAntiLagMixin\", \"VulkanDeviceAntiLagMixin\"]"
    } else {
        "[]"
    }
    val compatLevel = if (legacy) "JAVA_21" else "JAVA_25"
    // Familles de mixins gatées par XalMixinGate : une famille = un dossier
    // `mixin/<famille>` = une clé de configuration. Une famille peut être limitée à
    // une plage de versions (certaines classes n'existent pas partout).
    val parsedVersion = stonecutter.current.parsed
    val familyMixins = buildMap {
        put("entityLight", listOf("entityLight.EntityRendererLightMixin"))
        // shouldRender gagne un partialTick en 26.3 (5 -> 6 paramètres).
        put(
            "entityCull",
            if (parsedVersion < "26.3") {
                listOf("entityCull.EntityRenderDispatcherCullMixin")
            } else {
                listOf("entityCull.EntityRenderDispatcherCullPartialMixin")
            },
        )
        // BlockAndTintGetter (1.21.11) devient BlockAndLightGetter à partir de 26.1 :
        // une seule famille, une classe par plage de versions.
        put(
            "blockLight",
            if (parsedVersion < "26.1") {
                listOf("blockLight.BlockAndTintGetterBrightnessMixin")
            } else {
                listOf("blockLight.BlockAndLightGetterBrightnessMixin")
            },
        )
        put("textSplitter", listOf("textSplitter.StringSplitterWidthMixin"))
        // GuiGraphics (1.21.11) devient GuiGraphicsExtractor a partir de 26.1.
        put(
            "preparedText",
            if (parsedVersion < "26.1") {
                listOf("preparedText.FontPreparedTextMixin", "preparedText.GuiGraphicsTextMixin")
            } else {
                listOf("preparedText.FontPreparedTextMixin", "preparedText.GuiGraphicsExtractorTextMixin")
            },
        )
        put("bidiFastPath", listOf("bidiFastPath.FormattedBidiReorderMixin"))
        put("mapColor", listOf("mapColor.MapColorPackedMixin"))
        put("translationTemplate", listOf("translationTemplate.TranslatableContentsDecomposeMixin"))
        put("blockEntities", listOf("blockEntities.BlockEntityRendererCullMixin"))
        // QuadParticleRenderState : client.renderer.state (1.21.11) puis .state.level (26.1+).
        put("particleRotation",
            if (parsedVersion < "26.1") {
                listOf("particleRotation.SingleQuadParticleRotationMixin")
            } else {
                listOf("particleRotation.SingleQuadParticleRotation261Mixin")
            },
        )
        put("playerName", listOf("playerName.PlayerNameMixin"))
        put("models", listOf("models.ModelPartMixin", "models.ModelPartCubeMixin"))
        put("chunks", listOf("chunks.VisGraphScratchMixin"))
        put("startup", listOf("startup.LanguageLoadMixin"))
        // collideBoundingBox : surcharge Entity (1.21.11-26.1) puis CollisionContext (26.2+).
        put(
            "particleCollision",
            if (parsedVersion < "26.2") {
                listOf("particleCollision.ParticleMoveMixin")
            } else {
                listOf("particleCollision.ParticleMove262Mixin")
            },
        )
        // AbstractDebugChart : drawChart/drawDimensions (1.21.11), extractRenderState a
        // 3 params (26.1-26.2) puis 4 params (26.3+) avec GuiGraphicsExtractor.
        put(
            "debugChart",
            when {
                parsedVersion < "26.1" -> listOf("debugChart.AbstractDebugChartMergeMixin")
                parsedVersion < "26.3" -> listOf("debugChart.AbstractDebugChartMerge261Mixin")
                else -> listOf("debugChart.AbstractDebugChartMerge263Mixin")
            },
        )
        // belowNameDisplay : AbstractClientPlayer (1.21.11) puis Entity (26.1+).
        put(
            "avatarScore",
            if (parsedVersion < "26.1") {
                listOf("avatarScore.AbstractClientPlayerScoreMixin")
            } else {
                listOf("avatarScore.EntityScoreMixin")
            },
        )
        put("yieldSkip", listOf("yieldSkip.BlockableEventLoopYieldMixin"))
        // GuiGraphics (1.21.11) devient GuiGraphicsExtractor à partir de 26.1.
        put(
            "guiItems",
            if (parsedVersion < "26.1") {
                listOf("guiItems.GuiGraphicsItemCountMixin", "guiItems.GuiGraphicsItemCooldownMixin")
            } else {
                listOf(
                    "guiItems.GuiGraphicsExtractorItemCountMixin",
                    "guiItems.GuiGraphicsExtractorItemCooldownMixin",
                )
            },
        )
        put("particleLight", listOf("particleLight.ParticleLightMixin"))
        put(
            "particles",
            listOf(
                "particles.ParticleEngineExtractMixin",
                "particles.ParticleEngineTickMixin",
                "particles.ParticleEngineCapMixin",
            ) + if (parsedVersion < "26.2") {
                // ParticleGroup.add est void jusqu'a 26.1, boolean a partir de 26.2.
                listOf("particles.ParticleGroupCapMixin")
            } else {
                listOf("particles.ParticleGroupCapReturnMixin")
            },
        )
        // Les familles spécifiques à une plage de versions s'ajoutent ici avec un
        // `if (parsedVersion < "26.1") { ... }` (ex. BlockAndTintGetter, renommé
        // BlockAndLightGetter en 26.1).
    }
    val familyJsons = familyMixins.mapValues { (_, mixins) ->
        val list = mixins.joinToString(", ") { "\"$it\"" }
        "{\n" +
            "  \"required\": true,\n" +
            "  \"package\": \"org.xaltar.xaloptimizer.mixin\",\n" +
            "  \"plugin\": \"org.xaltar.xaloptimizer.mixin.XalMixinGate\",\n" +
            "  \"compatibilityLevel\": \"$compatLevel\",\n" +
            "  \"client\": [$list],\n" +
            "  \"injectors\": {\n" +
            "    \"defaultRequire\": 1\n" +
            "  }\n" +
            "}\n"
    }
    inputs.property("familyJsons", familyJsons)
    // Entrées « mixins » de fabric.mod.json pour les familles présentes sur cette
    // version (une famille limitée à une plage de versions disparaît des autres).
    val familyMixinConfigs = familyJsons.keys.joinToString(",\n    ") {
        "{\n      \"config\": \"xaloptimizer.$it.mixins.json\",\n      \"environment\": \"client\"\n    }"
    }
    inputs.property("familyMixinConfigs", familyMixinConfigs)
    val props = mapOf(
        "id" to modId,
        "name" to modName,
        "version" to "$modVersion+$mcVersion",
        "mc_compat" to modMcCompat,
        "java" to javaVersion.toString(),
        "mixin_compat" to compatLevel,
        "familyMixinConfigs" to familyMixinConfigs,
    )
    inputs.properties(props)
    filesMatching("fabric.mod.json") { expand(props) }
    filesMatching("*.mixins.json") { expand(props) }
    val f3MixinsJson = "{\n" +
        "  \"required\": true,\n" +
        "  \"package\": \"org.xaltar.xaloptimizer.mixin\",\n" +
        "  \"plugin\": \"org.xaltar.xaloptimizer.mixin.XalMixinGate\",\n" +
        "  \"compatibilityLevel\": \"$compatLevel\",\n" +
        "  \"client\": $f3ClientList,\n" +
        "  \"injectors\": {\n" +
        "    \"defaultRequire\": 1\n" +
        "  }\n" +
        "}\n"
    val latencyMixinsJson = "{\n" +
        "  \"required\": true,\n" +
        "  \"package\": \"org.xaltar.xaloptimizer.mixin\",\n" +
        "  \"plugin\": \"org.xaltar.xaloptimizer.mixin.XalMixinGate\",\n" +
        "  \"compatibilityLevel\": \"$compatLevel\",\n" +
        "  \"client\": $latencyClientList,\n" +
        "  \"injectors\": {\n" +
        "    \"defaultRequire\": 1\n" +
        "  }\n" +
        "}\n"
    inputs.property("f3MixinsJson", f3MixinsJson)
    inputs.property("latencyMixinsJson", latencyMixinsJson)
    doLast {
        val outDir = destinationDirectory.get().asFile
        outDir.resolve("xaloptimizer.f3.mixins.json").writeText(f3MixinsJson)
        outDir.resolve("xaloptimizer.latency.mixins.json").writeText(latencyMixinsJson)
        familyJsons.forEach { (family, json) ->
            outDir.resolve("xaloptimizer.$family.mixins.json").writeText(json)
        }
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.jar {
    from(rootProject.file("LICENSE.md"))
    from(rootProject.file("NOTICE"))
}

val modrinthId = (findProperty("publish.modrinth") as String?)?.takeIf { it.isNotBlank() }
val modrinthToken = ((findProperty("publish.modrinth.token") as String?)
    ?: System.getenv("XAL_MODRINTH_TOKEN"))?.takeIf { it.isNotBlank() }
val mcReleases: List<String> = stonecutter.properties
    .rawOrNull("mod", "mc_releases")
    ?.asList()
    ?.map { it.toString() }
    .orEmpty()
    .ifEmpty { listOf(mcVersion) }

publishMods {
    file = loomx.modJar.flatMap { it.archiveFile }
    displayName = "$modId $modVersion+$mcVersion"
    version = "$modVersion+$mcVersion"
    changelog = providers.provider { rootProject.file("CHANGELOG.md").readText() }
    type = ReleaseType.STABLE
    modLoaders.add("fabric")
    dryRun = modrinthId == null || modrinthToken == null
    if (modrinthId != null) {
        modrinth {
            projectId = modrinthId
            accessToken = modrinthToken.orEmpty()
            minecraftVersions.addAll(mcReleases)
            environment = ModrinthEnvironment.CLIENT_ONLY
        }
    }
}
