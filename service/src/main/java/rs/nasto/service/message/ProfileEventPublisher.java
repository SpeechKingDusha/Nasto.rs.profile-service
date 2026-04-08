package rs.nasto.service.message;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import rs.nasto.domain.model.ProfilePendingEvent;

import java.util.UUID;

import static rs.nasto.domain.model.SenderType.EMAIL;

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

            ProfilePendingEvent payload = new ProfilePendingEvent(
                    userId,
                    email,
                    code,
                    null,
                    EMAIL
            );

            boolean sent = streamBridge.send("profilePending-out-0", payload);

            if (!sent) {
                log.error("Failed to send profile pending event for userId: {}", userId);
            }
        }).then();
    }

    public Mono<Void> publishProfilePending(ProfilePendingEvent event) {
        return Mono.fromRunnable(() -> {
            log.info("Publishing profile pending event for userId: {}", event.userId());

              boolean sent = streamBridge.send("profilePending-out-0", event);

            if (!sent) {
                log.error("Failed to send profile pending event for userId: {}", event.userId());
            }
        }).then();
    }
}
