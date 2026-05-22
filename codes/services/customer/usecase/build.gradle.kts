plugins {
    id("sample.kotlin-library")
}

dependencies {
    api(project(":services:customer:port"))
    api(libs.koin.core)
}
