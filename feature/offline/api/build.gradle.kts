plugins {
    id("zplex.android.library")
}

android {
    namespace = "zechs.zplex.feature.offline.api"
}

dependencies {
    api(project(":core:model"))
    api(project(":core:player"))
}
