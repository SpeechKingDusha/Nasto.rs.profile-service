pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    // Обновим версию для лучшей поддержки Java 21
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}

rootProject.name = "Nasto.rs.profile-service"

// Улучшенный поиск: игнорируем скрытые папки и build
rootDir.walkTopDown()
    .maxDepth(3)
    .onEnter { dir -> !dir.name.startsWith(".") && dir.name != "build" && dir.name != "src" }
    .filter { it.name == "build.gradle.kts" && it.parentFile != rootDir }
    .map { it.parentFile.relativeTo(rootDir).path.replace(File.separatorChar, ':') }
    .forEach {
        println("Including subproject: :$it") // Полезно для отладки при старте
        include(it)
    }
include("api")
include("app")
include("service")
include("domain")
include("integration")
include("integration:location-service")
findProject(":integration:location-service")?.name = "location-service"
include("integration:billing-service")
findProject(":integration:billing-service")?.name = "billing-service"
