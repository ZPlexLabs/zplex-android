plugins {
    id("zplex.android.library")
}

android {
    namespace = "zechs.zplex.feature.admin.api"
}

dependencies {
    api(project(":core:model"))
}
