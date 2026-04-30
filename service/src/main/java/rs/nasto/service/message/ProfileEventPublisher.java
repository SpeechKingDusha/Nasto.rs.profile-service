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
     * Отправляет событие об изменении статуса профиля (ожидание активации).
     */
    public Mono<Void> publishProfileEvent(ProfileEvent event) {
        return sendEvent("profilePending-out-0", event);
    }

    /**
     * Отправляет событие на удаление адресов.
     */
    public Mono<Void> publishDeleteAddressesEvent(ProfileEvent event) {
        return sendEvent("deleteAddresses-out-0", event);
    }

    /**
     * Отправляет событие на удаление банковских реквизитов.
     */
    public Mono<Void> publishDeleteBankDetailsEvent(ProfileEvent event) {
        return sendEvent("deleteBankDetails-out-0", event);
    }

    private Mono<Void> sendEvent(String bindingName, ProfileEvent event) {
        return Mono.fromRunnable(() -> {
            log.info("Publishing event {} to {} for userId: {}",
                    event.eventType(), bindingName, event.userId());

            boolean sent = streamBridge.send(bindingName, event);

            if (!sent) {
                log.error("Failed to send event to {} for userId: {}",
                        bindingName, event.userId());
            }
        }).then();
    }
}
