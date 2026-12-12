// Forge 1.7.10 on RetroFuturaGradle, like legacy/1.12.2-forge. Mixins come from UniMixins; LoadingPlugin registers
// the mixin config, since nothing on 1.7.10 reads a MixinConfigs manifest entry.
plugins {
    id("com.gtnewhorizons.retrofuturagradle") version "2.0.3"
    id("neoforge-mutex")
}

val root = file("../..")
val modVersion = Regex("""(?m)^mod\.version\s*=\s*"([^"]+)"""")
    .find(root.resolve("stonecutter.properties.toml").readText())!!.groupValues[1]

version = "$modVersion+1.7.10-forge"
group = "dev.svrt.domiirl"
base.archivesName = "NetherPortalAccessibility"

java.toolchain {
    languageVersion = JavaLanguageVersion.of(8)
    // Azul has Java 8 builds for every platform, macOS arm64 included
    vendor = JvmVendorSpec.AZUL
}

minecraft {
    mcVersion = "1.7.10"
    mcpMappingChannel = "stable"
    mcpMappingVersion = "12"
    username = "Developer"
}

repositories {
    maven("https://nexus.gtnewhorizons.com/repository/public/") { mavenContent { includeGroup("io.github.legacymoddingmc") } }
}

dependencies {
    val mixin = modUtils.enableMixins("io.github.legacymoddingmc:unimixins:0.3.1:dev", "portal_accessibility.refmap.json") as String
    compileOnly(mixin) { isTransitive = false }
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
        manifest.attributes(
            "FMLCorePlugin" to "dev.svrt.domiirl.portal_accessibility.LoadingPlugin",
            "FMLCorePluginContainsFMLMod" to "true",
        )
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds the reobfuscated mod jar and copies it to the root build/libs/<mod version>/"
        from(named<org.gradle.jvm.tasks.Jar>("reobfJar").flatMap { it.archiveFile })
        into(root.resolve("build/libs/$modVersion"))
    }
}

publishToModSites(tasks.named<org.gradle.jvm.tasks.Jar>("reobfJar").flatMap { it.archiveFile }, "forge", listOf("1.7.10"), JavaVersion.VERSION_1_8,
    modrinthRequires = listOf("unimixins"), curseforgeRequires = listOf("unimixins"))
