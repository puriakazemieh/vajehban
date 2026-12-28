pluginManagement {
    repositories {
        maven { url = uri("https://maven.myket.ir") }
        maven { url = uri("https://srepo.tosantechno.net/repository/maven-group/") }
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
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        maven { url = uri("https://maven.myket.ir") }
        maven { url = uri("https://srepo.tosantechno.net/repository/maven-group/") }
        google()
        mavenCentral()
        ivy {
            name = "Node Distributions"
            url = uri("https://nodejs.org/dist")
            patternLayout {
                artifact("v[revision]/[artifact](-v[revision]-[classifier]).[ext]")
            }
            metadataSources { artifact() }
            content { includeModule("org.nodejs", "node") }
        }
    }
}

rootProject.name = "Vajehban"

include(":app")
include(":composeApp")

// Core modules
include(":core:common")
include(":core:domain")
include(":core:data-contract")
include(":core:database")
include(":core:data")
include(":core:designsystem")
include(":core:preferences")
include(":core:network")
include(":core:storage")
include(":core:leitner")
include(":core:drill")
include(":core:linguistics")
include(":core:audio")

// Server
include(":server")

// Feature containers
include(":feature-container:home")
include(":feature-container:onboarding")

// Feature share
include(":feature-share:leitner")
include(":feature-share:addword")
include(":feature-share:review")
include(":feature-share:wordbag")
include(":feature-share:exam")
include(":feature-share:dictionary")
include(":feature-share:practice")
include(":feature-share:lessons")
include(":feature-share:library")
include(":feature-share:notes")
include(":feature-share:ai-chat")
include(":feature-share:stats")
include(":feature-share:settings")
include(":feature-share:courses")
