package rs.nasto.service.message;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import rs.nasto.domain.model.ProfileEvent;
import rs.nasto.domain.model.ProfileEventType;
import rs.nasto.service.service.ProfileService;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

import static rs.nasto.domain.model.ProfileEventType.DELETE_ADDRESS;
import static rs.nasto.domain.model.ProfileEventType.DELETE_BANKING;
import static rs.nasto.domain.model.ProfileStatus.DELETED;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class UserProfileConsumer {

    private final ProfileService profileService;
    private final ProfileEventPublisher eventPublisher;

    /**
     * Регистрация (без изменений в логике, но чище код)
     */
    @Bean
    public Function<Flux<Map<String, Object>>, Mono<Void>> consumeUserRegistered() {
        return flux -> flux
                .flatMap(payload -> {
                    log.info("Processing registration: {}", payload);
                    UUID userId = UUID.fromString(payload.get("userId").toString());
                    String email = (String) payload.get("email");
                    String phoneNumber = (String) payload.get("phoneNumber");

                    return profileService.createInitialProfile(userId, email, phoneNumber)
                            .doOnError(e -> log.error("Failed to create profile for user: {}", userId, e))
                            .onErrorResume(e -> Mono.empty());
                })
                .then();
    }

    /**
     * ЛОГИЧЕСКОЕ удаление (одиночный ID)
     */
    @Bean
    public Function<Flux<Map<String, Object>>, Mono<Void>> consumeUserLogicalDeleted() {
        return flux -> flux
                .flatMap(payload -> {
                    UUID userId = UUID.fromString(payload.get("userId").toString());
                    log.info("Logical delete for: {}", userId);

                    return profileService.logicalDeleteById(userId)
                            .doOnError(e -> log.error("Failed to logically delete profile: {}", userId, e))
                            .onErrorResume(e -> Mono.empty());
                })
                .then();
    }

//    /**
//     * ФИЗИЧЕСКОЕ удаление (список ID)
//     */
//    @Bean
//    public Consumer<Flux<Map<String, Object>>> consumeUserPhysicalDeleted() {
//        return flux -> flux
//                .flatMap(payload -> {
//                    List<String> userIds = (List<String>) payload.get("userIds");
//                    log.info("Physical delete for {} users", userIds.size());
//
//                    return Flux.fromIterable(userIds)
//                            .map(UUID::fromString)
//                            .flatMap(id -> profileService.deleteById(id).thenReturn(id))
//                            .flatMap(id -> eventPublisher.publishDeleteAddressesEvent(
//                                    new ProfileEvent(id, null, DELETED,
//                                            null, null, null, null, ProfileEventType.DELETE_ADDRESS)
//                            ))
//                            .then()
//                            .onErrorResume(e -> Mono.empty());
//                })
//                .subscribe();
//    }

    /**
     * ФИЗИЧЕСКОЕ удаление (список ID)
     */
    @Bean
    public Function<Flux<Map<String, Object>>, Mono<Void>> consumeUserPhysicalDeleted() {
        return flux -> flux
                .flatMap(payload -> {
                    List<?> rawIds = (List<?>) payload.get("userIds");
                    List<UUID> userIds = rawIds.stream()
                            .map(id -> id instanceof UUID ? (UUID) id : UUID.fromString(id.toString()))
                            .toList();

                    log.info("Physical delete for {} users", userIds.size());

                    return profileService.deleteAllByIds(userIds)
                            .thenMany(Flux.fromIterable(userIds))
                            .flatMap(id -> {
                                ProfileEvent addressEvent = new ProfileEvent(id, null, DELETED,
                                        null, null, null, null, DELETE_ADDRESS);
                                ProfileEvent bankEvent = new ProfileEvent(id, null, DELETED,
                                        null, null, null, null, DELETE_BANKING);
                                return Mono.when(
                                        eventPublisher.publishDeleteAddressesEvent(addressEvent),
                                        eventPublisher.publishDeleteBankDetailsEvent(bankEvent)
                                );
                            })
                            .then()
                            .onErrorResume(e -> {
                                log.error("Error processing physical delete", e);
                                return Mono.empty();
                            });
                })
                .then();
    }
}
