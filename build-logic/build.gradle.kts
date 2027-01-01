plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.android.gradle.plugin)
    implementation(libs.hilt.gradle.plugin)
    implementation(libs.ksp.gradle.plugin)
    implementation(libs.kotlin.compose.gradle.plugin)
    implementation(libs.foojay.gradle.plugin)
    implementation(libs.navigation.safeargs.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("foojaySettings") {
            id = "zplex.foojay-settings"
            implementationClass = "ZplexFoojaySettingsPlugin"
        }
    }
}
