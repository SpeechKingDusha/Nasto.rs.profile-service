package rs.nasto.service.message;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProfileEventPublisher {

    private final StreamBridge streamBridge;

    /**
     * Отправляет событие о том, что профиль заполнен и ожидает активации (модерации).
     */
    public Mono<Void> publishProfilePending(UUID userId, String code, String email) {
        return Mono.fromRunnable(() -> {
            log.info("Publishing profile pending event for userId: {}", userId);

            // Формируем payload
            Map<String, Object> payload = Map.of(
                    "userId", userId.toString(),
                    "status", "PENDING",
                    "email", email,
                    "code", code,
                    "timestamp", java.time.Instant.now().toString()
            );

            // Отправляем в binding 'profilePending-out-0'
            boolean sent = streamBridge.send("profilePending-out-0", payload);

            if (!sent) {
                log.error("Failed to send profile pending event for userId: {}", userId);
            }
        }).then();
    }
}
