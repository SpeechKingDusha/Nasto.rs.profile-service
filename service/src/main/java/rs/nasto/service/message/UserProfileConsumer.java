package rs.nasto.service.message;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import rs.nasto.service.service.ProfileService;

import java.util.List;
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
     * Регистрация (без изменений в логике, но чище код)
     */
    @Bean
    public Consumer<Flux<Map<String, Object>>> consumeUserRegistered() {
        return flux -> flux
                .flatMap(payload -> {
                    log.info("Processing registration: {}", payload);
                    UUID userId = UUID.fromString(payload.get("userId").toString());
                    String email = (String) payload.get("email");
                    String phoneNumber = (String) payload.get("phoneNumber");

                    return profileService.createInitialProfile(userId, email, phoneNumber)
                            .onErrorResume(e -> Mono.empty());
                })
                .subscribe();
    }

    /**
     * ЛОГИЧЕСКОЕ удаление (одиночный ID)
     */
    @Bean
    public Consumer<Flux<Map<String, Object>>> consumeUserLogicalDeleted() {
        return flux -> flux
                .flatMap(payload -> {
                    UUID userId = UUID.fromString(payload.get("userId").toString());
                    log.info("Logical delete for: {}", userId);
                    return profileService.logicalDeleteById(userId)
                            .onErrorResume(e -> Mono.empty());
                })
                .subscribe();
    }

    /**
     * ФИЗИЧЕСКОЕ удаление (список ID)
     */
    @Bean
    public Consumer<Flux<Map<String, Object>>> consumeUserPhysicalDeleted() {
        return flux -> flux
                .flatMap(payload -> {
                    List<String> userIds = (List<String>) payload.get("userIds");
                    log.info("Physical delete for {} users", userIds.size());

                    return Flux.fromIterable(userIds)
                            .map(UUID::fromString)
                            .flatMap(profileService::deleteById) // Физическое удаление из БД
                            .then()
                            .onErrorResume(e -> Mono.empty());
                })
                .subscribe();
    }
}
