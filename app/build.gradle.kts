import com.android.build.api.dsl.ApplicationExtension

plugins {
    id("com.android.application")
    id("zplex.hilt")
    id("androidx.navigation.safeargs.kotlin")
    id("com.google.devtools.ksp")
    id("zplex.compose")
}

extensions.configure<ApplicationExtension> {
    namespace = "zechs.zplex"
    compileSdk = 36

    defaultConfig {
        applicationId = "zechs.zplex"
        minSdk = 31
        targetSdk = 36
        versionCode = 22
        versionName = "4.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-DEBUG"
            manifestPlaceholders["icon"] = "@mipmap/ic_launcher_debug"
            manifestPlaceholders["roundIcon"] = "@mipmap/ic_launcher_debug_round"
        }

        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            manifestPlaceholders["icon"] = "@mipmap/ic_launcher"
            manifestPlaceholders["roundIcon"] = "@mipmap/ic_launcher_round"
        }
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
        resValues = true
        compose = true
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("x86", "x86_64", "armeabi-v7a", "arm64-v8a")
            isUniversalApk = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // --- Local Modules ---
    implementation(project(":common"))
    implementation(project(":feature-auth"))
    implementation(project(":feature-home"))
    implementation(project(":feature-movies"))
    implementation(project(":feature-shows"))
    implementation(project(":feature-downloads"))
    implementation(project(":feature-player"))
    implementation(project(":feature-search"))
    implementation(project(":feature-settings"))
    implementation(project(":feature-admin"))
    implementation(project(":zplex-api"))

    // Media Session
    implementation(libs.androidx.media)

    // --- AndroidX Core ---
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.material)
    implementation(libs.androidx.activity.ktx)

    // --- Kotlin Coroutines ---
    implementation(libs.coroutines.android)

    // --- Dependency Injection (Hilt) ---
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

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

    // --- Image Loading ---
    implementation(libs.coil.core)

    // --- Persistence ---
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // --- Lifecycle & Navigation ---
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    // --- Compose (adaptive nav shell) ---
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3.core)
    implementation(libs.compose.material3.adaptive.navigation.suite)
    implementation(libs.compose.material.icons.extended)
    implementation(libs.compose.ui.core)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling.debug)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)

    // --- WorkManager ---
    implementation(libs.androidx.work.runtime.ktx)

    // --- Testing ---
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
}