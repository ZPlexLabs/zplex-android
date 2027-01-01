plugins {
    id("zplex.android.library")
}

android {
    namespace = "zechs.zplex.feature.home.api"
}

dependencies {
    api(project(":core:model"))
}
