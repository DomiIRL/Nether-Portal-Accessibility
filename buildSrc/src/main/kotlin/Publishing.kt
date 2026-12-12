import me.modmuss50.mpp.ModPublishExtension
import me.modmuss50.mpp.platforms.modrinth.ModrinthEnvironment
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.file.RegularFile
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.configure

// Uploads one node's jar to Modrinth and CurseForge through `publishMods`. Without the tokens in the
// environment it only does a dry run, so the task can be checked locally. PREBUILT_JAR, an absolute path or one
// relative to the root project, uploads that file instead and builds nothing, so a retry uploads the same jar.
fun Project.publishToModSites(jar: Provider<RegularFile>, loader: String, minecraftVersions: List<String>, java: JavaVersion,
                               modrinthRequires: List<String> = emptyList(), curseforgeRequires: List<String> = emptyList()) {
    pluginManager.apply("me.modmuss50.mod-publish-plugin")

    val modVersion = version.toString().substringBefore('+')
    val modrinthToken = providers.environmentVariable("MODRINTH_TOKEN")
    val curseforgeToken = providers.environmentVariable("CURSEFORGE_TOKEN")
    val prebuiltJar = providers.environmentVariable("PREBUILT_JAR").orNull
    val loaderName = loader.replaceFirstChar { it.uppercase() }.replace("forge", "Forge")

    extensions.configure<ModPublishExtension> {
        if (prebuiltJar != null) {
            file.set(rootProject.layout.projectDirectory.file(prebuiltJar))
        } else {
            file.set(jar)
        }
        version.set(project.version.toString())
        displayName.set("$modVersion for ${minecraftVersions.last()} $loaderName")
        changelog.set(providers.environmentVariable("RELEASE_CHANGELOG").orElse(""))
        type.set(
            when {
                "alpha" in modVersion -> ALPHA
                "beta" in modVersion -> BETA
                else -> STABLE
            }
        )
        modLoaders.add(loader)
        dryRun.set(modrinthToken.orNull == null || curseforgeToken.orNull == null)

        modrinth {
            accessToken.set(modrinthToken)
            projectId.set("Dk92EgLK")
            environment.set(ModrinthEnvironment.CLIENT_ONLY)
            this.minecraftVersions.addAll(minecraftVersions)
            modrinthRequires.forEach { requires(it) }
        }

        curseforge {
            accessToken.set(curseforgeToken)
            projectId.set("623726")
            this.minecraftVersions.addAll(minecraftVersions)
            javaVersions.add(java)
            client.set(true)
            server.set(false)
            curseforgeRequires.forEach { requires(it) }
        }
    }
}
