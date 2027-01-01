plugins {
    id("zplex.android.library")
}

android {
    namespace = "zechs.zplex.feature.detail.api"
}

dependencies {
    api(project(":core:model"))
    api(project(":core:player"))
}
