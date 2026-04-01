package rs.nasto.service.message;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import rs.nasto.service.service.ProfileService;

import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class UserProfileConsumer {

    private final ProfileService profileService;

    /**
     * Слушает событие регистрации пользователя из Auth сервиса.
     * Название бина должно быть в spring.cloud.stream.function.definition.
     */
    @Bean
    public Function<Flux<Map<String, Object>>, Mono<Void>> consumeUserRegistered() {
        return flux -> flux
                .flatMap(payload -> {
                    log.info("Processing event from RabbitMQ: {}", payload);
                    try {
                        // Извлекаем userId
                        Object userIdObj = payload.get("userId");
                        if (userIdObj == null) {
                            log.error("Payload missing userId: {}", payload);
                            return Mono.empty();
                        }

                        UUID userId = UUID.fromString(payload.get("userId").toString());
                        String email = (String) payload.get("email");
                        String phoneNumber = (String) payload.get("phoneNumber");

                        // Вызываем сервис и возвращаем его результат в поток
                        return profileService.createInitialProfile(userId, email, phoneNumber)
                                .doOnSuccess(p -> log.info("Successfully processed userId: {}", userId))
                                .onErrorResume(e -> {
                                    log.error("Failed to create profile: {}", e.getMessage());
                                    return Mono.empty();
                                });
                    } catch (Exception e) {
                        log.error("Critical error parsing payload: {}", e.getMessage());
                        return Mono.empty();
                    }
                })
                .then();
    }

    /**
     * Слушает событие удаления пользователя.
     */
    @Bean
    public Function<Flux<Map<String, Object>>, Mono<Void>> consumeUserDeleted() {
        return flux -> flux
                .flatMap(payload -> {
                    log.info("Processing deletion event from RabbitMQ: {}", payload);
                    try {
                        Object userIdObj = payload.get("userId");
                        if (userIdObj == null) {
                            log.error("Deletion payload missing userId: {}", payload);
                            return Mono.empty();
                        }

                        UUID userId = UUID.fromString(userIdObj.toString());

                        // Вызываем метод удаления в сервисе
                        return profileService.deleteById(userId)
                                .doOnSuccess(v -> log.info("Successfully deleted profile for userId: {}", userId))
                                .onErrorResume(e -> {
                                    log.error("Failed to delete profile {}: {}", userId, e.getMessage());
                                    return Mono.empty();
                                });
                    } catch (Exception e) {
                        log.error("Error parsing deletion payload: {}", e.getMessage());
                        return Mono.empty();
                    }
                })
                .then();
    }

}