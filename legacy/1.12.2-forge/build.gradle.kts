// Forge 1.12.2 is older than anything ModDevGradle or ForgeGradle 7 can set up, so it is its own Gradle build on
// RetroFuturaGradle. Mixins come from MixinBooter, which reads the MixinConfigs manifest entry.
plugins {
    id("com.gtnewhorizons.retrofuturagradle") version "2.0.3"
    id("neoforge-mutex")
}

val root = file("../..")
val modVersion = Regex("""(?m)^mod\.version\s*=\s*"([^"]+)"""")
    .find(root.resolve("stonecutter.properties.toml").readText())!!.groupValues[1]

version = "$modVersion+1.12.2-forge"
group = "dev.svrt.domiirl"
base.archivesName = "NetherPortalAccessibility"

java.toolchain {
    languageVersion = JavaLanguageVersion.of(8)
    // Azul has Java 8 builds for every platform, macOS arm64 included
    vendor = JvmVendorSpec.AZUL
}

minecraft {
    mcVersion = "1.12.2"
    mcpMappingChannel = "stable"
    mcpMappingVersion = "39"
    username = "Developer"
}

repositories {
    maven("https://maven.cleanroommc.com") { mavenContent { includeGroup("zone.rong"); includeGroupAndSubgroups("com.cleanroommc") } }
}

dependencies {
    val mixin = modUtils.enableMixins("zone.rong:mixinbooter:12.3", "portal_accessibility.refmap.json") as String
    implementation(mixin) { isTransitive = false }
    annotationProcessor(mixin)
}

tasks {
    processResources {
        val props = mapOf("version" to modVersion)
        inputs.properties(props)
        filesMatching("mcmod.info") { expand(props) }
        from(root.resolve("src/main/resources/assets")) { into("assets") }
    }

    jar {
        from(root.resolve("LICENSE")) { rename { "${it}_NetherPortalAccessibility" } }
        manifest.attributes("MixinConfigs" to "portal_accessibility.mixins.json")
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds the reobfuscated mod jar and copies it to the root build/libs/<mod version>/"
        from(named<org.gradle.jvm.tasks.Jar>("reobfJar").flatMap { it.archiveFile })
        into(root.resolve("build/libs/$modVersion"))
    }
}

publishToModSites(tasks.named<org.gradle.jvm.tasks.Jar>("reobfJar").flatMap { it.archiveFile }, "forge", listOf("1.12.2"), JavaVersion.VERSION_1_8,
    modrinthRequires = listOf("mixinbooter"), curseforgeRequires = listOf("mixin-booter"))
