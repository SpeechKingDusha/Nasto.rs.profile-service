plugins {
    `java-library` // Обязательно для использования 'api'
    id("org.springframework.boot") version "3.2.2"
    id("io.spring.dependency-management") version "1.1.4"
}

dependencies {
    // Используем 'api' для проброса зависимостей между модулями
    api(platform("org.springframework.boot:spring-boot-dependencies:3.2.2"))

    api(project(":api"))
    api(project(":domain"))

    // Messaging с явными версиями (как просил)
    implementation("org.springframework.cloud:spring-cloud-stream:4.1.0")
    implementation("org.springframework.cloud:spring-cloud-stream-binder-rabbit:4.1.0")
    implementation("org.springframework.boot:spring-boot-starter-amqp")

    // База и Web
    implementation("org.springframework.boot:spring-boot-starter-data-r2dbc")
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    // Безопасность и проверка токенов/ролей
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-data-redis-reactive")


    // MapStruct + Lombok (Порядок важен!)
    implementation("org.mapstruct:mapstruct:1.5.5.Final")
    compileOnly("org.projectlombok:lombok:1.18.30")
    annotationProcessor("org.projectlombok:lombok:1.18.30")
    annotationProcessor("org.projectlombok:lombok-mapstruct-binding:0.2.0")
    annotationProcessor("org.mapstruct:mapstruct-processor:1.5.5.Final")

    // Тесты
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("io.projectreactor:reactor-test")
    testImplementation("io.r2dbc:r2dbc-h2:1.0.0.RELEASE")
}
