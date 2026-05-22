plugins {
    id("sample.kotlin-library")
}

dependencies {
    api(project(":services:order:domain"))
    implementation(libs.bundles.ktor.client)
    implementation(libs.koin.core)
}
