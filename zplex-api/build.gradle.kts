plugins {
    id("zplex.android.library")
    id("com.google.devtools.ksp")
    id("zplex.hilt")
}

android {
    namespace = "zechs.zplex.zplex_api"

    buildTypes {
        release {
            isMinifyEnabled = false
            consumerProguardFiles("consumer-rules.pro")
        }
    }
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(project(":common"))

    // --- Networking ---
    implementation(platform(libs.okhttp.bom))
    implementation(libs.okhttp.core)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.okhttp.dnsoverhttps)
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.converter.moshi)
    implementation(libs.retrofit.converter.scalars)

    // --- JSON Parsing ---
    implementation(libs.moshi.core)
    implementation(libs.moshi.kotlin.adapter)
    ksp(libs.moshi.kotlin.codegen)
    implementation(libs.gson)

    // --- Persistence ---
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // --- Paging ---
    implementation(libs.androidx.paging.common)

    // --- Coroutines ---
    implementation(libs.coroutines.android)

    // --- WorkManager ---
    implementation(libs.androidx.work.runtime.ktx)

    // --- Dependency Injection (Hilt) ---
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // --- Navigation ---
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
}