pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // VTM releases after 0.25.0 are not on Maven Central; JitPack builds them from the tags.
        // Only VTM may come from here.
        maven("https://jitpack.io") {
            content { includeGroup("com.github.mapsforge.vtm") }
        }
    }
}

rootProject.name = "Roadbook Navigator"
include(":app")
include(":core")
include(":geo")
include(":location")
include(":map")
include(":odometer")
include(":roadbook")
include(":settings")
