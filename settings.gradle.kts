pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "Nuvio"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

// Skip Android modules when building/running desktop only (no ANDROID_HOME / sdk.dir needed).
val nuvioDesktopOnly =
    startParameter.projectProperties["nuvioDesktopOnly"] == "true" ||
        System.getenv("NUVIO_DESKTOP_ONLY")?.equals("true", ignoreCase = true) == true ||
        System.getenv("NUVIO_DESKTOP_ONLY") == "1"

include(":composeApp")
include(":desktopSentry")
if (!System.getProperty("os.name").contains("win", ignoreCase = true)) {
    include(":composeMediaPlayer")
    project(":composeMediaPlayer").projectDir = file("vendor/compose-media-player/mediaplayer")
}
if (!nuvioDesktopOnly) {
    include(":androidApp")
    include(":baselineprofile")
}
