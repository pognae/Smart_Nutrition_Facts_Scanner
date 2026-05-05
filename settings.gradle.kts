pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "SmartNutritionFactsScanner"

include(
    ":app",
    ":core:model",
    ":core:analysis",
    ":core:designsystem",
    ":feature:scanner",
)
