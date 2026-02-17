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
        maven ( url = "https://repo.eclipse.org/repositories/paho-releases/" )
        maven ( url = "https://repo.eclipse.org/repositories/paho-snapshots/" )
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven ( url = "https://repo.eclipse.org/repositories/paho-releases/" ) // <-- JitPack для форка
        maven ( url = "https://repo.eclipse.org/repositories/paho-snapshots/" )
    }
}

rootProject.name = "Smart Mqtt Light"
include(":app")
 