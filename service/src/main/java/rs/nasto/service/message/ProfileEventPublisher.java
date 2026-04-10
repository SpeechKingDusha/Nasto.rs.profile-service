package rs.nasto.service.message;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import rs.nasto.domain.model.ProfileEvent;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProfileEventPublisher {

    private final StreamBridge streamBridge;

    /**
     * Отправляет событие о том, что профиль заполнен и ожидает активации (модерации).
     */
    public Mono<Void> publishProfileEvent(ProfileEvent event) {
        return Mono.fromRunnable(() -> {
            log.info("Publishing profile pending event for userId: {}", event.userId());

              boolean sent = streamBridge.send("profilePending-out-0", event);

            if (!sent) {
                log.error("Failed to send profile pending event for userId: {}", event.userId());
            }
        }).then();
    }

}
