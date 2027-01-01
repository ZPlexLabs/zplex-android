plugins {
    id("zplex.android.library")
    id("com.google.devtools.ksp")
    id("zplex.compose")
}

android {
    namespace = "zechs.zplex.feature_movies"

    buildTypes {
        release {
            isMinifyEnabled = false
            consumerProguardFiles("consumer-rules.pro")
        }
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
        compose = true
    }
}


dependencies {
    implementation(project(":zplex-api"))
    implementation(project(":common"))
    implementation(libs.androidx.legacy.support.v4)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.fragment.ktx)

    // --- Dependency Injection (Hilt) ---
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)

    // --- Lifecycle & Navigation ---
    implementation(libs.androidx.lifecycle.service)
    implementation(libs.androidx.navigation.fragment.ktx)

    // --- Compose ---
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.animation)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3.core)
    implementation(libs.compose.material.icons.extended)
    implementation(libs.compose.ui.core)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling.debug)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.coroutines.android)
    implementation(libs.coil.compose)

    // --- Paging ---
    implementation(libs.androidx.paging.compose)

    // --- Palette (dynamic accent) ---
    implementation(libs.androidx.palette.ktx)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.material)
    testImplementation(libs.junit)
}