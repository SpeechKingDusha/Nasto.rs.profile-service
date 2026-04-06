plugins {
    id("org.springframework.boot") version "3.3.4" apply false
    id("io.spring.dependency-management") version "1.1.6" apply false
    id("org.openapi.generator") version "7.2.0" apply false
    kotlin("jvm") version "1.9.22" apply false
    java
}

allprojects {
    group = "rs.nasto"
    version = "0.0.1-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}

subprojects {
    apply(plugin = "java")
    apply(plugin = "io.spring.dependency-management")

    dependencies {
        "compileOnly"("org.projectlombok:lombok:1.18.30")
        "annotationProcessor"("org.projectlombok:lombok:1.18.30")

        "testCompileOnly"("org.projectlombok:lombok:1.18.30")
        "testAnnotationProcessor"("org.projectlombok:lombok:1.18.30")
    }
}
