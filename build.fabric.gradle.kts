plugins {
    id("dev.kikugie.loom-back-compat")
}

fun prop(key: String): String = sc.properties[key]

version = "${prop("mod.version")}+${sc.current.version}-fabric"
group = prop("mod.group")
base.archivesName = prop("mod.archives_name")

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    sc.current.parsed >= "1.18" -> JavaVersion.VERSION_17
    sc.current.parsed >= "1.17" -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}

// Loom can only split client and common for Minecraft versions with a bundled server jar; below that the client
// set is compiled into the one merged jar, as on Forge
val splitSourceSets = sc.current.parsed >= "1.18"
if (!splitSourceSets) {
    val client: SourceSet by sourceSets.creating
    sourceSets.main {
        java.source(client.java)
        resources.source(client.resources)
    }
}

loom {
    if (splitSourceSets) splitEnvironmentSourceSets()

    mods {
        register("portal_accessibility") {
            sourceSet(sourceSets.main.get())
            if (splitSourceSets) sourceSet(sourceSets.getByName("client"))
        }
    }

    runConfigs.all {
        runDirectory = rootProject.file("run")
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    // Mojang mappings below 26.1, a no-op on the unobfuscated versions
    loomx.applyMojangMappings()

    // loom-back-compat turns mod* configurations into plain ones from 26.1 on
    modImplementation("net.fabricmc:fabric-loader:${prop("deps.fabric_loader")}")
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
        )
        inputs.properties(props)
        filesMatching("fabric.mod.json") { expand(props) }

        // The mixin config targets Java 17; older games run on an older JVM whose Mixin rejects that level
        if (requiredJava < JavaVersion.VERSION_17) {
            filesMatching("portal_accessibility.mixins.json") { filter { it.replace("JAVA_17", "JAVA_${requiredJava.majorVersion}") } }
        }
        exclude("META-INF/neoforge.mods.toml", "META-INF/mods.toml", "pack.mcmeta")
    }

    withType<Jar> {
        from(rootProject.file("LICENSE")) { rename { "${it}_NetherPortalAccessibility" } }
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds the mod jar and copies it to the root build/libs/<mod version>/"
        from(loomx.modJar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.dir("libs/${prop("mod.version")}"))
    }
}

publishToModSites(loomx.modJar.flatMap { it.archiveFile }, "fabric", (sc.properties.raw("mod", "mc_releases") as List<*>).map { it.toString() }, requiredJava)
