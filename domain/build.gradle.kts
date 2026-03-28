plugins {
    id("org.springframework.boot") version "3.2.2" // Добавьте версию здесь
    id("io.spring.dependency-management") version "1.1.4"
    id("java-library")
}

dependencies {
    // Явно указываем стартеры, чтобы подтянулись транзитивные зависимости (DataSourceProperties и т.д.)
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.boot:spring-boot-starter-jdbc")

    implementation("org.liquibase:liquibase-core")

    // Остальные ваши зависимости
    implementation("org.springframework.data:spring-data-relational")
    implementation("org.springframework.boot:spring-boot-starter-data-r2dbc")
    runtimeOnly("org.postgresql:r2dbc-postgresql")
    runtimeOnly("org.postgresql:postgresql")

    compileOnly("org.projectlombok:lombok:1.18.30")
    annotationProcessor("org.projectlombok:lombok:1.18.30")
}

// ВАЖНО: Модуль domain — это библиотека, а не приложение.
// Без этого Gradle будет искать метод main и ругаться.
tasks.getByName<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    enabled = false
}

tasks.getByName<org.gradle.api.tasks.bundling.Jar>("jar") {
    enabled = true
}
