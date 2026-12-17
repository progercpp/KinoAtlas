pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com[.]android.*")
                includeGroupByRegex("com[.]google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com[.]android.*")
                includeGroupByRegex("com[.]google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
    }
}

rootProject.name = "KinoAtlas"
include(":androidApp", ":desktopApp", ":shared")
include(":core:domain")
include(":core:db")
include(":core:network")
include(":core:ui")
include(":features:main")
include(":features:detail")
include(":features:favorites")
include(":features:profile")
