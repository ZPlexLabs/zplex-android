plugins {
    id("zplex.android.library")
    id("zplex.hilt")
    id("com.google.devtools.ksp")
    id("zplex.compose")
}

android {
    namespace = "zechs.zplex.feature.detail.impl"
    buildFeatures {
        buildConfig = true
        compose = true
    }
}

dependencies {
    implementation(project(":feature:detail:api"))
    implementation(project(":core:data"))
    implementation(project(":core:download"))
    implementation(project(":core:image"))
    implementation(project(":core:ui"))

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.palette.ktx)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling.debug)
    implementation(libs.coroutines.android)
}
