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
    val props = mapOf(
        "id" to modId,
        "name" to modName,
        "version" to "$modVersion+$mcVersion",
        "mc_compat" to modMcCompat,
        "java" to javaVersion.toString(),
        "mixin_compat" to if (legacy) "JAVA_21" else "JAVA_25",
    )
    inputs.properties(props)
    filesMatching("fabric.mod.json") { expand(props) }
    filesMatching("*.mixins.json") { expand(props) }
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
    val f3MixinsJson = "{\n" +
        "  \"required\": true,\n" +
        "  \"package\": \"org.xaltar.xaloptimizer.mixin\",\n" +
        "  \"compatibilityLevel\": \"$compatLevel\",\n" +
        "  \"client\": $f3ClientList,\n" +
        "  \"injectors\": {\n" +
        "    \"defaultRequire\": 1\n" +
        "  }\n" +
        "}\n"
    val latencyMixinsJson = "{\n" +
        "  \"required\": true,\n" +
        "  \"package\": \"org.xaltar.xaloptimizer.mixin\",\n" +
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
