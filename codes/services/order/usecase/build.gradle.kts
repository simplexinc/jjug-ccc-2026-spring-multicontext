plugins {
    id("sample.kotlin-library")
}

dependencies {
    api(project(":services:order:port"))
    api(libs.koin.core)
}
