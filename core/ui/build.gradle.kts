plugins {
    id("zplex.android.library")
    id("zplex.compose")
    id("zplex.hilt")
    id("com.google.devtools.ksp")
}

android {
    namespace = "zechs.zplex.core.ui"
    buildFeatures {
        compose = true
    }
}

dependencies {
    api(project(":core:model"))
    implementation(project(":core:common"))
    implementation(project(":core:datastore"))
    implementation(project(":core:designsystem"))

    api(platform(libs.compose.bom))
    api(libs.compose.animation)
    api(libs.compose.foundation)
    api(libs.compose.material3.core)
    api(libs.compose.material.icons.extended)
    api(libs.compose.material3.window.size)
    api(libs.compose.ui.core)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    api(libs.androidx.navigation.compose)
    implementation(libs.coroutines.android)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}
