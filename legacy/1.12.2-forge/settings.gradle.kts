pluginManagement {
    repositories {
        maven("https://nexus.gtnewhorizons.com/repository/public/") {
            mavenContent { includeGroupAndSubgroups("com.gtnewhorizons") }
        }
        // Google's mirror of Maven Central, asked before Central: Central answers 429 to CI runners and Gradle then
        // fails instead of trying the next repository
        maven("https://maven-central.storage-download.googleapis.com/maven2/") { name = "MavenCentralMirror" }
        gradlePluginPortal()
        mavenCentral()
    }
    // The root buildSrc holds publishToModSites; applying one of its plugins puts it on this build's classpath
    includeBuild("../../buildSrc") { name = "root-buildSrc" }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "1.12.2-forge"
