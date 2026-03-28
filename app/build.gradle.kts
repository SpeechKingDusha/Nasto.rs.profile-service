plugins {
    java
    id("org.springframework.boot") version "3.2.2"
    id("io.spring.dependency-management") version "1.1.4"
    id("com.gorylenko.gradle-git-properties") version "2.4.1"
    id("com.google.cloud.tools.jib") version "3.4.1"
}

description = "Profile Service - Application"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

dependencies {
    // Внутренние модули
    implementation(project(":api"))
    implementation(project(":service"))
    implementation(project(":domain"))

    // Spring Boot Starters (версии управляются плагином)
    implementation("org.springframework.security:spring-security-oauth2-resource-server")
    implementation("org.springframework.security:spring-security-oauth2-jose")
    implementation("com.nimbusds:nimbus-jose-jwt:9.37.3")
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    implementation("org.springframework.boot:spring-boot-starter-security") // Для SecurityConfig
    implementation("org.springframework.boot:spring-boot-starter-data-r2dbc")
    implementation("org.springframework.boot:spring-boot-starter-actuator")

    // Инструментарий
    implementation("io.micrometer:micrometer-registry-prometheus")
    runtimeOnly("io.r2dbc:r2dbc-h2")
    runtimeOnly("org.postgresql:postgresql") // Добавь сразу для будущего продакшена

    // Lombok (обязательно 1.18.30 для Java 21)
    compileOnly("org.projectlombok:lombok:1.18.30")
    annotationProcessor("org.projectlombok:lombok:1.18.30")
    testCompileOnly("org.projectlombok:lombok:1.18.30")
    testAnnotationProcessor("org.projectlombok:lombok:1.18.30")

    // Валидация и OpenAPI
    implementation("org.openapitools:jackson-databind-nullable:0.2.6")
    implementation("jakarta.validation:jakarta.validation-api:3.0.2")

    // Test
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation(platform("io.projectreactor:reactor-bom:2023.0.0"))
    testImplementation("io.projectreactor:reactor-test")
    testImplementation("org.springframework.security:spring-security-test")
}

springBoot {
    buildInfo()
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(21)
    options.encoding = "UTF-8" // Исправляет ошибку unmappable character
    options.compilerArgs.add("-parameters")
}

// Jib остается прежним, но с небольшим фиксом для mainClass
jib {
    fun envOrProp(name: String, default: String = "not-set"): String =
        System.getenv(name.replace('.', '_').uppercase())
            ?: findProperty(name)?.toString()
            ?: default

    setAllowInsecureRegistries(true)

    from {
        val server = envOrProp("docker.pull.server", "docker.io")
        val imagePath = envOrProp("docker.pull.image", "bellsoft/liberica-openjdk-alpine:21")
        image = if (server == "docker.io") imagePath else "$server/$imagePath"
    }

    to {
        val group = envOrProp("docker.push.group", "local")
        val prefix = findProperty("artifactPrefix")?.toString() ?: "auth-service"
        val imageVersion = envOrProp("docker.push.version", "latest")
        image = "$group/$prefix:$imageVersion"
    }

    container {
        // Укажи свой Main-класс явно, если Jib его не найдет
        // mainClass = "rs.nasto.app.Runner"
        jvmFlags = listOf("--show-version", "-Xms512m", "-Xmx1024m")
        ports = listOf("8080")
    }
}
