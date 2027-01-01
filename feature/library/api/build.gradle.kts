plugins {
    id("zplex.android.library")
}

android {
    namespace = "zechs.zplex.feature.library.api"
}

dependencies {
    api(project(":core:model"))
}
