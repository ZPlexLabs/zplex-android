plugins {
    id("zplex.android.library")
    id("zplex.compose")
}

android {
    namespace = "zechs.zplex.common"
    buildFeatures {
        compose = true
    }
}

dependencies {
    api(project(":core:model"))
    api(platform(libs.compose.bom))
    api(libs.compose.material3.core)
    implementation(libs.compose.ui.core)
}
