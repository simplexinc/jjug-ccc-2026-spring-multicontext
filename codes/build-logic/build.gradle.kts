import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
    mavenCentral()
}

dependencies {
    implementation(libs.gradle.kotlin)
    implementation(libs.gradle.kotlinx.serialization)
    implementation(libs.gradle.ktor)
}

java {
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}

tasks.withType<KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_25)
    }
}

gradlePlugin {
    plugins {
        register("kotlinLibrary") {
            id = "sample.kotlin-library"
            implementationClass = "sample.buildlogic.KotlinLibraryConvention"
        }
        register("ktorApplication") {
            id = "sample.ktor-application"
            implementationClass = "sample.buildlogic.KtorApplicationConvention"
        }
    }
}
