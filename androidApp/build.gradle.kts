plugins {
    id("com.android.application")
    kotlin("android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "cinema.android"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.firelka.kinopoisk"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    buildFeatures { compose = true; buildConfig = true }
}
dependencies {
    implementation(project(":shared"))
    implementation("androidx.activity:activity-compose:1.12.3")
    implementation("androidx.compose.runtime:runtime:1.10.5")
}
val apiKey = providers.gradleProperty("KP_API_KEY").orElse(providers.environmentVariable("KP_API_KEY")).orElse("")
android.defaultConfig.buildConfigField("String", "KP_API_KEY", "\"" + apiKey.get().filter { it.isLetterOrDigit() || it == '-' } + "\"")
