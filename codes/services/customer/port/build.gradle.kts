plugins {
    id("sample.kotlin-library")
}

dependencies {
    api(project(":services:customer:domain"))
    api(libs.koin.core)
}
