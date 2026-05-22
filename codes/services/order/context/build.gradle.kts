plugins {
    id("sample.kotlin-library")
}

dependencies {
    api(project(":platform"))
    implementation(project(":services:order:port"))
    implementation(project(":services:order:usecase"))
    implementation(libs.koin.core)
}
