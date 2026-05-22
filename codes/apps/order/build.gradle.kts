plugins {
    id("sample.ktor-application")
}

dependencies {
    implementation(project(":platform"))
    implementation(project(":services:order:context"))
    implementation(libs.logback.classic)
}

application {
    mainClass.set("com.example.sample.order.app.OrderAppKt")
}

