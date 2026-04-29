plugins {
    `java-library`
    id("org.springframework.boot")
    id("io.spring.dependency-management") version "1.1.6"
}

dependencies {
    // Используем 'api' для проброса зависимостей между модулями
    api(platform("org.springframework.boot:spring-boot-dependencies:3.2.2"))

    api(project(":api"))
    api(project(":domain"))
    api(project(":integration:location-service"))
    api(project(":integration:billing-service"))

    implementation("org.springframework.cloud:spring-cloud-stream:4.1.0")
    implementation("org.springframework.cloud:spring-cloud-stream-binder-rabbit:4.1.0")
    implementation("org.springframework.boot:spring-boot-starter-amqp")

    implementation("org.springframework.boot:spring-boot-starter-data-r2dbc")
    implementation("org.springframework.boot:spring-boot-starter-webflux")

    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-data-redis-reactive")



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
