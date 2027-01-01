plugins {
    id("zplex.android.library")
}

android {
    namespace = "zechs.zplex.feature.account.api"
}

dependencies {
    api(project(":core:model"))
    api(libs.androidx.annotation)
}
