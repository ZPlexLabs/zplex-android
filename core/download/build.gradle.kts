plugins {
    id("zplex.android.library")
    id("zplex.hilt")
    id("com.google.devtools.ksp")
}

android {
    namespace = "zechs.zplex.core.download"
}

dependencies {
    api(project(":core:model"))
    api(project(":core:database"))
    implementation(project(":core:common"))
    implementation(project(":core:network"))
    implementation(project(":core:datastore"))
    implementation(project(":core:data"))
    implementation(libs.androidx.work.runtime.ktx)
    implementation(platform(libs.okhttp.bom))
    implementation(libs.okhttp.core)
    implementation(libs.coroutines.android)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}
