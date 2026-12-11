// Forge up to 1.20.4 runs on SRG names, so jars are reobfuscated and mixins need a refmap.
// ForgeGradle 7 only covers the Mojang-named Forge from 1.20.6 on; ModDevGradle's legacy plugin handles these
plugins {
    id("net.neoforged.moddev.legacyforge") version "2.0.148"
    id("neoforge-mutex")
}

fun prop(key: String): String = sc.properties[key]

version = "${prop("mod.version")}+${sc.current.version}-forge"
group = prop("mod.group")
base.archivesName = prop("mod.archives_name")

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "1.18" -> JavaVersion.VERSION_17
    sc.current.parsed >= "1.17" -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}

// Forge has no environment-split source sets. The client set only exists so Stonecutter processes
// src/client; its sources compile into the one mod jar.
val client: SourceSet by sourceSets.creating
sourceSets.main {
    java.source(client.java)
    resources.source(client.resources)
}

legacyForge {
    version = "${sc.current.version}-${prop("deps.forge")}"

    mods {
        register("portal_accessibility") {
            sourceSet(sourceSets.main.get())
        }
    }

    runs {
        register("client") {
            client()
            gameDirectory = rootProject.file("run/forge")
        }
        register("server") {
            server()
            gameDirectory = rootProject.file("run/forge")
            programArgument("--nogui")
        }
    }
}

mixin {
    add(sourceSets.main.get(), "portal_accessibility.refmap.json")
    config("portal_accessibility.mixins.json")
}

dependencies {
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava
    toolchain.languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
}

tasks {
    processResources {
        val props = mapOf(
            "version" to prop("mod.version"),
            "minecraft" to prop("mod.mc_compat"),
            "pack_format" to "\"pack_format\": ${prop("mod.pack_format")}",
        )
        inputs.properties(props)
        filesMatching(listOf("META-INF/mods.toml", "pack.mcmeta")) { expand(props) }
        // The mixin config targets Java 17; older games run on an older JVM whose Mixin rejects that level
        if (requiredJava < JavaVersion.VERSION_17) {
            filesMatching("portal_accessibility.mixins.json") { filter { it.replace("JAVA_17", "JAVA_${requiredJava.majorVersion}") } }
        }
        // The mixin config names the refmap the annotation processor writes
        filesMatching("portal_accessibility.mixins.json") {
            filter { line -> if (line.trimStart().startsWith("\"package\"")) "$line\n  \"refmap\": \"portal_accessibility.refmap.json\"," else line }
        }
        exclude("fabric.mod.json", "META-INF/neoforge.mods.toml")
    }

    named("createMinecraftArtifacts") {
        dependsOn("stonecutterGenerate")
    }

    withType<Jar> {
        from(rootProject.file("LICENSE")) { rename { "${it}_NetherPortalAccessibility" } }
        manifest.attributes("MixinConfigs" to "portal_accessibility.mixins.json")
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds the reobfuscated mod jar and copies it to the root build/libs/<mod version>/"
        from(named<Jar>("reobfJar").flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.dir("libs/${prop("mod.version")}"))
    }
}

publishToModSites(tasks.named<Jar>("reobfJar").flatMap { it.archiveFile }, "forge", listOf(sc.current.version), requiredJava)
