plugins {
    id("zplex.android.library")
}

android {
    namespace = "zechs.zplex.feature.search.api"
}

dependencies {
    api(project(":core:model"))
}
