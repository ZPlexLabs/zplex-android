pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("zplex.foojay-settings")
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "ZPlex"
include(":app")
include(":core:model")
include(":core:common")
include(":core:network")
include(":core:database")
include(":core:datastore")
include(":core:data")
include(":core:designsystem")
include(":core:ui")
include(":core:image")
include(":core:player")
include(":core:download")
include(":player:mpv")
include(":feature:home:api")
include(":feature:home:impl")
include(":feature:library:api")
include(":feature:library:impl")
include(":feature:detail:api")
include(":feature:detail:impl")
include(":feature:offline:api")
include(":feature:offline:impl")
include(":feature:player:api")
include(":feature:player:impl")
include(":feature:search:api")
include(":feature:search:impl")
include(":feature:account:api")
include(":feature:account:impl")
include(":feature:settings:api")
include(":feature:settings:impl")
include(":feature:admin:api")
include(":feature:admin:impl")
