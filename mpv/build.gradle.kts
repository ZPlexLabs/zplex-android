plugins {
    id("zplex.android.library")
}

android {
    namespace = "zechs.mpv"

    defaultConfig {
        minSdk = 21
    }

    kotlin {
        jvmToolchain(17)
    }

    sourceSets {
        getByName("main") {
            jniLibs.directories.apply {
                remove("src/main/jniLibs")
                add("src/main/libs")
            }
        }
    }
}

dependencies {
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.preference.ktx)
}