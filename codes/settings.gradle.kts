pluginManagement {
    includeBuild("build-logic")
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
    }
}

rootProject.name = "modular-monolith-locally-microservices-in-production"

include(":platform")

include(":services:customer:domain")
include(":services:customer:port")
include(":services:customer:usecase")
include(":services:customer:context")

include(":services:order:domain")
include(":services:order:port")
include(":services:order:usecase")
include(":services:order:context")

include(":apps:customer")
include(":apps:local-monolith")
include(":apps:order")
