import com.google.protobuf.gradle.*

plugins {
    `java-library`
    id("com.google.protobuf") version "0.9.4"
    id("io.spring.dependency-management")
}

// Версии (можно вынести в корневой gradle или оставить тут)
val grpcVersion = "1.60.0"
val protobufVersion = "3.25.1"
val reactorGrpcVersion = "1.2.4"

dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:3.4.3"))
    implementation("io.projectreactor:reactor-core")
    // Зависимости нужны здесь, так как классы генерируются в этом модуле
    api("io.grpc:grpc-protobuf:$grpcVersion")
    api("io.grpc:grpc-stub:$grpcVersion")
    api("com.google.protobuf:protobuf-java-util:$protobufVersion")
    api("com.salesforce.servicelibs:reactor-grpc-stub:$reactorGrpcVersion")

    implementation("net.devh:grpc-client-spring-boot-starter:3.1.0.RELEASE")

    compileOnly("org.projectlombok:lombok:1.18.30")
    annotationProcessor("org.projectlombok:lombok:1.18.30")
}

protobuf {
    protoc {
        artifact = "com.google.protobuf:protoc:$protobufVersion"
    }
    plugins {
        register("grpc") {
            artifact = "io.grpc:protoc-gen-grpc-java:$grpcVersion"
        }
        register("reactor") {
            artifact = "com.salesforce.servicelibs:reactor-grpc:$reactorGrpcVersion"
        }
    }
    generateProtoTasks {
        all().forEach { task ->
            task.plugins {
                register("grpc")
                register("reactor")
            }
        }
    }
}

// Добавляем пути к сгенерированному коду в SourceSets этого модуля
sourceSets {
    main {
        java {
            srcDir(layout.buildDirectory.dir("generated/source/proto/main/java"))
            srcDir(layout.buildDirectory.dir("generated/source/proto/main/grpc"))
            srcDir(layout.buildDirectory.dir("generated/source/proto/main/reactor"))
        }
    }
}
