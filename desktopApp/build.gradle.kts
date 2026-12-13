plugins {
    kotlin("jvm")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}
java { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
dependencies {
    implementation(project(":shared"))
    implementation(compose.desktop.currentOs)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.10.2")
}
compose.desktop { application { mainClass = "cinema.MainKt" } }
val apiKey = providers.gradleProperty("KP_API_KEY").orElse(providers.environmentVariable("KP_API_KEY")).orElse("")
tasks.withType<JavaExec>().configureEach { environment("KP_API_KEY", apiKey.get()) }
