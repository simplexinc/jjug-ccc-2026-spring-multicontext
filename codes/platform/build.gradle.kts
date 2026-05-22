plugins {
    id("sample.kotlin-library")
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    api(libs.koin.core)
    api(libs.bundles.ktor.server)
    implementation(libs.logback.classic)
}

