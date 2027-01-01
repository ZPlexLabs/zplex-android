plugins {
    id("com.android.library")
}

android {
    namespace = "zechs.mpv"
    compileSdk = 36

    defaultConfig {
        minSdk = 21
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        jvmToolchain(17)
    }

    sourceSets {
        getByName("main") {
            jniLibs.setSrcDirs(listOf("src/main/libs"))
        }
    }
}

dependencies {
    implementation("androidx.annotation:annotation:1.9.1")
    implementation("androidx.preference:preference-ktx:1.2.1")
}