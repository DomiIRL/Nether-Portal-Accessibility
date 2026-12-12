pluginManagement {
    repositories {
        maven("https://nexus.gtnewhorizons.com/repository/public/") {
            mavenContent { includeGroupAndSubgroups("com.gtnewhorizons") }
        }
        gradlePluginPortal()
        mavenCentral()
    }
    // The root buildSrc holds publishToModSites; applying one of its plugins puts it on this build's classpath
    includeBuild("../../buildSrc") { name = "root-buildSrc" }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "1.7.10-forge"
