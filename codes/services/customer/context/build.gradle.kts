plugins {
    id("sample.kotlin-library")
}

dependencies {
    api(project(":platform"))
    implementation(project(":services:customer:port"))
    implementation(project(":services:customer:usecase"))
}
