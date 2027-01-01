plugins {
    id("zplex.android.library")
}

android {
    namespace = "zechs.zplex.feature.settings.api"
}

dependencies {
    api(project(":core:model"))
}
