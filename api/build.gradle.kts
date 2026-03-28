plugins {
    `java-library`
    id("org.openapi.generator") version "7.2.0"
}

description = "Profile Service - API Definitions"

repositories {
    mavenCentral()
}

// Конфигурация генератора
openApiGenerate {
    generatorName.set("spring")
    // Используем абсолютный путь для надежности
    inputSpec.set(project.layout.projectDirectory.file("src/main/open-api/Profile-service.yaml").asFile.absolutePath)
    outputDir.set(layout.buildDirectory.dir("generated").get().asFile.absolutePath)

    apiPackage.set("rs.nasto.profile_service.api")
    modelPackage.set("rs.nasto.profile_service.model")

    configOptions.set(mapOf(
        "interfaceOnly" to "true",
        "useSpringBoot3" to "true",
        "reactive" to "true",
        "jackson" to "true",                // Явно включаем Jackson
        "withXml" to "false",
        "sortModelPropertiesByRequiredFlag" to "true",
        "useEnumCaseInsensitive" to "true",
        "useOneOfInterfaces" to "false",     // Оставляем
        "legacyDiscriminatorBehavior" to "false",
        "useTags" to "true"
    ))
}

// Подключаем сгенерированный код к проекту, чтобы IDEA его видела
sourceSets {
    main {
        java {
            srcDir(layout.buildDirectory.dir("generated/src/main/java"))
        }
    }
}

// Автоматически запускаем генерацию перед компиляцией
tasks.compileJava {
    dependsOn(tasks.openApiGenerate)
}

dependencies {
    // UI для просмотра документации в браузере
    api("org.springdoc:springdoc-openapi-starter-webflux-ui:2.1.0")

    // Необходимые зависимости для работы сгенерированного кода
    implementation("org.openapitools:jackson-databind-nullable:0.2.6")
    implementation("jakarta.validation:jakarta.validation-api:3.0.2")
    implementation("com.fasterxml.jackson.core:jackson-annotations:2.15.2")
    compileOnly("jakarta.annotation:jakarta.annotation-api:2.1.1")

    // Тесты
    testImplementation("io.projectreactor:reactor-test:3.6.0")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}