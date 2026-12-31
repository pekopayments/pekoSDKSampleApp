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

fun requiredProperty(name: String): String = providers.gradleProperty(name).orNull
    ?: error("$name is missing. Add it to ~/.gradle/gradle.properties (see README.md).")

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // Add JitPack if not already present
        maven { url = uri("https://www.jitpack.io") }
        // Add Peko SDK Azure Artifacts Maven repository
        maven {
            url = uri(requiredProperty("PEKOSDK_ARTIFACTS_URL"))
            credentials {
                username = "azure"
                password = requiredProperty("PEKOSDK_PASSWORD")
            }
        }
    }
}

rootProject.name = "PekoPartnerSampleApp"
include(":app")
