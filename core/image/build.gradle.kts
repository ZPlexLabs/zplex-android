plugins {
    id("zplex.android.library")
}

android {
    namespace = "zechs.zplex.core.image"
}

dependencies {
    implementation(platform(libs.okhttp.bom))
    api(libs.coil.core)
    api(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.okhttp.core)
}
