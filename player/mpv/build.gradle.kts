plugins {
    id("zplex.android.library")
    id("zplex.hilt")
    id("com.google.devtools.ksp")
}

android {
    namespace = "zechs.zplex.player.mpv"
}

dependencies {
    implementation(project(":core:player"))
    implementation(files("libs/zechs.mpv-build-15.1-arm64-v8a.aar"))
    implementation(libs.androidx.annotation)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}
