plugins {
    id("zplex.android.library")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "zechs.zplex.core.model"
    buildTypes {
        release {
            consumerProguardFiles("consumer-rules.pro")
        }
    }
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
}
